
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion | RentFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
</head>

<body>

    <div class="login-card">

        <div class="logo rf-login-brand"><img src="${pageContext.request.contextPath}/images/rentflow-mark.svg" alt=""><span>Rent<span>Flow</span></span></div>

        <p class="subtitle">
            Smart Car Rental Management
        </p>

        <c:if test="${not empty erreur}">
            <div class="error"><c:out value="${erreur}"/></div>
        </c:if>

        <form method="post"
              action="${pageContext.request.contextPath}/app/login">

            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

            <label for="email">Adresse e-mail</label>
            <input
                type="email"
                id="email"
                name="email"
                placeholder="admin@rentflow.ma"
                required
            >

            <label for="password">Mot de passe</label>
            <input
                type="password"
                id="password"
                name="mot_de_passe"
                placeholder="Votre mot de passe"
                required
            >

            <button type="submit">
                Se connecter
            </button>

        </form>

        <div class="footer">
            RentFlow © 2026 — Gestion intelligente de location
        </div>

    </div>

</body>
</html>
