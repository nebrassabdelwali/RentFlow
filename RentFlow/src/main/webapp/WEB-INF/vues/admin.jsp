
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Administration - RentFlow</title>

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
            background: #263b5e;
            color: white;
            padding: 20px 35px;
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
            max-width: 1100px;
            margin: 35px auto;
            padding: 20px;
        }

        .welcome {
            margin-bottom: 25px;
        }

        .welcome h2 {
            color: #263b5e;
        }

        .cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
            gap: 20px;
        }

        .card,
        .stat-card {
            padding: 25px;
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.07);
        }

        .card h3,
        .stat-card h3 {
            margin-top: 0;
            color: #263b5e;
        }

        .card p {
            color: #777;
            line-height: 1.5;
        }

        .stat-card p {
            font-size: 35px;
            font-weight: bold;
            color: #2563eb;
            margin-bottom: 0;
        }

        .btn {
            display: inline-block;
            margin-top: 12px;
            padding: 11px 16px;
            border-radius: 5px;
            background: #2563eb;
            color: white;
            text-decoration: none;
        }

        .btn:hover {
            background: #1d4ed8;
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

        <form action="${pageContext.request.contextPath}/app"
              method="post">

            <input type="hidden"
                   name="action"
                   value="deconnexion">

            <button type="submit" class="logout-button">
                Déconnexion
            </button>
        </form>
    </header>

    <div class="container">

        <div class="welcome">
            <h2>Bienvenue dans votre espace administrateur</h2>

            <p>
                Gérez votre application RentFlow depuis ce tableau de bord.
            </p>
        </div>

        <div class="cards">

            <div class="stat-card">
                <h3>Nombre total de clients</h3>
                <p>${nombreClients}</p>
            </div>

            <div class="stat-card">
                <h3>Nombre total d'utilisateurs</h3>
                <p>${nombreUtilisateurs}</p>
            </div>

            <div class="stat-card">
                <h3>Nombre d'administrateurs</h3>
                <p>${nombreAdmins}</p>
            </div>

            <div class="stat-card">
                <h3>Nombre de comptes clients</h3>
                <p>${nombreComptesClients}</p>
            </div>

            <div class="stat-card">
                <h3>Comptes actifs</h3>
                <p>${comptesActifs}</p>
            </div>

            <div class="stat-card">
                <h3>Comptes désactivés</h3>
                <p>${comptesDesactives}</p>
            </div>

            <div class="card">
                <h3>Gestion des clients</h3>

                <p>
                    Consulter, ajouter, modifier et supprimer
                    les informations des clients.
                </p>

                <a class="btn"
                   href="${pageContext.request.contextPath}/app?action=listerClients">
                    Gérer les clients
                </a>
            </div>

            <div class="card">
                <h3>Mon compte</h3>

                <p>
                    Vous êtes connecté en tant qu'administrateur.
                </p>

                <p>
                    <strong>Rôle :</strong> ADMIN
                </p>
            </div>

        </div>
    </div>

    <footer>
        RentFlow - Administration
    </footer>

</body>
</html>
