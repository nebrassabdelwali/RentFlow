package ma.rentflow.web.commande;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.rentflow.configuration.DatabaseConnection;
import ma.rentflow.modele.Utilisateur;
import ma.rentflow.util.NotificationUtil;

/** Workflows avancés RentFlow : factures, attente, prolongations, permis, caution et devises. */
public class AdvancedFeaturesCommand implements Command {
    private final String action;
    public AdvancedFeaturesCommand(String action) { this.action = action; }

    @Override public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Utilisateur user = CommandSupport.utilisateurCourant(req);
        if (user == null) return "redirect:/app/login";
        boolean admin = user.isAdmin();
        Integer clientId = CommandSupport.clientIdCourant(req);

        if ("client/invoice/pdf".equals(action) || "admin/invoice/pdf".equals(action)) return invoice(req, resp, user, clientId);
        if ("client/waitlist".equals(action)) return waitlist(req, resp, clientId);
        if ("client/extensions".equals(action)) return clientExtensions(req, resp, clientId);
        if ("admin/extensions".equals(action)) return adminExtensions(req, resp, admin);
        if ("client/license".equals(action)) return clientLicense(req, resp, clientId);
        if ("admin/licenses".equals(action)) return adminLicenses(req, resp, admin);
        if ("admin/deposits".equals(action)) return deposits(req, resp, admin);
        if ("client/currency".equals(action)) return currency(req, resp, clientId);
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        return null;
    }

    private String waitlist(HttpServletRequest req, HttpServletResponse resp, Integer clientId) throws Exception {
        if (clientId == null) { resp.sendError(403); return null; }
        if (CommandSupport.estPost(req)) {
            if (!CommandSupport.exigerPost(req, resp)) return null;
            Integer vehicle = CommandSupport.lireEntier(req, "vehiculeId");
            LocalDate start = date(req.getParameter("dateDebut"));
            LocalDate end = date(req.getParameter("dateFin"));
            if (vehicle == null || start == null || end == null || !end.isAfter(start) || start.isBefore(LocalDate.now())) {
                CommandSupport.ajouterFlashErreur(req, "Vérifiez le véhicule et les dates demandées.");
            } else {
                try (Connection c = DatabaseConnection.getConnection()) {
                    boolean occupied;
                    try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM locations WHERE vehicule_id=? AND statut IN ('EN_ATTENTE','CONFIRMEE') AND date_debut < ? AND date_fin > ?")) {
                        p.setInt(1, vehicle); p.setDate(2, Date.valueOf(end)); p.setDate(3, Date.valueOf(start));
                        try (ResultSet rs = p.executeQuery()) { rs.next(); occupied = rs.getInt(1) > 0; }
                    }
                    if (!occupied) CommandSupport.ajouterFlashErreur(req, "Ce véhicule est libre sur cette période : réservez-le directement.");
                    else try (PreparedStatement p = c.prepareStatement("INSERT INTO liste_attente(vehicule_id,client_id,date_debut,date_fin) VALUES(?,?,?,?)")) {
                        p.setInt(1, vehicle); p.setInt(2, clientId); p.setDate(3, Date.valueOf(start)); p.setDate(4, Date.valueOf(end)); p.executeUpdate();
                        CommandSupport.ajouterFlashSucces(req, "Votre demande a été ajoutée à la liste d'attente.");
                    }
                }
            }
            return "redirect:/app/client/waitlist";
        }
        List<Map<String,Object>> rows = new ArrayList<>();
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT a.id,a.date_debut,a.date_fin,a.statut,v.marque,v.modele FROM liste_attente a JOIN vehicules v ON v.id=a.vehicule_id WHERE a.client_id=? ORDER BY a.date_creation DESC")) {
            p.setInt(1, clientId); try(ResultSet rs=p.executeQuery()){while(rs.next()){Map<String,Object> m=new LinkedHashMap<>();m.put("id",rs.getLong("id"));m.put("debut",rs.getDate("date_debut"));m.put("fin",rs.getDate("date_fin"));m.put("statut",rs.getString("statut"));m.put("vehicule",rs.getString("marque")+" "+rs.getString("modele"));rows.add(m);}}
        }
        req.setAttribute("attentes", rows);
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT id,marque,modele FROM vehicules ORDER BY (statut='DISPONIBLE') DESC,marque,modele");ResultSet rs=p.executeQuery()){
            List<Map<String,Object>> cars=new ArrayList<>();while(rs.next()){Map<String,Object> m=new LinkedHashMap<>();m.put("id",rs.getInt("id"));m.put("nom",rs.getString("marque")+" "+rs.getString("modele"));cars.add(m);}req.setAttribute("vehicules",cars);
        }
        return "advanced/waitlist";
    }

    private String clientExtensions(HttpServletRequest req,HttpServletResponse resp,Integer clientId)throws Exception{
        if(clientId==null){resp.sendError(403);return null;}
        if(CommandSupport.estPost(req)){if(!CommandSupport.exigerPost(req,resp))return null;Integer id=CommandSupport.lireEntier(req,"locationId");LocalDate end=date(req.getParameter("nouvelleDateFin"));String reason=CommandSupport.lireTexte(req,"motif");
            if(id==null||end==null){CommandSupport.ajouterFlashErreur(req,"Données invalides.");}
            else try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO demandes_prolongation(location_id,client_id,nouvelle_date_fin,motif) SELECT id,client_id,?,? FROM locations WHERE id=? AND client_id=? AND statut='CONFIRMEE' AND ? > date_fin")){
                p.setDate(1,Date.valueOf(end));p.setString(2,reason);p.setInt(3,id);p.setInt(4,clientId);p.setDate(5,Date.valueOf(end));
                if(p.executeUpdate()==1)CommandSupport.ajouterFlashSucces(req,"Demande de prolongation envoyée à l'administration.");else CommandSupport.ajouterFlashErreur(req,"Location introuvable ou date de prolongation invalide.");
            } return "redirect:/app/client/extensions";
        }
        List<Map<String,Object>> rows=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT d.id,d.nouvelle_date_fin,d.statut,d.date_demande,l.id AS location_id,v.marque,v.modele FROM demandes_prolongation d JOIN locations l ON l.id=d.location_id JOIN vehicules v ON v.id=l.vehicule_id WHERE d.client_id=? ORDER BY d.id DESC")){
            p.setInt(1,clientId);try(ResultSet rs=p.executeQuery()){while(rs.next()){Map<String,Object> m=new LinkedHashMap<>();m.put("id",rs.getLong("id"));m.put("locationId",rs.getInt("location_id"));m.put("fin",rs.getDate("nouvelle_date_fin"));m.put("statut",rs.getString("statut"));m.put("vehicule",rs.getString("marque")+" "+rs.getString("modele"));rows.add(m);}}
        }
        req.setAttribute("demandes",rows);
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT l.id,v.marque,v.modele,l.date_fin FROM locations l JOIN vehicules v ON v.id=l.vehicule_id WHERE l.client_id=? AND l.statut='CONFIRMEE' ORDER BY l.date_fin")){
            p.setInt(1,clientId);try(ResultSet rs=p.executeQuery()){List<Map<String,Object>> locs=new ArrayList<>();while(rs.next()){Map<String,Object>m=new LinkedHashMap<>();m.put("id",rs.getInt("id"));m.put("vehicule",rs.getString("marque")+" "+rs.getString("modele"));m.put("fin",rs.getDate("date_fin"));locs.add(m);}req.setAttribute("locations",locs);}
        }
        return "advanced/extensions-client";
    }

    private String adminExtensions(HttpServletRequest req,HttpServletResponse resp,boolean admin)throws Exception{
        if(!admin){resp.sendError(403);return null;}
        if(CommandSupport.estPost(req)){if(!CommandSupport.exigerPost(req,resp))return null;Integer id=CommandSupport.lireEntier(req,"id");String decision=req.getParameter("decision");
            if(id!=null&&("APPROUVEE".equals(decision)||"REFUSEE".equals(decision))){try(Connection c=DatabaseConnection.getConnection()){
                c.setAutoCommit(false);try{
                    int locId=0,veh=0;Date newEnd=null;
                    try(PreparedStatement p=c.prepareStatement("SELECT location_id,nouvelle_date_fin FROM demandes_prolongation WHERE id=? AND statut='EN_ATTENTE' FOR UPDATE")){p.setInt(1,id);try(ResultSet rs=p.executeQuery()){if(rs.next()){locId=rs.getInt(1);newEnd=rs.getDate(2);}}}
                    if(locId==0)throw new IllegalStateException("Demande déjà traitée ou inexistante.");
                    if("APPROUVEE".equals(decision)){
                        Date oldEnd;try(PreparedStatement p=c.prepareStatement("SELECT vehicule_id,date_fin FROM locations WHERE id=? FOR UPDATE")){p.setInt(1,locId);try(ResultSet rs=p.executeQuery()){if(!rs.next())throw new IllegalStateException("Location introuvable.");veh=rs.getInt(1);oldEnd=rs.getDate(2);}}
                        try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM locations WHERE vehicule_id=? AND id<>? AND statut IN ('EN_ATTENTE','CONFIRMEE') AND date_debut < ? AND date_fin > ?")){p.setInt(1,veh);p.setInt(2,locId);p.setDate(3,newEnd);p.setDate(4,oldEnd);try(ResultSet rs=p.executeQuery()){rs.next();if(rs.getInt(1)>0)throw new IllegalStateException("Impossible : le véhicule est déjà réservé sur la période supplémentaire.");}}
                        try(PreparedStatement p=c.prepareStatement("UPDATE locations SET date_fin=? WHERE id=?")){p.setDate(1,newEnd);p.setInt(2,locId);p.executeUpdate();}
                    }
                    try(PreparedStatement p=c.prepareStatement("UPDATE demandes_prolongation SET statut=?,traite_le=NOW() WHERE id=?")){p.setString(1,decision);p.setInt(2,id);p.executeUpdate();}
                    c.commit();
                    int notifyUid = 0;
                    try (PreparedStatement np = c.prepareStatement("SELECT cl.utilisateur_id FROM demandes_prolongation d JOIN clients cl ON cl.id=d.client_id WHERE d.id=?")) {
                        np.setInt(1,id); try (ResultSet nr=np.executeQuery()) { if(nr.next()) notifyUid=nr.getInt(1); }
                    }
                    if (notifyUid > 0) NotificationUtil.notifyUser(notifyUid,
                            "Demande de prolongation " + ("APPROUVEE".equals(decision) ? "approuvée" : "refusée"),
                            "Votre demande de prolongation pour la location #" + locId + " a été traitée.",
                            "PROLONGATION", "/app/client/extensions");
                    CommandSupport.ajouterFlashSucces(req,"Demande traitée.");
                }catch(Exception ex){c.rollback();CommandSupport.ajouterFlashErreur(req,ex.getMessage());}finally{c.setAutoCommit(true);}
            }}return "redirect:/app/admin/extensions";
        }
        List<Map<String,Object>> rows=new ArrayList<>();try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT d.id,d.nouvelle_date_fin,d.statut,d.motif,l.id AS location_id,v.marque,v.modele,cl.nom,cl.prenom FROM demandes_prolongation d JOIN locations l ON l.id=d.location_id JOIN vehicules v ON v.id=l.vehicule_id JOIN clients cl ON cl.id=d.client_id ORDER BY (d.statut='EN_ATTENTE') DESC,d.id DESC");ResultSet rs=p.executeQuery()){while(rs.next()){Map<String,Object>m=new LinkedHashMap<>();m.put("id",rs.getLong("id"));m.put("fin",rs.getDate("nouvelle_date_fin"));m.put("statut",rs.getString("statut"));m.put("motif",rs.getString("motif"));m.put("location",rs.getInt("location_id"));m.put("vehicule",rs.getString("marque")+" "+rs.getString("modele"));m.put("client",rs.getString("prenom")+" "+rs.getString("nom"));rows.add(m);}}
        req.setAttribute("demandes",rows);return "advanced/extensions-admin";
    }

    private String clientLicense(HttpServletRequest req,HttpServletResponse resp,Integer clientId)throws Exception{
        if(clientId==null){resp.sendError(403);return null;}
        if(CommandSupport.estPost(req)){if(!CommandSupport.exigerPost(req,resp))return null;String number=CommandSupport.lireTexte(req,"numero");LocalDate exp=date(req.getParameter("expiration"));
            if(number.length()<4||number.length()>60||exp==null){CommandSupport.ajouterFlashErreur(req,"Numéro de permis et date d'expiration valides requis.");}
            else try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE clients SET permis_numero=?,permis_expiration=?,permis_statut='A_VERIFIER' WHERE id=?")){p.setString(1,number);p.setDate(2,Date.valueOf(exp));p.setInt(3,clientId);p.executeUpdate();CommandSupport.ajouterFlashSucces(req,"Permis transmis. Il sera vérifié par l'administration.");}
            return "redirect:/app/client/license";
        }
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT permis_numero,permis_expiration,permis_statut FROM clients WHERE id=?")){p.setInt(1,clientId);try(ResultSet rs=p.executeQuery()){if(rs.next()){req.setAttribute("numero",rs.getString(1));req.setAttribute("expiration",rs.getDate(2));req.setAttribute("statut",rs.getString(3));}}}
        return "advanced/license-client";
    }

    private String adminLicenses(HttpServletRequest req,HttpServletResponse resp,boolean admin)throws Exception{
        if(!admin){resp.sendError(403);return null;}
        if(CommandSupport.estPost(req)){if(!CommandSupport.exigerPost(req,resp))return null;Integer id=CommandSupport.lireEntier(req,"id");String status=req.getParameter("statut");if(id!=null&&("VERIFIE".equals(status)||"REFUSE".equals(status)||"A_VERIFIER".equals(status)))try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE clients SET permis_statut=? WHERE id=?")){p.setString(1,status);p.setInt(2,id);p.executeUpdate();CommandSupport.ajouterFlashSucces(req,"Statut du permis mis à jour.");}return "redirect:/app/admin/licenses";}
        List<Map<String,Object>> rows=new ArrayList<>();try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT id,prenom,nom,telephone,permis_numero,permis_expiration,permis_statut FROM clients ORDER BY (permis_statut='A_VERIFIER') DESC,nom");ResultSet rs=p.executeQuery()){while(rs.next()){Map<String,Object>m=new LinkedHashMap<>();m.put("id",rs.getInt("id"));m.put("client",rs.getString("prenom")+" "+rs.getString("nom"));m.put("tel",rs.getString("telephone"));m.put("numero",rs.getString("permis_numero"));m.put("expiration",rs.getDate("permis_expiration"));m.put("statut",rs.getString("permis_statut"));rows.add(m);}}
        req.setAttribute("permis",rows);return "advanced/licenses-admin";
    }

    private String deposits(HttpServletRequest req,HttpServletResponse resp,boolean admin)throws Exception{
        if(!admin){resp.sendError(403);return null;}
        if(CommandSupport.estPost(req)){if(!CommandSupport.exigerPost(req,resp))return null;Integer id=CommandSupport.lireEntier(req,"id");String status=req.getParameter("statut");String amount=req.getParameter("montant");if(id!=null&&("NON_VERSEE".equals(status)||"VERSEE".equals(status)||"RESTITUEE".equals(status)||"RETENUE".equals(status))){try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE locations SET caution_montant=?,caution_statut=? WHERE id=?")){java.math.BigDecimal a=new java.math.BigDecimal(amount);if(a.signum()<0||a.scale()>2)throw new IllegalArgumentException();p.setBigDecimal(1,a);p.setString(2,status);p.setInt(3,id);p.executeUpdate();CommandSupport.ajouterFlashSucces(req,"Caution mise à jour.");}catch(Exception ex){CommandSupport.ajouterFlashErreur(req,"Montant de caution invalide.");}}return "redirect:/app/admin/deposits";}
        List<Map<String,Object>> rows=new ArrayList<>();try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT l.id,l.caution_montant,l.caution_statut,l.prix_total,cl.prenom,cl.nom,v.marque,v.modele FROM locations l JOIN clients cl ON cl.id=l.client_id JOIN vehicules v ON v.id=l.vehicule_id ORDER BY l.id DESC LIMIT 200");ResultSet rs=p.executeQuery()){while(rs.next()){Map<String,Object>m=new LinkedHashMap<>();m.put("id",rs.getInt("id"));m.put("montant",rs.getBigDecimal("caution_montant"));m.put("statut",rs.getString("caution_statut"));m.put("prix",rs.getBigDecimal("prix_total"));m.put("client",rs.getString("prenom")+" "+rs.getString("nom"));m.put("vehicule",rs.getString("marque")+" "+rs.getString("modele"));rows.add(m);}}
        req.setAttribute("cautions",rows);return "advanced/deposits-admin";
    }

    private String currency(HttpServletRequest req,HttpServletResponse resp,Integer clientId)throws Exception{
        if(clientId==null){resp.sendError(403);return null;}String code=req.getParameter("devise");if(code!=null&&List.of("MAD","EUR","USD").contains(code)){req.getSession().setAttribute("deviseAffichage",code);return "redirect:/app/client/catalogue";}return "redirect:/app/client/catalogue";
    }

    private String invoice(HttpServletRequest req,HttpServletResponse resp,Utilisateur user,Integer clientId)throws Exception{
        Integer locationId=CommandSupport.lireEntier(req,"id");if(locationId==null){resp.sendError(400);return null;}
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                // Sérialise la création de facture par location pour éviter les doublons concurrents.
                try (PreparedStatement lock = c.prepareStatement("SELECT id FROM locations WHERE id=? FOR UPDATE")) {
                    lock.setInt(1, locationId);
                    try (ResultSet locked = lock.executeQuery()) {
                        if (!locked.next()) { resp.sendError(404); c.rollback(); return null; }
                    }
                }
                String number=null;java.math.BigDecimal amount=null;String currency="MAD",client="",vehicle="";int owner=0;java.sql.Timestamp emitted=null;
                try(PreparedStatement p=c.prepareStatement("SELECT f.numero,f.montant_ttc,f.devise,f.date_emission,f.client_id,cl.prenom,cl.nom,v.marque,v.modele FROM factures f JOIN clients cl ON cl.id=f.client_id JOIN locations l ON l.id=f.location_id JOIN vehicules v ON v.id=l.vehicule_id WHERE f.location_id=?")){p.setInt(1,locationId);try(ResultSet rs=p.executeQuery()){if(rs.next()){number=rs.getString(1);amount=rs.getBigDecimal(2);currency=rs.getString(3);emitted=rs.getTimestamp(4);owner=rs.getInt(5);client=rs.getString(6)+" "+rs.getString(7);vehicle=rs.getString(8)+" "+rs.getString(9);}}}
                if(number==null){
                    try(PreparedStatement p=c.prepareStatement("SELECT l.client_id,l.prix_total,cl.prenom,cl.nom,v.marque,v.modele FROM locations l JOIN clients cl ON cl.id=l.client_id JOIN vehicules v ON v.id=l.vehicule_id WHERE l.id=?")){p.setInt(1,locationId);try(ResultSet rs=p.executeQuery()){if(!rs.next()){resp.sendError(404);c.rollback();return null;}owner=rs.getInt(1);amount=rs.getBigDecimal(2);client=rs.getString(3)+" "+rs.getString(4);vehicle=rs.getString(5)+" "+rs.getString(6);}}
                    if(!user.isAdmin()&&(clientId==null||owner!=clientId)){resp.sendError(403);c.rollback();return null;}
                    int year=LocalDate.now().getYear();try(PreparedStatement p=c.prepareStatement("INSERT INTO invoice_sequences(annee,dernier_numero) VALUES(?,0) ON DUPLICATE KEY UPDATE annee=VALUES(annee)")){p.setInt(1,year);p.executeUpdate();}
                    try(PreparedStatement p=c.prepareStatement("SELECT dernier_numero FROM invoice_sequences WHERE annee=? FOR UPDATE")){p.setInt(1,year);try(ResultSet rs=p.executeQuery()){rs.next();int n=rs.getInt(1)+1;number=String.format("RF-%d-%04d",year,n);}}
                    try(PreparedStatement p=c.prepareStatement("UPDATE invoice_sequences SET dernier_numero=dernier_numero+1 WHERE annee=?")){p.setInt(1,year);p.executeUpdate();}
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO factures(numero,location_id,client_id,montant_ht,montant_ttc,devise) VALUES(?,?,?,?,?,'MAD')")){p.setString(1,number);p.setInt(2,locationId);p.setInt(3,owner);p.setBigDecimal(4,amount);p.setBigDecimal(5,amount);p.executeUpdate();}
                    emitted=new java.sql.Timestamp(System.currentTimeMillis());currency="MAD";
                }
                if(!user.isAdmin()&&(clientId==null||owner!=clientId)){resp.sendError(403);c.rollback();return null;}
                c.commit();byte[] pdf=pdf(number,client,vehicle,amount,currency,emitted);
                resp.setContentType("application/pdf");resp.setHeader("Content-Disposition","attachment; filename=\""+number+".pdf\"");resp.setContentLength(pdf.length);try(OutputStream out=resp.getOutputStream()){out.write(pdf);}return null;
            }catch(Exception e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
        }
    }

    private static byte[] pdf(String number,String client,String vehicle,java.math.BigDecimal amount,String currency,java.util.Date date)throws Exception{
        String[] lines={"RENTFLOW - FACTURE", "Numero : "+number,"Date : "+date,"Client : "+client,"Vehicule : "+vehicle,"Montant TTC : "+amount.toPlainString()+" "+currency,"","Merci pour votre confiance.","Document genere automatiquement par RentFlow."};
        StringBuilder stream=new StringBuilder("BT\n/F1 18 Tf\n50 790 Td\n");
        for(int i=0;i<lines.length;i++){if(i>0)stream.append("0 -32 Td\n");stream.append("/F1 ").append(i==0?18:11).append(" Tf\n(").append(pdfText(lines[i])).append(") Tj\n");}stream.append("ET\n");
        ByteArrayOutputStream b=new ByteArrayOutputStream();List<Integer> offsets=new ArrayList<>();write(b,"%PDF-1.4\n");
        obj(b,offsets,1,"<< /Type /Catalog /Pages 2 0 R >>");obj(b,offsets,2,"<< /Type /Pages /Kids [3 0 R] /Count 1 >>");obj(b,offsets,3,"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>");obj(b,offsets,4,"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        offsets.add(b.size());write(b,"5 0 obj\n<< /Length "+stream.toString().getBytes(StandardCharsets.ISO_8859_1).length+" >>\nstream\n");write(b,stream.toString());write(b,"endstream\nendobj\n");int xref=b.size();write(b,"xref\n0 6\n0000000000 65535 f \n");for(int o:offsets)write(b,String.format(java.util.Locale.ROOT,"%010d 00000 n \n",o));write(b,"trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF");return b.toByteArray();
    }
    private static void obj(ByteArrayOutputStream b,List<Integer> offsets,int id,String body)throws Exception{offsets.add(b.size());write(b,id+" 0 obj\n"+body+"\nendobj\n");}
    private static void write(ByteArrayOutputStream b,String s)throws Exception{b.write(s.getBytes(StandardCharsets.ISO_8859_1));}
    private static String pdfText(String s){String x=s==null?"":s; x=java.text.Normalizer.normalize(x,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+","").replaceAll("[^\\x20-\\x7E]","?");return x.replace("\\","\\\\").replace("(","\\(").replace(")","\\)");}
    private static LocalDate date(String s){try{return s==null||s.isBlank()?null:LocalDate.parse(s);}catch(Exception e){return null;}}
}
