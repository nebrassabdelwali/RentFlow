package ma.rentflow.dao.interfaces;

import ma.rentflow.modele.DashboardStats;

/**
 * Indicateurs agrégés des tableaux de bord, calculés en SQL.
 * Les listes de locations récentes sont fournies par DashboardRecentLocationDAO.
 */
public interface DashboardDAO {

    /**
     * Statistiques globales : véhicules (total et disponibles), clients, locations
     * (total, en attente, confirmées) et revenus = somme des paiements VALIDE.
     * La liste des locations récentes n'est pas remplie.
     */
    DashboardStats chargerStatistiquesAdmin();

    /**
     * Statistiques d'un client : nombre de locations (total, en attente, confirmées)
     * et revenus = total de ses paiements VALIDE. Les autres champs restent à 0.
     */
    DashboardStats chargerStatistiquesClient(int clientId);
}