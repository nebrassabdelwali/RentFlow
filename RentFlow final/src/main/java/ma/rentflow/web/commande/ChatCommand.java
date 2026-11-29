package ma.rentflow.web.commande;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.modele.Utilisateur;

/** Messagerie interne ADMIN <-> CLIENT, avec diagnostic clair si la migration SQL manque. */
public class ChatCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Utilisateur current = CommandSupport.utilisateurCourant(req);
        if (current == null) return "redirect:/app/login";
        boolean admin = current.isAdmin();
        if (!admin && !current.isClient()) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return null; }
        final int currentId = current.getId();

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            if (!CommandSupport.exigerPost(req, resp)) return null;
            Integer receiver = CommandSupport.lireEntier(req, "receiverId");
            String message = CommandSupport.lireTexte(req, "message");
            if (receiver == null || receiver <= 0 || message.isBlank() || message.length() > 2000 || receiver == currentId) {
                CommandSupport.ajouterFlashErreur(req, "Message invalide (maximum 2000 caractères).");
                return "redirect:/app/" + (admin ? "admin/chat" : "client/chat");
            }
            try (Connection c = DatabaseConnection.getConnection()) {
                try (PreparedStatement check = c.prepareStatement("SELECT role, actif FROM utilisateurs WHERE id=?")) {
                    check.setInt(1, receiver);
                    try (ResultSet rs = check.executeQuery()) {
                        String expected = admin ? "CLIENT" : "ADMIN";
                        if (!rs.next() || rs.getInt("actif") != 1 || !expected.equals(rs.getString("role"))) {
                            CommandSupport.ajouterFlashErreur(req, "Destinataire non autorisé.");
                            return "redirect:/app/" + (admin ? "admin/chat" : "client/chat");
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO chat_messages(sender_user_id,receiver_user_id,message) VALUES(?,?,?)")) {
                    ps.setInt(1, currentId); ps.setInt(2, receiver); ps.setString(3, message); ps.executeUpdate();
                }
                // Une panne du centre de notifications ne doit jamais empêcher l'envoi du message.
                try (PreparedStatement notice = c.prepareStatement("INSERT INTO notifications(user_id,titre,contenu,type,lien) VALUES(?,?,?,?,?)")) {
                    notice.setInt(1, receiver); notice.setString(2, "Nouveau message RentFlow");
                    notice.setString(3, "Vous avez reçu un nouveau message dans la messagerie.");
                    notice.setString(4, "MESSAGE"); notice.setString(5, admin ? "/app/client/chat?with=" + currentId : "/app/admin/chat?with=" + currentId);
                    notice.executeUpdate();
                } catch (SQLException notificationError) {
                    req.getServletContext().log("Message enregistré, mais notification non créée. Vérifiez la migration 001.", notificationError);
                }
            } catch (Exception e) {
                req.getServletContext().log("Erreur d'envoi du message RentFlow.", e);
                CommandSupport.ajouterFlashErreur(req, "Impossible d'envoyer le message. Vérifiez que la migration RentFlow PRO est appliquée.");
                return "redirect:/app/" + (admin ? "admin/chat" : "client/chat") + "?with=" + receiver;
            }
            CommandSupport.ajouterFlashSucces(req, "Message envoyé.");
            return "redirect:/app/" + (admin ? "admin/chat?with=" : "client/chat?with=") + receiver;
        }

        List<Map<String,Object>> contacts = new ArrayList<>();
        List<Map<String,Object>> messages = new ArrayList<>();
        Integer with = CommandSupport.lireEntier(req, "with");
        try (Connection c = DatabaseConnection.getConnection()) {
            String contactSql = admin
                ? "SELECT id,email FROM utilisateurs WHERE role='CLIENT' AND actif=1 ORDER BY email"
                : "SELECT id,email FROM utilisateurs WHERE role='ADMIN' AND actif=1 ORDER BY email";
            try (PreparedStatement ps = c.prepareStatement(contactSql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id")); row.put("email", rs.getString("email")); contacts.add(row);
                }
            }
            if (with == null && !contacts.isEmpty()) with = (Integer) contacts.get(0).get("id");
            if (with != null) {
                final int selectedWith = with.intValue();
                boolean allowed = contacts.stream().anyMatch(x -> ((Integer)x.get("id")).intValue() == selectedWith);
                if (!allowed) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return null; }
                try (PreparedStatement mark = c.prepareStatement("UPDATE chat_messages SET read_at=CURRENT_TIMESTAMP WHERE receiver_user_id=? AND sender_user_id=? AND read_at IS NULL")) {
                    mark.setInt(1,currentId); mark.setInt(2,selectedWith); mark.executeUpdate();
                }
                String sql = "SELECT id,sender_user_id,message,created_at FROM (SELECT id,sender_user_id,message,created_at FROM chat_messages WHERE (sender_user_id=? AND receiver_user_id=?) OR (sender_user_id=? AND receiver_user_id=?) ORDER BY id DESC LIMIT 100) recent ORDER BY id ASC";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1,currentId); ps.setInt(2,selectedWith); ps.setInt(3,selectedWith); ps.setInt(4,currentId);
                    try (ResultSet rs=ps.executeQuery()) {
                        while(rs.next()) {
                            Map<String,Object> row=new LinkedHashMap<>(); row.put("id",rs.getLong("id"));
                            row.put("senderId",rs.getInt("sender_user_id")); row.put("message",rs.getString("message"));
                            row.put("date",rs.getTimestamp("created_at")); messages.add(row);
                        }
                    }
                }
            }
        } catch (Exception e) {
            req.getServletContext().log("Messagerie indisponible. Vérifiez database/migrations/001_chat_contracts_notifications.sql.", e);
            req.setAttribute("chatErreur", "La messagerie n'est pas encore initialisée. Appliquez les migrations SQL 001 et 002, puis rechargez cette page.");
        }

        if ("1".equals(req.getParameter("partial"))) {
            resp.setContentType("application/json"); resp.setCharacterEncoding("UTF-8");
            resp.setHeader("Cache-Control", "no-store");
            resp.getWriter().write(toJson(messages)); return null;
        }
        req.setAttribute("contacts",contacts); req.setAttribute("messages",messages);
        req.setAttribute("selectedContact",with); req.setAttribute("currentUserId",currentId);
        req.setAttribute("isAdminChat",admin);
        return "chat/index";
    }

    private static String toJson(List<Map<String,Object>> messages) {
        StringBuilder out = new StringBuilder("[");
        for (int i=0;i<messages.size();i++) {
            Map<String,Object> m=messages.get(i); if(i>0)out.append(',');
            out.append("{\"id\":").append(m.get("id"))
               .append(",\"senderId\":").append(m.get("senderId"))
               .append(",\"message\":\"").append(jsonEscape(String.valueOf(m.get("message"))))
               .append("\",\"date\":\"").append(jsonEscape(String.valueOf(m.get("date")))).append("\"}");
        }
        return out.append(']').toString();
    }
    private static String jsonEscape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i=0;i<value.length();i++) {
            char ch=value.charAt(i);
            switch(ch) {
                case '\\': out.append("\\\\"); break;
                case '"': out.append("\\\""); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default: if(ch<0x20)out.append(String.format("\\u%04x",(int)ch)); else out.append(ch);
            }
        }
        return out.toString();
    }
}
