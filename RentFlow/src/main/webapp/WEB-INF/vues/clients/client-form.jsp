<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- Un identifiant positif veut dire « modification » ; sinon « ajout » --%>
<c:set var="modification" value="${not empty client and client.id gt 0}"/>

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

        .erreur-champ {
            display: block;
            margin-top: 4px;
            color: #991b1b;
            font-size: 14px;
        }

        .aide {
            display: block;
            margin-top: 4px;
            color: #6b7280;
            font-size: 13px;
            font-weight: normal;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>
        <c:out value="${modification ? 'Modifier un client' : 'Ajouter un client'}"/>
    </h1>

    <c:if test="${not empty erreur}">
        <div class="erreur">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}${modification ? '/app/client-modifier' : '/app/client-ajouter'}"
          method="post" novalidate>

        <input type="hidden" name="csrf" value="${sessionScope.csrf}">

        <c:if test="${modification}">
            <input type="hidden" name="id"
                       value="${client.id}">
        </c:if>

        <label for="nom">Nom :</label>
        <input type="text" id="nom" name="nom" maxlength="80"
               value="<c:out value='${client.nom}'/>">
        <c:if test="${not empty erreurs.nom}">
            <span class="erreur-champ"><c:out value="${erreurs.nom}"/></span>
        </c:if>

        <label for="prenom">Prénom :</label>
        <input type="text" id="prenom" name="prenom" maxlength="80"
               value="<c:out value='${client.prenom}'/>">
        <c:if test="${not empty erreurs.prenom}">
            <span class="erreur-champ"><c:out value="${erreurs.prenom}"/></span>
        </c:if>

        <label for="email">Email (identifiant de connexion) :</label>
        <input type="email" id="email" name="email" maxlength="120"
               value="<c:out value='${client.email}'/>">
        <c:if test="${not empty erreurs.email}">
            <span class="erreur-champ"><c:out value="${erreurs.email}"/></span>
        </c:if>

        <label for="telephone">Téléphone :</label>
        <input type="text" id="telephone" name="telephone" maxlength="20"
               value="<c:out value='${client.telephone}'/>">
        <c:if test="${not empty erreurs.telephone}">
            <span class="erreur-champ"><c:out value="${erreurs.telephone}"/></span>
        </c:if>

        <label for="adresse">Adresse :</label>
        <input type="text" id="adresse" name="adresse" maxlength="255"
               value="<c:out value='${client.adresse}'/>">
        <c:if test="${not empty erreurs.adresse}">
            <span class="erreur-champ"><c:out value="${erreurs.adresse}"/></span>
        </c:if>

        <label for="motDePasse">
            <c:out value="${modification ? 'Nouveau mot de passe :' : 'Mot de passe :'}"/>
            <span class="aide">
                8 caractères minimum, avec au moins une lettre et un chiffre.
                <c:if test="${modification}">
                    Laisser vide pour ne pas le changer.
                </c:if>
            </span>
        </label>
        <input type="password" id="motDePasse" name="motDePasse"
               maxlength="100" autocomplete="new-password">
        <c:if test="${not empty erreurs.motDePasse}">
            <span class="erreur-champ"><c:out value="${erreurs.motDePasse}"/></span>
        </c:if>

        <button type="submit">Enregistrer</button>

        <a class="btn retour"
           href="${pageContext.request.contextPath}/app/clients">
            Annuler
        </a>

    </form>

</div>

</body>
</html>
