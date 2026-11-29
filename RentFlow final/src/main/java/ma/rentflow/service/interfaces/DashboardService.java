package ma.rentflow.service.interfaces;

import ma.rentflow.modele.DashboardStats;

/** Données des tableaux de bord. */
public interface DashboardService {

    /**
     * Tableau de bord administrateur : indicateurs globaux (calculés en SQL), revenus
     * (paiements VALIDE) et les 5 locations les plus récentes.
     */
    DashboardStats chargerPourAdmin();

    /**
     * Tableau de bord d'un client : ses nombres de locations, le total payé et ses
     * 5 locations les plus récentes (clientId pris dans la session).
     */
    DashboardStats chargerPourClient(int clientId);
}