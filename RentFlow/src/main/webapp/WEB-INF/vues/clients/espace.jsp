<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Espace Client - RentFlow</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f1f5f9;
            color: #333;
        }

        header {
            padding: 20px 35px;
            background: #263b5e;
            color: white;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
        }

        header h1 {
            margin: 0;
        }

        .logout-button {
            padding: 10px 16px;
            border: none;
            border-radius: 5px;
            background: #dc3545;
            color: white;
            cursor: pointer;
        }

        .container {
            max-width: 1000px;
            margin: 35px auto;
            padding: 20px;
        }

        .welcome {
            margin-bottom: 25px;
        }

        .welcome h2 {
            color: #263b5e;
        }

        .card {
            padding: 25px;
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.07);
        }

        .card h3 {
            color: #263b5e;
            margin-top: 0;
        }

        .card p {
            line-height: 1.6;
            color: #666;
        }

        footer {
            margin-top: 50px;
            padding: 20px;
            text-align: center;
            color: #777;
        }
    </style>

</head>

<body>

<header>

    <h1>RentFlow</h1>

    <form action="${pageContext.request.contextPath}/app/logout"
          method="post">

        <button type="submit" class="logout-button">
            Déconnexion
        </button>

    </form>

</header>

<div class="container">

    <div class="welcome">

        <h2>
            Bienvenue dans votre espace client
        </h2>

        <p>
            Bienvenue sur RentFlow. Votre espace personnel
            vous permet de consulter les informations de votre compte.
        </p>

    </div>

    <div class="card">

        <h3>Mon compte</h3>

        <c:choose>
            <c:when test="${not empty client}">
                <p><strong>Nom :</strong>
                    <c:out value="${client.nom}"/></p>
                <p><strong>Prénom :</strong>
                    <c:out value="${client.prenom}"/></p>
                <p><strong>Email :</strong>
                    <c:out value="${client.email}"/></p>
                <p><strong>Téléphone :</strong>
                    <c:out value="${client.telephone}"/></p>
                <p><strong>Adresse :</strong>
                    <c:out value="${client.adresse}"/></p>
            </c:when>
            <c:otherwise>
                <p>
                    Aucune fiche client n'est liée à votre compte.
                </p>
            </c:otherwise>
        </c:choose>

        <p>
            Rôle : <strong>CLIENT</strong>.
            Pour modifier vos informations,
            veuillez contacter l'administrateur.
        </p>

    </div>

</div>

<footer>
    RentFlow - Espace Client
</footer>

</body>
</html>
