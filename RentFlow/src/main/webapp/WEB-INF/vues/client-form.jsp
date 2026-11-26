
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Formulaire client - RentFlow</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f3f4f6;
            padding: 30px;
        }

        .container {
            max-width: 550px;
            margin: auto;
            background: white;
            padding: 30px;
            border-radius: 10px;
        }

        h1 {
            color: #1f2937;
            text-align: center;
        }

        label {
            display: block;
            margin-top: 15px;
            font-weight: bold;
        }

        input {
            width: 100%;
            box-sizing: border-box;
            padding: 11px;
            margin-top: 6px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        button, .btn {
            display: inline-block;
            margin-top: 20px;
            padding: 11px 18px;
            border: none;
            border-radius: 5px;
            background: #2563eb;
            color: white;
            text-decoration: none;
            cursor: pointer;
        }

        .retour {
            background: #6b7280;
        }

        .erreur {
            background: #fee2e2;
            color: #991b1b;
            padding: 12px;
            border-radius: 5px;
        }
    </style>
</head>

<body>

<div class="container">

    <c:choose>
        <c:when test="${not empty client}">
            <h1>Modifier un client</h1>
        </c:when>
        <c:otherwise>
            <h1>Ajouter un client</h1>
        </c:otherwise>
    </c:choose>

    <c:if test="${not empty erreur}">
        <div class="erreur">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/app"
          method="post">

        <c:choose>
            <c:when test="${not empty client}">
                <input type="hidden" name="action"
                       value="modifierClient">

                <input type="hidden" name="id"
                       value="${client.id}">
            </c:when>

            <c:otherwise>
                <input type="hidden" name="action"
                       value="ajouterClient">
            </c:otherwise>
        </c:choose>

        <label for="nom">Nom :</label>
        <input type="text" id="nom" name="nom"
               value="<c:out value='${client.nom}'/>"
               required>

        <label for="prenom">Prénom :</label>
        <input type="text" id="prenom" name="prenom"
               value="<c:out value='${client.prenom}'/>"
               required>

        <label for="email">Email :</label>
        <input type="email" id="email" name="email"
               value="<c:out value='${client.email}'/>"
               required>

        <label for="telephone">Téléphone :</label>
        <input type="text" id="telephone" name="telephone"
               value="<c:out value='${client.telephone}'/>">

        <label for="adresse">Adresse :</label>
        <input type="text" id="adresse" name="adresse"
               value="<c:out value='${client.adresse}'/>">

        <button type="submit">Enregistrer</button>

        <a class="btn retour"
           href="${pageContext.request.contextPath}/app?action=listerClients">
            Annuler
        </a>

    </form>

</div>

</body>
</html>
