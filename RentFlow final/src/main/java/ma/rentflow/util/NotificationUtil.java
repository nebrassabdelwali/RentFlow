package ma.rentflow.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import ma.rentflow.configuration.DatabaseConnection;

/** Notifications internes. Une erreur de notification ne bloque jamais l'opération métier. */
public final class NotificationUtil {
 private NotificationUtil(){}
 public static void notifyRole(String role,String title,String content,String type,String link){
  String sql="INSERT INTO notifications(user_id,titre,contenu,type,lien) SELECT id,?,?,?,? FROM utilisateurs WHERE role=? AND actif=1";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
   ps.setString(1,title);ps.setString(2,content);ps.setString(3,type);ps.setString(4,link);ps.setString(5,role);ps.executeUpdate();
  }catch(RuntimeException|java.sql.SQLException e){java.util.logging.Logger.getLogger(NotificationUtil.class.getName()).warning("Notification non enregistrée: "+e.getMessage());}
 }
 public static void notifyUser(int userId,String title,String content,String type,String link){
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO notifications(user_id,titre,contenu,type,lien) VALUES(?,?,?,?,?)")){
   ps.setInt(1,userId);ps.setString(2,title);ps.setString(3,content);ps.setString(4,type);ps.setString(5,link);ps.executeUpdate();
  }catch(RuntimeException|java.sql.SQLException e){java.util.logging.Logger.getLogger(NotificationUtil.class.getName()).warning("Notification non enregistrée: "+e.getMessage());}
 }
}
