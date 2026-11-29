package ma.rentflow.service.interfaces;

import java.util.List;

import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Paiement;

/**
 * Enregistrement des paiements. Simple suivi comptable : aucune donnée de carte bancaire
 * n'est demandée ni stockée, aucune transaction bancaire réelle n'est effectuée.
 */
public interface PaiementService {

    /** Tous les paiements (les plus récents d'abord). */
    List<Paiement> lister();

    List<Paiement> listerParLocation(int locationId);

    /** Paiements d'un client (clientId pris dans la session). */
    List<Paiement> listerParClient(int clientId);

    /**
     * Enregistre un paiement, dans une transaction qui verrouille la location.
     * Règles :
     * <ul>
     * <li>location existante ;</li>
     * <li>montant strictement positif (arrondi à 2 décimales) ;</li>
     * <li>moyen et statut obligatoires ; date facultative (maintenant par défaut), pas dans le futur ;</li>
     * <li>sur une location ANNULEE, seul un paiement au statut REMBOURSE est accepté ;</li>
     * <li>un paiement VALIDE ne doit pas faire dépasser le prix total de la location
     * (somme des paiements VALIDE + montant &lt;= prix total).</li>
     * </ul>
     *
     * @return l'identifiant généré
     * @throws BusinessException règle non respectée
     */
    int enregistrer(Paiement paiement) throws BusinessException;
}