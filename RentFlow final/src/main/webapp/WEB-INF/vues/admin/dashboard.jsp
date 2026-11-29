
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>RentFlow PRO | Tableau de bord</title>

    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/admin-dashboard.css'/>">
</head>

<body class="rf-dashboard">

<div class="rf-shell">

    <aside class="rf-sidebar" id="rfSidebar">

        <a class="rf-brand" href="<c:url value='/app/dashboard'/>">
            <img class="rf-brand-mark-img"
                 src="<c:url value='/images/rentflow-mark.svg'/>"
                 alt="">
            <span>
                <b>RentFlow</b>
                <small>PRO MANAGEMENT</small>
            </span>
        </a>

        <div class="rf-nav-caption">ESPACE AGENCE</div>

        <nav class="rf-nav">
            <a class="is-active" href="<c:url value='/app/dashboard'/>">
                <span>▦</span> Tableau de bord
            </a>

            <a href="<c:url value='/app/vehicules'/>">
                <span>🚘</span> Véhicules
            </a>

            <a href="<c:url value='/app/clients'/>">
                <span>♙</span> Clients
            </a>

            <a href="<c:url value='/app/locations'/>">
                <span>▣</span> Locations
            </a>

            <a href="<c:url value='/app/admin/paiements'/>">
                <span>◈</span> Paiements
            </a>

            <a href="<c:url value='/app/admin/categories'/>">
                <span>▤</span> Catégories
            </a>

            <a href="<c:url value='/app/admin/chat'/>">
                <span>✉</span> Messagerie
                <span class="rf-nav-tag">CHAT</span>
            </a>

            <a href="<c:url value='/app/admin/extensions'/>">
                <span>↗</span> Prolongations
            </a>

            <a href="<c:url value='/app/admin/licenses'/>">
                <span>▤</span> Vérifier permis
            </a>

            <a href="<c:url value='/app/admin/deposits'/>">
                <span>◈</span> Cautions
            </a>

            <a href="<c:url value='/app/admin/notifications'/>">
                <span>♢</span> Notifications
            </a>
        </nav>

        <div class="rf-sidebar-bottom">
            <span class="rf-online-dot"></span>
            Système opérationnel

            <form method="post" action="<c:url value='/app/logout'/>">
                <input type="hidden"
                       name="_csrf"
                       value="<c:out value='${sessionScope.csrfToken}'/>">

                <button type="submit" class="rf-logout">
                    ↪ Déconnexion
                </button>
            </form>
        </div>

    </aside>

    <main class="rf-main">

        <header class="rf-topbar">

            <button class="rf-menu"
                    type="button"
                    id="rfMenu"
                    aria-label="Ouvrir le menu">
                ☰
            </button>

            <div>
                <p class="rf-eyebrow">VOTRE AGENCE EN UN COUP D'ŒIL</p>
                <h1>Tableau de bord</h1>
            </div>

            <div class="rf-top-right">
                <span class="rf-date" id="rfToday"></span>

                <button type="button"
                        class="rf-theme-toggle"
                        data-theme-toggle
                        aria-label="Changer le thème">
                    ☾ Mode sombre
                </button>

                <span class="rf-avatar">A</span>
            </div>

        </header>

        <div class="rf-content">

            <section class="rf-welcome">
                <div>
                    <span class="rf-welcome-kicker">RENTFLOW PRO</span>
                    <h2>Bienvenue dans votre espace de gestion</h2>
                    <p>
                        Pilotez votre flotte, vos réservations et vos revenus
                        depuis un seul endroit.
                    </p>
                </div>

                <div class="rf-welcome-art" aria-hidden="true">🚗</div>
            </section>

            <div class="rf-section-heading">
                <div>
                    <span class="rf-eyebrow">PERFORMANCE</span>
                    <h2>Vue générale</h2>
                </div>
                <span class="rf-section-note">
                    Statistiques globales de l'agence
                </span>
            </div>

            <section class="rf-stats">

                <article class="rf-stat rf-blue">
                    <span class="rf-stat-icon">🚘</span>
                    <p>Véhicules</p>
                    <strong>${nombreVehicules != null ? nombreVehicules : 0}</strong>
                    <small>Flotte enregistrée</small>
                </article>

                <article class="rf-stat rf-green">
                    <span class="rf-stat-icon">♙</span>
                    <p>Clients</p>
                    <strong>${nombreClients != null ? nombreClients : 0}</strong>
                    <small>Clients inscrits</small>
                </article>

                <article class="rf-stat rf-violet">
                    <span class="rf-stat-icon">▣</span>
                    <p>Locations</p>
                    <strong>${nombreLocations != null ? nombreLocations : 0}</strong>
                    <small>Toutes périodes</small>
                </article>

                <article class="rf-stat rf-amber">
                    <span class="rf-stat-icon">◈</span>
                    <p>Revenus globaux</p>
                    <strong>
                        <c:out value="${revenus}"/>
                        <em>MAD</em>
                    </strong>
                    <small>Paiements validés</small>
                </article>

                <article class="rf-stat rf-cyan">
                    <span class="rf-stat-icon">✓</span>
                    <p>Véhicules disponibles</p>
                    <strong>${vehiculesDisponibles != null ? vehiculesDisponibles : 0}</strong>
                    <small>Prêts à la location</small>
                </article>

                <article class="rf-stat rf-orange">
                    <span class="rf-stat-icon">◷</span>
                    <p>En attente</p>
                    <strong>${locationsEnAttente != null ? locationsEnAttente : 0}</strong>
                    <small>À traiter</small>
                </article>

                <article class="rf-stat rf-teal">
                    <span class="rf-stat-icon">✓</span>
                    <p>Confirmées</p>
                    <strong>${locationsConfirmees != null ? locationsConfirmees : 0}</strong>
                    <small>Réservations confirmées</small>
                </article>

            </section>

            <section class="rf-chart-panel">

                <div class="rf-section-heading">
                    <div>
                        <span class="rf-eyebrow">ANALYSE FINANCIÈRE</span>
                        <h2>Évolution des revenus</h2>
                    </div>

                    <span class="rf-section-note">
                        Paiements validés · 6 derniers mois
                    </span>
                </div>

                <div id="rfRevenueData" hidden="hidden">
                    <c:forEach var="point" items="${revenusMensuels}">
                        <span
                            data-label="<c:out value='${point.mois}'/>"
                            data-value="<c:out value='${point.total}'/>">
                        </span>
                    </c:forEach>
                </div>

                <div class="rf-chart-wrap">
                    <canvas id="rfRevenueChart"
                            role="img"
                            aria-label="Graphique des revenus mensuels">
                    </canvas>

                    <p id="rfChartEmpty" hidden="hidden">
                        Aucune donnée de paiement sur cette période.
                    </p>
                </div>

            </section>

            <section class="rf-daily-panel" id="rapport">

                <div class="rf-section-heading">
                    <div>
                        <span class="rf-eyebrow">SUIVI QUOTIDIEN</span>
                        <h2>Résumé de la journée</h2>
                    </div>

                    <span class="rf-live-label">
                        <i></i> Aujourd'hui
                    </span>
                </div>

                <div class="rf-daily-grid">

                    <div>
                        <span>Nouvelles réservations</span>
                        <strong>${nouvellesLocationsAujourdhui != null ? nouvellesLocationsAujourdhui : 0}</strong>
                        <small>Créées aujourd'hui</small>
                    </div>

                    <div>
                        <span>Départs</span>
                        <strong>${departsAujourdhui != null ? departsAujourdhui : 0}</strong>
                        <small>Véhicules à remettre</small>
                    </div>

                    <div>
                        <span>Retours</span>
                        <strong>${retoursAujourdhui != null ? retoursAujourdhui : 0}</strong>
                        <small>Véhicules à récupérer</small>
                    </div>

                    <div>
                        <span>Paiements</span>
                        <strong>${nombrePaiementsAujourdhui != null ? nombrePaiementsAujourdhui : 0}</strong>
                        <small>Validés aujourd'hui</small>
                    </div>

                    <div>
                        <span>Nouveaux clients</span>
                        <strong>${nouveauxClientsAujourdhui != null ? nouveauxClientsAujourdhui : 0}</strong>
                        <small>Comptes créés aujourd'hui</small>
                    </div>

                    <div>
                        <span>En maintenance</span>
                        <strong>${vehiculesEnMaintenance != null ? vehiculesEnMaintenance : 0}</strong>
                        <small>Véhicules à suivre</small>
                    </div>

                    <div class="rf-daily-revenue">
                        <span>Revenus du jour</span>
                        <strong>
                            <c:out value="${revenusAujourdhui != null ? revenusAujourdhui : 0}"/>
                            <em>MAD</em>
                        </strong>
                        <small>Encaissements validés</small>
                    </div>

                    <div class="rf-daily-revenue">
                        <span>Revenus du mois</span>
                        <strong>
                            <c:out value="${revenusMois != null ? revenusMois : 0}"/>
                            <em>MAD</em>
                        </strong>
                        <small>Total du mois en cours</small>
                    </div>

                </div>

            </section>

            <div class="rf-section-heading">
                <div>
                    <span class="rf-eyebrow">ACCÈS RAPIDE</span>
                    <h2>Actions principales</h2>
                </div>
            </div>

            <section class="rf-actions">

                <a href="<c:url value='/app/vehicules'/>">
                    <span>🚘</span>
                    <b>Gérer les véhicules</b>
                    <small>Consulter et mettre à jour la flotte</small>
                    <i>→</i>
                </a>

                <a href="<c:url value='/app/clients'/>">
                    <span>♙</span>
                    <b>Gérer les clients</b>
                    <small>Fiches et informations clients</small>
                    <i>→</i>
                </a>

                <a href="<c:url value='/app/locations'/>">
                    <span>▣</span>
                    <b>Gérer les locations</b>
                    <small>Suivre les réservations</small>
                    <i>→</i>
                </a>

                <a href="<c:url value='/app/admin/chat'/>">
                    <span>✉</span>
                    <b>Ouvrir le chat</b>
                    <small>Échanger avec les clients</small>
                    <i>→</i>
                </a>

                <a href="<c:url value='/app/admin/notifications'/>">
                    <span>🔔</span>
                    <b>Notifications</b>
                    <small>Suivre les événements</small>
                    <i>→</i>
                </a>

            </section>

            <footer class="rf-footer">
                © <span id="rfYear"></span> RentFlow PRO ·
                Gestion intelligente de votre agence
            </footer>

        </div>

    </main>

