
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mon espace | RentFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/client-dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/app/client/dashboard"><img src="${pageContext.request.contextPath}/images/rentflow-mark.svg" alt=""> <span>RentFlow</span></a>

    <nav>
        <a href="${pageContext.request.contextPath}/app/client/dashboard">
            Accueil
        </a>

        <a href="${pageContext.request.contextPath}/app/client/catalogue">Catalogue</a>
        <a href="${pageContext.request.contextPath}/app/client/chat">Chat</a>
        <a href="${pageContext.request.contextPath}/app/client/notifications">Notifications</a>
        <a href="${pageContext.request.contextPath}/app/client/waitlist">Liste d’attente</a>
        <a href="${pageContext.request.contextPath}/app/client/extensions">Prolonger</a>
        <a href="${pageContext.request.contextPath}/app/client/license">Permis</a>
        <button type="button" class="rf-theme-toggle" data-theme-toggle>☾ Mode sombre</button>
        <form method="post" action="${pageContext.request.contextPath}/app/logout">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <button type="submit">Déconnexion</button>
        </form>
    </nav>
</header>

<main class="container">

    <section class="welcome">
        <h2>Bienvenue dans votre espace client !</h2>
        <p>
            Gérez vos locations et découvrez les véhicules disponibles
            avec RentFlow.
        </p>
    </section>

    <section class="cards">

        <article class="card">
            <h3>🚗 Catalogue des véhicules</h3>
            <p>Découvrez les voitures disponibles à la location.</p>
            <a href="${pageContext.request.contextPath}/app/client/catalogue">
                Voir le catalogue
            </a>
        </article>

        <article class="card">
            <h3>📋 Mes locations</h3>
            <p>Consultez vos réservations et leur état.</p>
            <a href="${pageContext.request.contextPath}/app/client/locations">
                Mes locations
            </a>
        </article>

        <article class="card">
            <h3>💳 Mes paiements</h3>
            <p>Consultez les paiements enregistrés pour vos locations.</p>
            <a href="${pageContext.request.contextPath}/app/client/paiements">Voir mes paiements</a>
        </article>

        <article class="card">
            <h3>💬 Messagerie RentFlow</h3>
            <p>Contactez directement l'équipe de l'agence.</p>
            <a href="${pageContext.request.contextPath}/app/client/chat">Ouvrir le chat</a>
        </article>

        <article class="card"><h3>⏳ Liste d’attente</h3><p>Recevez une alerte lorsqu’un véhicule se libère.</p><a href="${pageContext.request.contextPath}/app/client/waitlist">Mes demandes</a></article>
        <article class="card"><h3>↗ Prolongation</h3><p>Demandez une date de retour plus tardive.</p><a href="${pageContext.request.contextPath}/app/client/extensions">Prolonger une location</a></article>
        <article class="card"><h3>🪪 Permis</h3><p>Transmettez vos informations de permis pour vérification.</p><a href="${pageContext.request.contextPath}/app/client/license">Vérifier mon permis</a></article>

        <article class="card">
            <h3>👤 Mon profil</h3>
            <p>Consultez et gérez vos informations personnelles.</p>
            <a href="${pageContext.request.contextPath}/app/client/profil">
                Mon profil
            </a>
        </article>

    </section>

</main>

<footer class="site-footer">
    RentFlow © 2026 — Gestion intelligente de location
</footer>

<script src="${pageContext.request.contextPath}/js/app.js" defer></script>
<script src="${pageContext.request.contextPath}/js/confirmation.js" defer></script>
<script src="${pageContext.request.contextPath}/js/validation.js" defer></script>
</body>
</html>
