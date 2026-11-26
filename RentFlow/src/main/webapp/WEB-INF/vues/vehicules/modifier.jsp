<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="ma.rentflow.model.Vehicule" %>

<%!
    // Helper bach n escape HTML
    private String esc(Object o) {
        if (o == null) return "";
        return String.valueOf(o)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>

<%
    Vehicule v = (Vehicule) request.getAttribute("vehicule");
    if (v == null) {
        response.sendRedirect(request.getContextPath() + "/app/vehicules");
        return;
    }
    String statutActuel = v.getStatut() == null ? "" : String.valueOf(v.getStatut());
%>

<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Modifier un véhicule</title>

<style>
    :root {
        --primary: #2563eb;
        --primary-dark: #1d4ed8;
        --bg: #f3f4f6;
        --card: #ffffff;
        --text: #1f2937;
        --muted: #6b7280;
        --border: #e5e7eb;
    }

    * { box-sizing: border-box; }

    body {
        margin: 0;
        font-family: "Segoe UI", Tahoma, Arial, sans-serif;
        background: var(--bg);
        color: var(--text);
    }

    .container {
        max-width: 760px;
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
        padding: 24px;
        box-shadow: 0 1px 4px rgba(0,0,0,0.08);
    }

    .grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 18px;
    }

    .field { display: flex; flex-direction: column; gap: 6px; }
    .field.full { grid-column: 1 / -1; }

    label {
        font-size: 13px;
        font-weight: 600;
        color: var(--muted);
    }

    input[type="text"],
    input[type="number"],
    select,
    textarea {
        padding: 10px 12px;
        border: 1px solid var(--border);
        border-radius: 8px;
        font-size: 14px;
        font-family: inherit;
        outline: none;
        background: #fff;
        width: 100%;
    }

    textarea { min-height: 110px; resize: vertical; }

    input:focus, select:focus, textarea:focus {
        border-color: var(--primary);
        box-shadow: 0 0 0 3px rgba(37,99,235,0.15);
    }

    input[type="file"] {
        padding: 8px;
        border: 1px dashed var(--border);
        border-radius: 8px;
        background: #f9fafb;
        font-size: 13px;
    }

    .photo-preview img {
        width: 180px;
        height: 120px;
        object-fit: cover;
        border-radius: 10px;
        border: 1px solid var(--border);
    }

    .no-photo {
        color: var(--muted);
        font-size: 14px;
        margin: 0;
    }

    .btn {
        display: inline-block;
        padding: 10px 18px;
        border: none;
        border-radius: 8px;
        font-size: 14px;
        cursor: pointer;
        text-decoration: none;
        color: #fff;
        background: var(--primary);
        transition: background 0.2s;
    }
    .btn:hover { background: var(--primary-dark); }

    .btn-light {
        background: #fff;
        color: var(--text);
        border: 1px solid var(--border);
    }
    .btn-light:hover { background: #f9fafb; }

    .form-actions {
        display: flex;
        gap: 10px;
        margin-top: 24px;
    }

    @media (max-width: 600px) {
        .grid { grid-template-columns: 1fr; }
    }
</style>
</head>
<body>

<div class="container">

    <div class="header">
        <h1>Modifier un véhicule</h1>
        <a class="btn btn-light" href="${pageContext.request.contextPath}/app/vehicules">
            ← Retour à la liste
        </a>
    </div>

    <div class="card">

        <form action="${pageContext.request.contextPath}/app/vehicule-modifier"
              method="post"
              enctype="multipart/form-data">

            <input type="hidden" name="id" value="<%= v.getId() %>">

            <div class="grid">

                <div class="field">
                    <label for="marque">Marque</label>
                    <input type="text" id="marque" name="marque"
                           value="<%= esc(v.getMarque()) %>" required>
                </div>

                <div class="field">
                    <label for="modele">Modèle</label>
                    <input type="text" id="modele" name="modele"
                           value="<%= esc(v.getModele()) %>" required>
                </div>

                <div class="field">
                    <label for="immatriculation">Immatriculation</label>
                    <input type="text" id="immatriculation" name="immatriculation"
                           value="<%= esc(v.getImmatriculation()) %>" required>
                </div>

               <div class="field">
    <label for="categorieId">Catégorie</label>

    <select id="categorieId" name="categorieId" required>

        <option value="1"
            <%= v.getCategorieId() == 1 ? "selected" : "" %>>
            Économique
        </option>

        <option value="2"
            <%= v.getCategorieId() == 2 ? "selected" : "" %>>
            Compacte
        </option>

        <option value="3"
            <%= v.getCategorieId() == 3 ? "selected" : "" %>>
            Berline
        </option>

        <option value="4"
            <%= v.getCategorieId() == 4 ? "selected" : "" %>>
            SUV
        </option>

        <option value="5"
            <%= v.getCategorieId() == 5 ? "selected" : "" %>>
            Utilitaire
        </option>

        <option value="6"
            <%= v.getCategorieId() == 6 ? "selected" : "" %>>
            Luxe
        </option>

    </select>
</div>

                <div class="field">
                    <label for="prixJournalier">Prix journalier (DH)</label>
                    <input type="number" step="0.01" id="prixJournalier" name="prixJournalier"
                           value="<%= v.getPrixJournalier() %>" required>
                </div>

                <div class="field">
                    <label for="statut">Statut</label>
                    <select id="statut" name="statut">
                        <option value="DISPONIBLE" <%= "DISPONIBLE".equals(statutActuel) ? "selected" : "" %>>Disponible</option>
                        <option value="LOUE" <%= "LOUE".equals(statutActuel) ? "selected" : "" %>>Loué</option>
                        <option value="MAINTENANCE" <%= "MAINTENANCE".equals(statutActuel) ? "selected" : "" %>>Maintenance</option>
                    </select>
                </div>

                <div class="field full">
                    <label for="description">Description</label>
                    <textarea id="description" name="description"><%= esc(v.getDescription()) %></textarea>
                </div>

                <div class="field full">
                    <label>Photo actuelle</label>
                    <div class="photo-preview">
                        <% if (v.getPhoto() != null && !v.getPhoto().isBlank()) { %>
                            <img src="${pageContext.request.contextPath}/<%= esc(v.getPhoto()) %>"
                                 alt="Photo du véhicule">
                        <% } else { %>
                            <p class="no-photo">Aucune photo disponible.</p>
                        <% } %>
                    </div>
                </div>

                <div class="field full">
                    <label for="photo">Changer la photo</label>
                    <input type="file" id="photo" name="photo" accept="image/*">
                </div>

            </div>

            <div class="form-actions">
                <button type="submit" class="btn">Enregistrer les modifications</button>
                <a class="btn btn-light" href="${pageContext.request.contextPath}/app/vehicules">Annuler</a>
            </div>

        </form>

    </div>

</div>

</body>
</html>