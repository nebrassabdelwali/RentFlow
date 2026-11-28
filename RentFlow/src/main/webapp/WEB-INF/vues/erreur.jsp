<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur - RentFlow</title>
    <style>
        body {
            margin: 0;
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: Arial, sans-serif;
            background: #f1f5f9;
        }

        .boite {
            max-width: 460px;
            padding: 35px;
            background: white;
            border-radius: 12px;
            text-align: center;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
        }

        h1 {
            color: #263b5e;
        }

        a {
            display: inline-block;
            margin-top: 15px;
            padding: 10px 16px;
            border-radius: 5px;
            background: #2563eb;
            color: white;
            text-decoration: none;
        }
    </style>
</head>

<body>
<div class="boite">

    <%-- Message volontairement simple : jamais de détail technique --%>
    <c:choose>
        <c:when test="${pageContext.errorData.statusCode == 403}">
            <h1>Accès refusé</h1>
            <p>Vous n'avez pas le droit d'accéder à cette page.</p>
        </c:when>
        <c:when test="${pageContext.errorData.statusCode == 404}">
            <h1>Page introuvable</h1>
            <p>La page demandée n'existe pas.</p>
        </c:when>
        <c:otherwise>
            <h1>Erreur du serveur</h1>
            <p>Une erreur est survenue. Veuillez réessayer plus tard.</p>
        </c:otherwise>
    </c:choose>

    <a href="${pageContext.request.contextPath}/app">Retour à l'accueil</a>

</div>
</body>
</html>
