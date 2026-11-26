
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion des clients - RentFlow</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f3f4f6;
            margin: 0;
            padding: 30px;
        }

        .container {
            max-width: 1100px;
            margin: auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
        }

        h1 {
            color: #1f2937;
        }

        .actions {
            display: flex;
            justify-content: space-between;
            margin-bottom: 20px;
            gap: 10px;
        }

        input {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        button, .btn {
            padding: 9px 13px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            color: white;
            background: #2563eb;
        }

        .details { background: #0891b2; }
        .modifier { background: #d97706; }
        .supprimer { background: #dc2626; }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th, td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            text-align: left;
        }

        th {
            background: #1f2937;
            color: white;
        }

        .message {
            padding: 12px;
            background: #dcfce7;
            color: #166534;
            margin-bottom: 15px;
        }

        .erreur {
            padding: 12px;
            background: #fee2e2;
            color: #991b1b;
            margin-bottom: 15px;
        }

        .retour {
            display: inline-block;
            margin-top: 20px;
            color: #2563eb;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Gestion des clients</h1>

    <c:if test="${not empty sessionScope.messageSucces}">
        <div class="message">
            <c:out value="${sessionScope.messageSucces}"/>
        </div>
        <c:remove var="messageSucces" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.messageErreur}">
        <div class="erreur">
            <c:out value="${sessionScope.messageErreur}"/>
        </div>
        <c:remove var="messageErreur" scope="session"/>
    </c:if>

    <div class="actions">

        <form action="${pageContext.request.contextPath}/app"
              method="get">

            <input type="hidden" name="action"
                   value="listerClients">

            <input type="text" name="recherche"
                   placeholder="Rechercher un client..."
                   value="<c:out value='${recherche}'/>">

            <button type="submit">Rechercher</button>
        </form>

        <a class="btn"
           href="${pageContext.request.contextPath}/app?action=ajouterClient">
            Ajouter un client
        </a>

    </div>

    <table>

        <thead>
            <tr>
                <th>ID</th>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Email</th>
                <th>Téléphone</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>

            <c:forEach var="client" items="${clients}">

                <tr>
                    <td><c:out value="${client.id}"/></td>
                    <td><c:out value="${client.nom}"/></td>
                    <td><c:out value="${client.prenom}"/></td>
                    <td><c:out value="${client.email}"/></td>
                    <td><c:out value="${client.telephone}"/></td>

                    <td>
                        <a class="btn details"
                           href="${pageContext.request.contextPath}/app?action=voirClient&id=${client.id}">
                            Détails
                        </a>

                        <a class="btn modifier"
                           href="${pageContext.request.contextPath}/app?action=modifierClient&id=${client.id}">
                            Modifier
                        </a>

                        <form action="${pageContext.request.contextPath}/app"
                              method="post"
                              style="display:inline;">

                            <input type="hidden" name="action"
                                   value="supprimerClient">

                            <input type="hidden" name="id"
                                   value="${client.id}">

                            <button class="supprimer"
                                    type="submit"
                                    onclick="return confirm('Voulez-vous supprimer ce client ?');">
                                Supprimer
                            </button>

                        </form>
                    </td>
                </tr>

            </c:forEach>

            <c:if test="${empty clients}">
                <tr>
                    <td colspan="6">Aucun client trouvé.</td>
                </tr>
            </c:if>

        </tbody>

    </table>

    <a class="retour"
       href="${pageContext.request.contextPath}/app?action=admin">
        Retour au tableau de bord
    </a>

</div>

</body>
</html>
