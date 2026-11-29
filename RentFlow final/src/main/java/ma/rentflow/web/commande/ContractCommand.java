package ma.rentflow.web.commande;

import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.rentflow.configuration.ApplicationContext;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Utilisateur;

/** Contrat imprimable : le navigateur peut l'enregistrer directement en PDF. */
public class ContractCommand implements Command {
 @Override public String execute(HttpServletRequest req,HttpServletResponse resp)throws Exception{
  Utilisateur u=CommandSupport.utilisateurCourant(req); if(u==null)return "redirect:/app/login";
  Integer id=CommandSupport.lireEntier(req,"id"); if(id==null||id<=0){resp.sendError(400);return null;}
  Optional<Location> found;
  if(u.isAdmin()) found=ApplicationContext.getLocationService().trouverParId(id);
  else if(u.isClient()){Integer clientId=CommandSupport.clientIdCourant(req);if(clientId==null){resp.sendError(403);return null;}found=ApplicationContext.getLocationService().trouverPourClient(id,clientId);}
  else {resp.sendError(403);return null;}
  if(found.isEmpty()){resp.sendError(404);return null;}
  req.setAttribute("location",found.get());
  req.setAttribute("numeroContrat",String.format("RF-%06d",found.get().getId()));
  try(java.sql.Connection c=ma.rentflow.configuration.DatabaseConnection.getConnection();java.sql.PreparedStatement ps=c.prepareStatement("SELECT typed_name,signed_at FROM contract_signatures WHERE location_id=?")){ps.setInt(1,id);try(java.sql.ResultSet rs=ps.executeQuery()){if(rs.next()){req.setAttribute("contractSigned",Boolean.TRUE);req.setAttribute("signatureName",rs.getString("typed_name"));req.setAttribute("signatureDate",rs.getTimestamp("signed_at"));}}}
  return "contract/print";
 }
}
