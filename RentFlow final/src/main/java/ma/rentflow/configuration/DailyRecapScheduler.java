package ma.rentflow.configuration;

import java.sql.Connection;import java.sql.PreparedStatement;import java.sql.ResultSet;
import java.time.Duration;import java.time.ZoneId;import java.time.ZonedDateTime;import java.util.concurrent.Executors;import java.util.concurrent.ScheduledExecutorService;import java.util.concurrent.TimeUnit;import java.util.logging.Level;import java.util.logging.Logger;

/** Génère chaque jour à 08:00 (Africa/Casablanca) un résumé dans les notifications des admins. */
public final class DailyRecapScheduler {
 private static final Logger LOG=Logger.getLogger(DailyRecapScheduler.class.getName());private static final ZoneId ZONE=ZoneId.of("Africa/Casablanca");private static ScheduledExecutorService executor;
 private DailyRecapScheduler(){}
 public static synchronized void start(){if(executor!=null&&!executor.isShutdown())return;executor=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"rentflow-daily-recap");t.setDaemon(true);return t;});scheduleNext();}
 private static synchronized void scheduleNext(){if(executor==null||executor.isShutdown())return;ZonedDateTime now=ZonedDateTime.now(ZONE),next=now.toLocalDate().atTime(8,0).atZone(ZONE);if(!next.isAfter(now))next=next.plusDays(1);long delay=Math.max(1,Duration.between(now,next).getSeconds());executor.schedule(()->{try{publish();}catch(Exception e){LOG.log(Level.WARNING,"Résumé quotidien non publié.",e);}finally{scheduleNext();}},delay,TimeUnit.SECONDS);}
 private static void publish() throws java.sql.SQLException{
  java.time.LocalDate today=java.time.LocalDate.now(ZONE);java.sql.Date day=java.sql.Date.valueOf(today);
  String sql="SELECT (SELECT COUNT(*) FROM locations WHERE DATE(date_creation)=?) n, (SELECT COUNT(*) FROM locations WHERE date_debut=? AND statut='CONFIRMEE') d, (SELECT COUNT(*) FROM locations WHERE date_fin=? AND statut IN ('CONFIRMEE','TERMINEE')) r, (SELECT COUNT(*) FROM paiements WHERE DATE(date_paiement)=? AND statut='VALIDE') p, (SELECT COALESCE(SUM(montant),0) FROM paiements WHERE DATE(date_paiement)=? AND statut='VALIDE') rev, (SELECT COUNT(*) FROM vehicules WHERE statut='EN_MAINTENANCE') maintenance, (SELECT COUNT(*) FROM clients c JOIN utilisateurs u ON u.id=c.utilisateur_id WHERE DATE(u.date_creation)=?) nouveaux_clients, (SELECT COALESCE(SUM(montant),0) FROM paiements WHERE DATE_FORMAT(date_paiement,'%Y-%m')=DATE_FORMAT(?,'%Y-%m') AND statut='VALIDE') rev_mois";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement q=c.prepareStatement(sql)){
   for(int i=1;i<=5;i++)q.setDate(i,day);q.setDate(6,day);q.setDate(7,day);
   try(ResultSet rs=q.executeQuery()){if(!rs.next())return;String content="Réservations: "+rs.getInt("n")+" · Départs: "+rs.getInt("d")+" · Retours: "+rs.getInt("r")+" · Paiements: "+rs.getInt("p")+" · Nouveaux clients: "+rs.getInt("nouveaux_clients")+" · Maintenance: "+rs.getInt("maintenance")+" · Revenus jour: "+rs.getBigDecimal("rev")+" MAD · Revenus mois: "+rs.getBigDecimal("rev_mois")+" MAD";
    try(PreparedStatement ins=c.prepareStatement("INSERT INTO notifications(user_id,titre,contenu,type,lien) SELECT id,?,?,?,? FROM utilisateurs WHERE role='ADMIN' AND actif=1")){ins.setString(1,"Résumé quotidien de l'agence");ins.setString(2,content);ins.setString(3,"DAILY_RECAP");ins.setString(4,"/app/dashboard");ins.executeUpdate();}
   }
  }
 }
 public static synchronized void stop(){if(executor!=null){executor.shutdownNow();executor=null;}}
}
