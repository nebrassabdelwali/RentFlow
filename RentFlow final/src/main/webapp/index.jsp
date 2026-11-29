<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="RentFlow — plateforme de gestion et de réservation de véhicules.">
    <title>RentFlow | Location de véhicules</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/landing.css">

</head>
<body>
<header>
    <div class="brand"><img src="${pageContext.request.contextPath}/images/rentflow-mark.svg" alt=""> <span>RentFlow</span></div>
    <a class="top-link" href="${pageContext.request.contextPath}/app/login">Se connecter&nbsp; →</a>
</header>
<main>
    <section>
        <span class="eyebrow">Location simple · Gestion intelligente</span>
        <h1>Votre prochain trajet commence <span>ici.</span></h1>
        <p class="intro">Bienvenue sur RentFlow, votre plateforme de gestion de location de véhicules. Consultez le catalogue, choisissez votre véhicule et gérez vos réservations depuis un espace unique.</p>
        <div class="actions">
            <a class="btn primary" href="${pageContext.request.contextPath}/app/login">Accéder à mon espace&nbsp; →</a>
            <a class="btn secondary" href="${pageContext.request.contextPath}/app/client/catalogue">Découvrir les véhicules</a>
        </div>
    </section>
    <aside class="panel">
        <h2>Une expérience claire et pratique</h2>
        <p>Les outils essentiels pour les clients et l'équipe de gestion.</p>
        <div class="feature"><span class="feature-icon">🚘</span><div><strong>Catalogue de véhicules</strong><small>Consultez les véhicules disponibles et leurs informations.</small></div></div>
        <div class="feature"><span class="feature-icon">📅</span><div><strong>Réservations organisées</strong><small>Effectuez une demande et retrouvez vos locations.</small></div></div>
        <div class="feature"><span class="feature-icon">🔐</span><div><strong>Espace sécurisé</strong><small>Un accès adapté au profil client ou administrateur.</small></div></div>
    </aside>
</main>
<footer>© RentFlow — Projet académique EST Khénifra</footer>
</body>
</html>
