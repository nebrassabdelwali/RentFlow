
package ma.rentflow.service.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import ma.rentflow.dao.implementation.LocationDAOImpl;
import ma.rentflow.dao.implementation.VehiculeDAOImpl;
import ma.rentflow.dao.interfaces.LocationDAO;
import ma.rentflow.dao.interfaces.VehiculeDAO;
import ma.rentflow.exception.BusinessException;
import ma.rentflow.modele.Location;
import ma.rentflow.modele.Vehicule;
import ma.rentflow.modele.enumeration.StatutLocation;
import ma.rentflow.modele.enumeration.StatutVehicule;
import ma.rentflow.service.interfaces.LocationService;

public class LocationServiceImpl implements LocationService {

    private static final int DUREE_MAXIMALE = 90;

    private final LocationDAO locationDAO;
    private final VehiculeDAO vehiculeDAO;
    private final TransactionHelper transactionHelper;

    public LocationServiceImpl() {
        this(new LocationDAOImpl(), new VehiculeDAOImpl());
    }

    public LocationServiceImpl(
            LocationDAO locationDAO,
            VehiculeDAO vehiculeDAO) {

        this.locationDAO = Objects.requireNonNull(locationDAO);
        this.vehiculeDAO = Objects.requireNonNull(vehiculeDAO);
        this.transactionHelper = new TransactionHelper();
    }

    @Override
    public List<Location> rechercher(
            StatutLocation statut,
            String motCle) {

        return locationDAO.rechercher(statut, motCle);
    }

    @Override
    public Optional<Location> trouverParId(int id) {

        verifierIdLecture(id);

        return locationDAO.findById(id);
    }

    @Override
    public List<Location> listerParClient(int clientId) {

        verifierIdLecture(clientId);

        return locationDAO.findByClientId(clientId);
    }

    @Override
    public Optional<Location> trouverPourClient(
            int locationId,
            int clientId) {

        verifierIdLecture(locationId);
        verifierIdLecture(clientId);

        return locationDAO.findById(locationId)
                .filter(location ->
                        location.getClientId() == clientId);
    }

    @Override
    public int creer(Location location)
            throws BusinessException {

        verifierLocation(location);

        return transactionHelper.executer(connexion -> {

            Vehicule vehicule = vehiculeDAO
                    .findByIdForUpdate(
                            connexion,
                            location.getVehiculeId())
                    .orElseThrow(() ->
                            new BusinessException("Véhicule introuvable."));

            verifierVehiculeDisponible(vehicule);

            verifierAbsenceChevauchement(
                    connexion,
                    location.getVehiculeId(),
                    location.getDateDebut(),
                    location.getDateFin(),
                    0
            );

            calculerPrix(location, vehicule);

            if (location.getStatut() == null) {
                location.setStatut(StatutLocation.EN_ATTENTE);
            }

            verifierStatutCreation(location.getStatut());

            return locationDAO.insert(connexion, location);
        });
    }

    @Override
    public void modifier(Location location)
            throws BusinessException {

        verifierLocation(location);

        verifierId(location.getId());

        transactionHelper.executer(connexion -> {

            Location existante = locationDAO
                    .findByIdForUpdate(
                            connexion,
                            location.getId())
                    .orElseThrow(() ->
                            new BusinessException("Location introuvable."));

            if (!existante.isModifiable()) {
                throw new BusinessException(
                        "Cette location ne peut plus être modifiée.");
            }

            Vehicule vehicule = vehiculeDAO
                    .findByIdForUpdate(
                            connexion,
                            location.getVehiculeId())
                    .orElseThrow(() ->
                            new BusinessException("Véhicule introuvable."));

            verifierVehiculeDisponible(vehicule);

            verifierAbsenceChevauchement(
                    connexion,
                    location.getVehiculeId(),
                    location.getDateDebut(),
                    location.getDateFin(),
                    location.getId()
            );

            calculerPrix(location, vehicule);

            if (location.getStatut() == null
                    || location.getStatut() == StatutLocation.ANNULEE) {

                throw new BusinessException(
                        "Statut de location invalide.");
            }

            if (!locationDAO.update(connexion, location)) {
                throw new BusinessException(
                        "Impossible de modifier cette location.");
            }

            return null;
        });
    }

