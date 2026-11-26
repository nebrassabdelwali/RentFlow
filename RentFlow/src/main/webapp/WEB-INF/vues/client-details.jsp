
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Détails du client - RentFlow</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f3f4f6;
            margin: 0;
            padding: 30px;
        }

        .container {
            max-width: 650px;
            margin: 40px auto;
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.1);
        }

        h1 {
            color: #1f2937;
            margin-bottom: 25px;
        }

        .info {
            padding: 13px;
            border-bottom: 1px solid #eee;
        }

        .label {
            font-weight: bold;
            color: #374151;
        }

        a {
            display: inline-block;
            margin-top: 25px;
            padding: 11px 18px;
            background: #2563eb;
            color: white;
            text-decoration: none;
            border-radius: 5px;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Détails du client</h1>

    <div class="info">
        <span class="label">ID :</span>
        <c:out value="${client.id}"/>
    </div>

    <div class="info">
        <span class="label">Nom :</span>
        <c:out value="${client.nom}"/>
    </div>

    <div class="info">
        <span class="label">Prénom :</span>
        <c:out value="${client.prenom}"/>
    </div>

    <div class="info">
        <span class="label">Email :</span>
        <c:out value="${client.email}"/>
    </div>

    <div class="info">
        <span class="label">Téléphone :</span>
        <c:out value="${client.telephone}"/>
    </div>

    <div class="info">
        <span class="label">Adresse :</span>
        <c:out value="${client.adresse}"/>
    </div>

    <div class="info">
        <span class="label">Date d'inscription :</span>
        <c:out value="${client.dateInscription}"/>
    </div>

    <a href="${pageContext.request.contextPath}/app?action=listerClients">
        Retour à la liste
    </a>

</div>

</body>
</html>
