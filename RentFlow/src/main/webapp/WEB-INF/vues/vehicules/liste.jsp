<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="ma.rentflow.model.Vehicule" %>

<%!
    private String esc(Object o) {
        if (o == null) return "";
        return String.valueOf(o)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>

<!DOCTYPE html>
<html lang="fr">

<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>Liste des véhicules - RentFlow</title>

<style>
:root {
    --primary: #2563eb;
    --primary-dark: #1d4ed8;
    --danger: #dc2626;
    --danger-dark: #b91c1c;
    --bg: #f3f4f6;
    --card: #ffffff;
    --text: #1f2937;
    --muted: #6b7280;
    --border: #e5e7eb;
}

* {
    box-sizing: border-box;
}

body {
    margin: 0;
    font-family: "Segoe UI", Tahoma, Arial, sans-serif;
    background: var(--bg);
    color: var(--text);
}

.container {
    max-width: 1250px;
    margin: 30px auto;
    padding: 0 16px;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 20px;
}

.header h1 {
    margin: 0;
    font-size: 26px;
}

.card {
    background: var(--card);
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 1px 4px rgba(0,0,0,0.08);
    margin-bottom: 20px;
}

.filters {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: center;
}

.filters form {
    display: flex;
    gap: 8px;
    align-items: center;
    flex-wrap: wrap;
}

.filters label {
    font-size: 14px;
    color: var(--muted);
}

input[type="text"], select {
    padding: 9px 12px;
    border: 1px solid var(--border);
    border-radius: 8px;
    font-size: 14px;
    outline: none;
    background: #fff;
    min-width: 200px;
}

input[type="text"]:focus, select:focus {
    border-color: var(--primary);
    box-shadow: 0 0 0 3px rgba(37,99,235,0.15);
}

.btn {
    display: inline-block;
    padding: 9px 16px;
    border: none;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    text-decoration: none;
    color: #fff;
    background: var(--primary);
    transition: background 0.2s;
}

.btn:hover {
    background: var(--primary-dark);
}

.btn-danger {
    background: var(--danger);
}

.btn-danger:hover {
    background: var(--danger-dark);
}

.btn-light {
    background: #fff;
    color: var(--text);
    border: 1px solid var(--border);
}

.btn-light:hover {
    background: #f9fafb;
}

.btn-sm {
    padding: 6px 12px;
    font-size: 13px;
}

.table-wrapper {
    overflow-x: auto;
}

table {
    width: 100%;
    min-width: 1050px;
    border-collapse: collapse;
    font-size: 14px;
}

thead th {
    background: #f9fafb;
    text-align: left;
    padding: 12px;
    border-bottom: 2px solid var(--border);
    color: var(--muted);
    font-weight: 600;
    text-transform: uppercase;
    font-size: 12px;
    letter-spacing: 0.04em;
}

tbody td {
    padding: 12px;
    border-bottom: 1px solid var(--border);
    vertical-align: middle;
}

tbody tr:hover {
    background: #f9fafb;
}

.vehicle-photo {
    width: 100px;
    height: 65px;
    object-fit: cover;
    border-radius: 8px;
    border: 1px solid var(--border);
}

.no-photo {
    width: 100px;
    height: 65px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f3f4f6;
    border-radius: 8px;
    color: #9ca3af;
    font-size: 12px;
}

.description {
    max-width: 180px;
    white-space: normal;
    color: var(--muted);
}

.badge {
    display: inline-block;
    padding: 4px 10px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 600;
    background: #e5e7eb;
    color: #374151;
}

.badge-dispo {
    background: #dcfce7;
    color: #166534;
}

.badge-loue {
    background: #fef3c7;
    color: #92400e;
}

.badge-maint {
    background: #fee2e2;
    color: #991b1b;
}

.actions {
    display: flex;
    gap: 8px;
    align-items: center;
}

.actions form {
    margin: 0;
}

.empty {
    text-align: center;
    padding: 40px 10px;
    color: var(--muted);
}

/* Fenetre de confirmation */

.modal-overlay {
    display: none;
    position: fixed;
    inset: 0;
    background: rgba(15, 23, 42, 0.60);
    backdrop-filter: blur(4px);
    justify-content: center;
    align-items: center;
    z-index: 9999;
    padding: 20px;
}

.modal-overlay.active {
    display: flex;
}

.modal-box {
    background: white;
    width: 100%;
    max-width: 420px;
    padding: 30px;
    border-radius: 16px;
    text-align: center;
    box-shadow: 0 20px 50px rgba(0,0,0,0.2);
    animation: modalShow 0.25s ease;
}

@keyframes modalShow {
    from {
        opacity: 0;
        transform: translateY(-15px) scale(0.95);
    }

    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

.modal-icon {
    width: 65px;
    height: 65px;
    margin: 0 auto 18px;
    background: #fee2e2;
    color: #dc2626;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 30px;
}

.modal-box h2 {
    margin: 0 0 12px;
    font-size: 21px;
    color: #1f2937;
}

.modal-box p {
    color: #6b7280;
    font-size: 14px;
    line-height: 1.6;
    margin-bottom: 25px;
}

.modal-actions {
    display: flex;
    justify-content: center;
    gap: 12px;
}

.modal-actions button {
    flex: 1;
}

@media(max-width: 700px) {
    .header h1 {
        font-size: 21px;
    }

    .filters {
        align-items: stretch;
    }

    .modal-box {
        padding: 24px 20px;
    }
}
</style>

</head>

<body>

<div class="container">

    <div class="header">

        <h1>🚗 Liste des véhicules</h1>

        <a class="btn"
           href="${pageContext.request.contextPath}/app/vehicule-ajouter">
            + Ajouter un véhicule
        </a>

    </div>

    <!-- Recherche et filtre -->

    <div class="card">

        <div class="filters">

            <form action="${pageContext.request.contextPath}/app/vehicules"
                  method="get">

                <input type="text"
                       name="recherche"
                       placeholder="Marque ou modèle"
                       value="<%= esc(request.getParameter("recherche")) %>">

                <button type="submit" class="btn">
                    Rechercher
                </button>

            </form>

            <form action="${pageContext.request.contextPath}/app/vehicules"
                  method="get">

                <label for="categorieId">Catégorie :</label>

                <select name="categorieId" id="categorieId">

                    <option value=""
                        <%= request.getParameter("categorieId") == null ||
                            request.getParameter("categorieId").isBlank()
                            ? "selected" : "" %>>
                        Toutes les catégories
                    </option>

                    <option value="1"
                        <%= "1".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        Économique
                    </option>

                    <option value="2"
                        <%= "2".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        Compacte
                    </option>

                    <option value="3"
                        <%= "3".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        Berline
                    </option>

                    <option value="4"
                        <%= "4".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        SUV
                    </option>

                    <option value="5"
                        <%= "5".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        Utilitaire
                    </option>

                    <option value="6"
                        <%= "6".equals(request.getParameter("categorieId")) ? "selected" : "" %>>
                        Luxe
                    </option>

                </select>

                <button type="submit" class="btn">
                    Filtrer
                </button>

            </form>

            <a class="btn btn-light"
               href="${pageContext.request.contextPath}/app/vehicules">
                Afficher tous
            </a>

        </div>

    </div>

    <%
        List<Vehicule> vehicules =
            (List<Vehicule>) request.getAttribute("vehicules");
    %>

    <div class="card">

        <% if (vehicules == null || vehicules.isEmpty()) { %>

            <div class="empty">
                <p>Aucun véhicule disponible.</p>
            </div>

        <% } else { %>

            <div class="table-wrapper">

                <table>

                    <thead>

                        <tr>
                            <th>ID</th>
                            <th>Marque</th>
                            <th>Modèle</th>
                            <th>Photo</th>
                            <th>Immatriculation</th>
                            <th>Prix journalier</th>
                            <th>Description</th>
                            <th>Statut</th>
                            <th>Actions</th>
                        </tr>

                    </thead>

                    <tbody>

                    <% for (Vehicule v : vehicules) {

                        String statut = String.valueOf(v.getStatut());
                        String s = statut.toLowerCase();

                        String badgeClass = "badge";

                        if (s.contains("dispo"))
                            badgeClass += " badge-dispo";
                        else if (s.contains("lou") || s.contains("reserv"))
                            badgeClass += " badge-loue";
                        else if (s.contains("maint") || s.contains("panne"))
                            badgeClass += " badge-maint";

                    %>

                        <tr>

                            <td><%= v.getId() %></td>

                            <td><%= esc(v.getMarque()) %></td>

                            <td><%= esc(v.getModele()) %></td>

                            <td>

                                <% if (v.getPhoto() != null &&
                                       !v.getPhoto().isBlank()) { %>

                                    <img class="vehicle-photo"
                                         src="${pageContext.request.contextPath}/<%= esc(v.getPhoto()) %>"
                                         alt="Photo véhicule">

                                <% } else { %>

                                    <div class="no-photo">
                                        Sans photo
                                    </div>

                                <% } %>

                            </td>

                            <td>
                                <%= esc(v.getImmatriculation()) %>
                            </td>

                            <td>
                                <%= v.getPrixJournalier() %> DH
                            </td>

                            <td class="description">
                                <%= esc(v.getDescription()) %>
                            </td>

                            <td>

                                <span class="<%= badgeClass %>">
                                    <%= esc(statut) %>
                                </span>

                            </td>

                            <td>

                                <div class="actions">

                                    <a class="btn btn-sm"
                                       href="${pageContext.request.contextPath}/app/vehicule-modifier?id=<%= v.getId() %>">
                                        Modifier
                                    </a>

                                    <form class="delete-form"
                                          action="${pageContext.request.contextPath}/app/vehicule-supprimer"
                                          method="post">

                                        <input type="hidden"
                                               name="id"
                                               value="<%= v.getId() %>">

                                        <button type="submit"
                                                class="btn btn-sm btn-danger">
                                            Supprimer
                                        </button>

                                    </form>

                                </div>

                            </td>

                        </tr>

                    <% } %>

                    </tbody>

                </table>

            </div>

        <% } %>

    </div>

</div>


<!-- Fenêtre de confirmation de suppression -->

<div class="modal-overlay" id="deleteModal">

    <div class="modal-box">

        <div class="modal-icon">
            🗑️
        </div>

        <h2>Confirmer la suppression</h2>

        <p>
            Voulez-vous vraiment supprimer ce véhicule ?
            <br>
            Cette action est irréversible.
        </p>

        <div class="modal-actions">

            <button type="button"
                    class="btn btn-light"
                    id="cancelDelete">
                Annuler
            </button>

            <button type="button"
                    class="btn btn-danger"
                    id="confirmDelete">
                Supprimer
            </button>

        </div>

    </div>

</div>


<script>

    const modal = document.getElementById("deleteModal");

    const cancelBtn = document.getElementById("cancelDelete");

    const confirmBtn = document.getElementById("confirmDelete");

    let selectedForm = null;


    // Ouvrir la fenêtre de confirmation

    document.querySelectorAll(".delete-form").forEach(form => {

        form.addEventListener("submit", function(event) {

            event.preventDefault();

            selectedForm = this;

            modal.classList.add("active");

        });

    });


    // Annuler la suppression

    cancelBtn.addEventListener("click", function() {

        modal.classList.remove("active");

        selectedForm = null;

    });


    // Confirmer la suppression

    confirmBtn.addEventListener("click", function() {

        if (selectedForm) {

            selectedForm.submit();

        }

    });


    // Fermer en cliquant sur l'arrière-plan

    modal.addEventListener("click", function(event) {

        if (event.target === modal) {

            modal.classList.remove("active");

            selectedForm = null;

        }

    });


    // Fermer avec la touche Escape

    document.addEventListener("keydown", function(event) {

        if (event.key === "Escape") {

            modal.classList.remove("active");

            selectedForm = null;

        }

    });

</script>

</body>
</html>