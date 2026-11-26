
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Connexion - RentFlow</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: Arial, sans-serif;
            background: #f1f5f9;
        }

        .login-container {
            width: 90%;
            max-width: 420px;
            padding: 35px;
            background: white;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
        }

        h1 {
            margin-top: 0;
            margin-bottom: 8px;
            text-align: center;
            color: #263b5e;
        }

        .subtitle {
            margin-bottom: 25px;
            text-align: center;
            color: #777;
        }

        .form-group {
            margin-bottom: 18px;
        }

        label {
            display: block;
            margin-bottom: 7px;
            font-weight: bold;
        }

        input {
            width: 100%;
            padding: 12px;
            border: 1px solid #ccc;
            border-radius: 6px;
            font-size: 15px;
        }

        input:focus {
            outline: none;
            border-color: #2563eb;
        }

        button {
            width: 100%;
            padding: 12px;
            border: none;
            border-radius: 6px;
            background: #2563eb;
            color: white;
            font-size: 16px;
            cursor: pointer;
        }

        button:hover {
            background: #1d4ed8;
        }

        .message-error {
            padding: 12px;
            margin-bottom: 18px;
            border-radius: 6px;
            background: #f8d7da;
            color: #842029;
            text-align: center;
        }

        .footer {
            margin-top: 20px;
            text-align: center;
            color: #777;
            font-size: 13px;
        }
    </style>
</head>

<body>

    <div class="login-container">

        <h1>RentFlow</h1>

        <p class="subtitle">
            Connectez-vous à votre compte
        </p>

        <!-- Message d'erreur -->
        <c:if test="${not empty erreur}">
            <div class="message-error">
                <c:out value="${erreur}" />
            </div>
        </c:if>

        <!-- Formulaire de connexion -->
        <form action="${pageContext.request.contextPath}/app"
              method="post">

            <input type="hidden"
                   name="action"
                   value="connexion">

            <div class="form-group">
                <label for="email">
                    Adresse Email
                </label>

                <input type="email"
                       id="email"
                       name="email"
                       placeholder="exemple@email.com"
                       autocomplete="username"
                       required>
            </div>

            <div class="form-group">
                <label for="motDePasse">
                    Mot de passe
                </label>

                <input type="password"
                       id="motDePasse"
                       name="motDePasse"
                       placeholder="Votre mot de passe"
                       autocomplete="current-password"
                       required>
            </div>

            <button type="submit">
                Se connecter
            </button>

        </form>

        <div class="footer">
            RentFlow - Gestion de location
        </div>

    </div>

</body>
</html>