    @Override
    public void annuler(int locationId)
            throws BusinessException {

        verifierId(locationId);

        transactionHelper.executer(connexion -> {

            Location location = locationDAO
                    .findByIdForUpdate(connexion, locationId)
                    .orElseThrow(() ->
                            new BusinessException("Location introuvable."));

            verifierAnnulationPossible(location);

            location.setStatut(StatutLocation.ANNULEE);

            if (!locationDAO.update(connexion, location)) {
                throw new BusinessException(
                        "Impossible d'annuler cette location.");
            }

            return null;
        });
    }

    @Override
    public void annulerParClient(
            int locationId,
            int clientId)
            throws BusinessException {

        verifierId(locationId);
        verifierId(clientId);

        transactionHelper.executer(connexion -> {

            Location location = locationDAO
                    .findByIdForUpdate(connexion, locationId)
                    .orElseThrow(() ->
                            new BusinessException("Location introuvable."));

            if (location.getClientId() != clientId) {
                throw new BusinessException(
                        "Vous n'êtes pas autorisé à annuler cette location.");
            }

            verifierAnnulationPossible(location);

            location.setStatut(StatutLocation.ANNULEE);

            if (!locationDAO.update(connexion, location)) {
                throw new BusinessException(
                        "Impossible d'annuler cette location.");
            }

            return null;
        });
    }

    @Override
    public int reserver(
            int clientId,
            int vehiculeId,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws BusinessException {

        verifierId(clientId);
        verifierId(vehiculeId);

        Location location = new Location();

        location.setClientId(clientId);
        location.setVehiculeId(vehiculeId);
        location.setDateDebut(dateDebut);
        location.setDateFin(dateFin);
        location.setStatut(StatutLocation.EN_ATTENTE);

        return creer(location);
    }

    private void verifierLocation(Location location)
            throws BusinessException {

        if (location == null) {
            throw new BusinessException(
                    "Les données de location sont obligatoires.");
        }

        verifierId(location.getClientId());
        verifierId(location.getVehiculeId());

        LocalDate debut = location.getDateDebut();
        LocalDate fin = location.getDateFin();

        if (debut == null || fin == null) {
            throw new BusinessException(
                    "Les dates sont obligatoires.");
        }

        if (!fin.isAfter(debut)) {
            throw new BusinessException(
                    "La date de fin doit être après la date de début.");
        }

        long nombreJours = ChronoUnit.DAYS.between(debut, fin);

        if (nombreJours > DUREE_MAXIMALE) {
            throw new BusinessException(
                    "La durée maximale d'une location est de 90 jours.");
        }
    }

    private void verifierVehiculeDisponible(Vehicule vehicule)
            throws BusinessException {

        if (vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new BusinessException(
                    "Ce véhicule n'est pas disponible à la location.");
        }

        if (vehicule.getPrixJournalier() == null
                || vehicule.getPrixJournalier().signum() <= 0) {

            throw new BusinessException(
                    "Le tarif journalier de ce véhicule est invalide.");
        }
    }

    private void verifierAbsenceChevauchement(
            Connection connexion,
            int vehiculeId,
            LocalDate debut,
            LocalDate fin,
            int excludeLocationId)
            throws BusinessException {

        boolean chevauchement =
                locationDAO.existeChevauchement(
                        connexion,
                        vehiculeId,
                        debut,
                        fin,
                        excludeLocationId
                );

        if (chevauchement) {
            throw new BusinessException(
                    "Ce véhicule est déjà réservé pendant cette période.");
        }
    }

    private void calculerPrix(
            Location location,
            Vehicule vehicule) {

        long nombreJours = ChronoUnit.DAYS.between(
                location.getDateDebut(),
                location.getDateFin()
        );

        BigDecimal prixTotal = vehicule.getPrixJournalier()
                .multiply(BigDecimal.valueOf(nombreJours))
                .setScale(2, RoundingMode.HALF_UP);

        location.setPrixTotal(prixTotal);
    }

    private void verifierStatutCreation(StatutLocation statut)
            throws BusinessException {

        if (statut != StatutLocation.EN_ATTENTE
                && statut != StatutLocation.CONFIRMEE) {

            throw new BusinessException(
                    "Le statut initial de la location est invalide.");
        }
    }

    private void verifierAnnulationPossible(Location location)
            throws BusinessException {

        if (location.getStatut() == null
                || !location.getStatut().estModifiable()) {

            throw new BusinessException(
                    "Cette location ne peut pas être annulée.");
        }
    }

    private void verifierId(int id)
            throws BusinessException {

        if (id <= 0) {
            throw new BusinessException(
                    "Identifiant invalide.");
        }
    }

    private void verifierIdLecture(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide.");
        }
    }
}
