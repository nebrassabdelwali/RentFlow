package ma.rentflow.web.commande;

import java.sql.Connection;import java.sql.PreparedStatement;import java.sql.ResultSet;import java.util.ArrayList;import java.util.LinkedHashMap;import java.util.List;import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.configuration.DatabaseConnection;import ma.rentflow.modele.Utilisateur;

public class NotificationCommand implements Command {
 @Override public String execute(HttpServletRequest req,HttpServletResponse resp)throws Exception{
  Utilisateur u=CommandSupport.utilisateurCourant(req);if(u==null)return "redirect:/app/login";int uid=u.getId();
  if("POST".equalsIgnoreCase(req.getMethod())){if(!CommandSupport.exigerPost(req,resp))return null;String id=req.getParameter("id");
   try(Connection c=DatabaseConnection.getConnection()){
    if("all".equals(id)){try(PreparedStatement ps=c.prepareStatement("UPDATE notifications SET read_at=CURRENT_TIMESTAMP WHERE user_id=? AND read_at IS NULL")){ps.setInt(1,uid);ps.executeUpdate();}}
    else {Integer nid=ma.rentflow.util.ValidationUtil.parseEntier(id);if(nid!=null)try(PreparedStatement ps=c.prepareStatement("UPDATE notifications SET read_at=CURRENT_TIMESTAMP WHERE id=? AND user_id=?")){ps.setInt(1,nid);ps.setInt(2,uid);ps.executeUpdate();}}
   }
   return "redirect:/app/"+(u.isAdmin()?"admin/notifications":"client/notifications");
  }
  List<Map<String,Object>> rows=new ArrayList<>();try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT id,titre,contenu,type,lien,created_at,read_at FROM notifications WHERE user_id=? ORDER BY id DESC LIMIT 100")){ps.setInt(1,uid);try(ResultSet rs=ps.executeQuery()){while(rs.next()){Map<String,Object>x=new LinkedHashMap<>();x.put("id",rs.getLong("id"));x.put("titre",rs.getString("titre"));x.put("contenu",rs.getString("contenu"));x.put("type",rs.getString("type"));x.put("lien",rs.getString("lien"));x.put("date",rs.getTimestamp("created_at"));x.put("lu",rs.getTimestamp("read_at")!=null);rows.add(x);}}}
  req.setAttribute("notifications",rows);return "notifications/index";
 }
}