</div>

<script>
(function () {

    var body = document.body;
    var sidebar = document.getElementById('rfSidebar');
    var menu = document.getElementById('rfMenu');

    if (menu && sidebar) {

        menu.addEventListener('click', function () {
            body.classList.toggle('rf-sidebar-open');
        });

        document.addEventListener('click', function (event) {
            if (
                body.classList.contains('rf-sidebar-open') &&
                !sidebar.contains(event.target) &&
                !menu.contains(event.target)
            ) {
                body.classList.remove('rf-sidebar-open');
            }
        });
    }

    var date = new Date();
    var today = document.getElementById('rfToday');
    var year = document.getElementById('rfYear');

    if (today) {
        today.textContent = date.toLocaleDateString('fr-FR', {
            weekday: 'long',
            day: 'numeric',
            month: 'long',
            year: 'numeric'
        });
    }

    if (year) {
        year.textContent = date.getFullYear();
    }

    function drawRevenue() {

        var canvas = document.getElementById('rfRevenueChart');
        var source = document.getElementById('rfRevenueData');
        var empty = document.getElementById('rfChartEmpty');

        if (!canvas || !source || !empty) {
            return;
        }

        var rows = Array.prototype.map.call(
            source.querySelectorAll('span'),
            function (node) {
                return {
                    label: node.dataset.label || '',
                    value: Number(node.dataset.value) || 0
                };
            }
        );

        if (!rows.length) {
            empty.hidden = false;
            canvas.hidden = true;
            return;
        }

        empty.hidden = true;
        canvas.hidden = false;

        var width = Math.max(canvas.clientWidth, 320);
        var height = 250;
        var ratio = window.devicePixelRatio || 1;

        canvas.width = width * ratio;
        canvas.height = height * ratio;
        canvas.style.height = height + 'px';

        var ctx = canvas.getContext('2d');

        ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
        ctx.clearRect(0, 0, width, height);

        var pad = {
            l: 52,
            r: 16,
            t: 18,
            b: 42
        };

        var chartWidth = width - pad.l - pad.r;
        var chartHeight = height - pad.t - pad.b;

        var max = Math.max.apply(
            null,
            rows.map(function (row) {
                return row.value;
            })
        );

        max = max > 0 ? max * 1.18 : 1;

        ctx.font = '11px system-ui';
        ctx.textBaseline = 'middle';
        ctx.strokeStyle = '#e9eef5';
        ctx.fillStyle = '#8492a6';

        for (var i = 0; i <= 4; i++) {

            var y = pad.t + chartHeight * i / 4;

            ctx.beginPath();
            ctx.moveTo(pad.l, y);
            ctx.lineTo(width - pad.r, y);
            ctx.stroke();

            ctx.textAlign = 'right';

            ctx.fillText(
                Math.round(max * (1 - i / 4)).toLocaleString('fr-FR'),
                pad.l - 9,
                y
            );
        }

        var slot = chartWidth / rows.length;
        var barWidth = Math.min(42, slot * 0.55);

        rows.forEach(function (row, index) {

            var x = pad.l + index * slot + (slot - barWidth) / 2;
            var barHeight = row.value / max * chartHeight;
            var y = pad.t + chartHeight - barHeight;

            var gradient = ctx.createLinearGradient(
                0,
                y,
                0,
                pad.t + chartHeight
            );

            gradient.addColorStop(0, '#4f8df5');
            gradient.addColorStop(1, '#1d4ed8');

            ctx.fillStyle = gradient;
            ctx.beginPath();

            var radius = 7;

            ctx.moveTo(x + radius, y);
            ctx.lineTo(x + barWidth - radius, y);

            ctx.quadraticCurveTo(
                x + barWidth,
                y,
                x + barWidth,
                y + radius
            );

            ctx.lineTo(x + barWidth, pad.t + chartHeight);
            ctx.lineTo(x, pad.t + chartHeight);
            ctx.lineTo(x, y + radius);

            ctx.quadraticCurveTo(
                x,
                y,
                x + radius,
                y
            );

            ctx.fill();

            ctx.fillStyle = '#687991';
            ctx.textAlign = 'center';

            ctx.fillText(
                row.label,
                x + barWidth / 2,
                height - 17
            );
        });
    }

    drawRevenue();

    window.addEventListener('resize', drawRevenue);

})();
</script>

<script src="<c:url value='/js/app.js'/>" defer></script>
<script src="<c:url value='/js/confirmation.js'/>" defer></script>
<script src="<c:url value='/js/validation.js'/>" defer></script>

</body>
</html>
