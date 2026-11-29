package ma.rentflow.service.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ma.rentflow.dao.interfaces.LocationDAO;
import ma.rentflow.dao.interfaces.PaiementDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Paiement;
import ma.rentflow.modele.enumeration.StatutLocation;
import ma.rentflow.modele.enumeration.StatutPaiement;
import ma.rentflow.service.interfaces.PaiementService;
import ma.rentflow.util.Constantes;

/** Enregistrement comptable des paiements : aucune donnée de carte, aucune transaction bancaire. */
public class PaiementServiceImpl implements PaiementService {

    private static final BigDecimal MONTANT_MAX = new BigDecimal("99999999.99");

    private final PaiementDAO paiementDAO;
    private final LocationDAO locationDAO;
    private final TransactionHelper transaction = new TransactionHelper();

    public PaiementServiceImpl(PaiementDAO paiementDAO, LocationDAO locationDAO) {
        this.paiementDAO = paiementDAO;
        this.locationDAO = locationDAO;
    }

    @Override
    public List<Paiement> lister() {
        return paiementDAO.findAll();
    }

    @Override
    public List<Paiement> listerParLocation(int locationId) {
        return paiementDAO.findByLocationId(locationId);
    }

    @Override
    public List<Paiement> listerParClient(int clientId) {
        return paiementDAO.findByClientId(clientId);
    }

    @Override
    public int enregistrer(Paiement p) throws BusinessException {
        if (p == null) {
            throw new BusinessException("Paiement invalide.");
        }
        List<String> erreurs = new ArrayList<>();

        if (p.getLocationId() <= 0) {
            erreurs.add("La location est obligatoire.");
        }
        BigDecimal montant = p.getMontant() == null ? null : p.getMontant().setScale(2, RoundingMode.HALF_UP);
        if (montant == null || montant.signum() <= 0) {
            erreurs.add("Le montant doit être supérieur à 0.");
        } else if (montant.compareTo(MONTANT_MAX) > 0) {
            erreurs.add("Le montant est trop élevé.");
        } else {
            p.setMontant(montant);
        }
        if (p.getMoyen() == null) {
            erreurs.add("Le moyen de paiement est obligatoire.");
        }
        if (p.getStatut() == null) {
            erreurs.add("Le statut du paiement est obligatoire.");
        }
        LocalDateTime maintenant = LocalDateTime.now(Constantes.FUSEAU);
        if (p.getDatePaiement() == null) {
            p.setDatePaiement(maintenant);
        } else if (p.getDatePaiement().isAfter(maintenant)) {
            erreurs.add("La date de paiement ne peut pas être dans le futur.");
        }
        if (!erreurs.isEmpty()) {
            throw new BusinessException(erreurs);
        }

        final int locationId = p.getLocationId();
        return transaction.executer(cx -> {
            // Verrou sur la location : deux paiements simultanés ne peuvent pas dépasser le prix ensemble.
            Location location = locationDAO.findByIdForUpdate(cx, locationId)
                    .orElseThrow(() -> new BusinessException("Location introuvable."));

            if (location.getStatut() == StatutLocation.ANNULEE && p.getStatut() != StatutPaiement.REMBOURSE) {
                throw new BusinessException("Une location annulée n'accepte qu'un remboursement.");
            }
            if (p.getStatut().compteDansRevenus()) {
                // Somme recalculée dans la même transaction, sous verrou.
                BigDecimal deja = paiementDAO.sommeValideParLocation(cx, locationId);
                if (deja == null) {
                    deja = BigDecimal.ZERO;
                }
                if (deja.add(p.getMontant()).compareTo(location.getPrixTotal()) > 0) {
                    BigDecimal reste = location.getPrixTotal().subtract(deja).max(BigDecimal.ZERO);
                    throw new BusinessException("Le paiement dépasse le prix de la location (reste à payer : "
                            + reste.setScale(2, RoundingMode.HALF_UP).toPlainString() + " MAD).");
                }
            }
            return paiementDAO.insert(cx, p);
        });
    }
}