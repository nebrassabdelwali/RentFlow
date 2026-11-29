<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>RentFlow PRO | Gestion des clients</title>
<link rel="stylesheet" href="<c:url value='/css/style.css'/>">
<link rel="stylesheet" href="<c:url value='/css/admin-dashboard.css'/>">
<style>
.rf-client-page{display:grid;gap:18px}.rf-client-hero{display:flex;align-items:center;justify-content:space-between;gap:16px;padding:22px 24px;border-radius:17px;background:linear-gradient(115deg,#102b49,#17618a);color:#fff;box-shadow:0 14px 30px #102b4920}.rf-client-hero h2{margin:3px 0 5px;font-size:23px;color:#fff}.rf-client-hero p{margin:0;color:#c6d9e9;font-size:13px}.rf-client-hero .rf-eyebrow{color:#79e2dc}.rf-client-hero-actions{display:flex;gap:9px;flex-wrap:wrap}.rf-client-hero-actions a{padding:10px 13px;border-radius:9px;background:#ffffff18;border:1px solid #ffffff36;color:#fff;text-decoration:none;font-size:12px;font-weight:750}.rf-client-hero-actions a.primary{background:#20b8b1;border-color:#20b8b1;color:#092c43}.rf-client-toolbar{display:flex;justify-content:space-between;align-items:center;gap:14px;flex-wrap:wrap}.rf-client-search{display:flex;gap:9px;flex:1;max-width:650px}.rf-client-search input{flex:1;min-width:180px;padding:11px 13px;border:1px solid #dce5ef;border-radius:9px;font:inherit;background:#fff}.rf-client-search button{border:0;border-radius:9px;background:#1769aa;color:#fff;padding:10px 17px;font-weight:750;cursor:pointer}.rf-client-table-card{background:#fff;border:1px solid #e1e9f1;border-radius:15px;overflow:hidden;box-shadow:0 10px 26px #102b490d}.rf-client-table-title{padding:17px 20px;border-bottom:1px solid #edf1f6}.rf-client-table-title h3{margin:0;color:#193652;font-size:15px}.rf-client-table-title p{margin:4px 0 0;color:#8a9aae;font-size:11px}.rf-client-table-scroll{overflow:auto}.rf-client-table{width:100%;border-collapse:collapse;min-width:780px}.rf-client-table th{padding:13px 15px;text-align:left;background:#f5f8fb;color:#60758b;font-size:10px;text-transform:uppercase;letter-spacing:.08em}.rf-client-table td{padding:13px 15px;border-top:1px solid #edf1f5;color:#344b62;font-size:12px;vertical-align:middle}.rf-client-table tr:hover td{background:#f9fbfd}.rf-client-name{font-weight:800;color:#183b59}.rf-client-id{display:inline-flex;padding:4px 8px;border-radius:7px;background:#edf5fa;color:#42627d;font-size:10px;font-weight:800}.rf-client-actions{display:flex;gap:6px;align-items:center}.rf-client-actions a,.rf-client-actions button{display:inline-flex;align-items:center;justify-content:center;padding:7px 9px;border:1px solid #d9e4ee;border-radius:7px;background:#fff;color:#24577d;text-decoration:none;font-size:10px;font-weight:750;cursor:pointer}.rf-client-actions button{border-color:#f3d7d9;color:#a83e4a}.rf-client-empty{padding:30px!important;text-align:center;color:#8a9aae!important}.rf-client-alert{padding:12px 15px;border-radius:10px;background:#fff1f0;color:#a33b3b;font-size:12px}
@media(max-width:760px){.rf-client-hero{align-items:flex-start;flex-direction:column}.rf-client-toolbar,.rf-client-search{width:100%}.rf-client-search{max-width:none}.rf-client-hero h2{font-size:20px}}
</style>
</head>
<body class="rf-dashboard">
<div class="rf-shell">
<aside class="rf-sidebar" id="rfSidebar">
 <a class="rf-brand" href="<c:url value='/app/dashboard'/>"><img class="rf-brand-mark-img" src="<c:url value='/images/rentflow-mark.svg'/>" alt=""><span><b>RentFlow</b><small>PRO MANAGEMENT</small></span></a>
 <div class="rf-nav-caption">ESPACE AGENCE</div>
 <nav class="rf-nav">
  <a href="<c:url value='/app/dashboard'/>"><span>▦</span> Tableau de bord</a>
  <a href="<c:url value='/app/vehicules'/>"><span>🚘</span> Véhicules</a>
  <a class="is-active" href="<c:url value='/app/clients'/>"><span>♙</span> Clients</a>
  <a href="<c:url value='/app/locations'/>"><span>▣</span> Locations</a>
  <a href="<c:url value='/app/admin/paiements'/>"><span>◈</span> Paiements</a>
  <a href="<c:url value='/app/admin/categories'/>"><span>▤</span> Catégories</a>
  <a href="<c:url value='/app/admin/chat'/>"><span>✉</span> Messagerie</a>
  <a href="<c:url value='/app/admin/extensions'/>"><span>↗</span> Prolongations</a>
  <a href="<c:url value='/app/admin/licenses'/>"><span>▤</span> Vérifier permis</a>
  <a href="<c:url value='/app/admin/deposits'/>"><span>◈</span> Cautions</a>
  <a href="<c:url value='/app/admin/notifications'/>"><span>♢</span> Notifications</a>
 </nav>
 <div class="rf-sidebar-bottom"><span class="rf-online-dot"></span> Système opérationnel
  <form method="post" action="<c:url value='/app/logout'/>"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><button type="submit" class="rf-logout">↪ Déconnexion</button></form>
 </div>
</aside>
<main class="rf-main">
 <header class="rf-topbar"><button class="rf-menu" type="button" id="rfMenu" aria-label="Ouvrir le menu">☰</button><div><p class="rf-eyebrow">GESTION DE LA RELATION CLIENT</p><h1>Gestion des clients</h1></div><div class="rf-top-right"><span class="rf-date" id="rfToday"></span><button type="button" class="rf-theme-toggle" data-theme-toggle>☾ Mode sombre</button><span class="rf-avatar">A</span></div></header>
 <div class="rf-content rf-client-page">
  <section class="rf-client-hero"><div><span class="rf-eyebrow">BASE CLIENTS</span><h2>Vos clients, au même endroit.</h2><p>Recherchez, consultez et mettez à jour les dossiers de vos clients.</p></div><div class="rf-client-hero-actions"><a class="primary" href="<c:url value='/app/client-ajouter'/>">＋ Ajouter un client</a><a href="<c:url value='/app/admin/notifications'/>">Voir les notifications</a></div></section>
  <c:if test="${not empty erreur}"><div class="rf-client-alert"><c:out value="${erreur}"/></div></c:if>
  <section class="rf-client-toolbar"><form class="rf-client-search" method="get" action="<c:url value='/app/clients'/>"><input type="search" name="motCle" placeholder="Rechercher par nom, prénom, téléphone ou email…" value="<c:out value='${motCle}'/>"/><button type="submit">Rechercher</button></form><span class="rf-section-note">Annuaire des clients RentFlow</span></section>
  <section class="rf-client-table-card"><div class="rf-client-table-title"><h3>Liste des clients</h3><p>Informations de contact et dossier permis</p></div><div class="rf-client-table-scroll"><table class="rf-client-table"><thead><tr><th>Client</th><th>Téléphone</th><th>Adresse</th><th>Permis</th><th>Actions</th></tr></thead><tbody>
  <c:forEach var="client" items="${clients}"><tr><td><span class="rf-client-id">#<c:out value="${client.id}"/></span><div class="rf-client-name"><c:out value="${client.prenom}"/> <c:out value="${client.nom}"/></div></td><td><c:out value="${client.telephone}"/></td><td><c:out value="${client.adresse}"/></td><td><c:choose><c:when test="${not empty client.numeroPermis}"><span class="rf-client-id"><c:out value="${client.numeroPermis}"/></span></c:when><c:otherwise><span>Non renseigné</span></c:otherwise></c:choose></td><td><div class="rf-client-actions"><a href="<c:url value='/app/client-modifier'><c:param name='id' value='${client.id}'/></c:url>">Modifier</a><form method="post" action="<c:url value='/app/client-supprimer'/>" data-confirm="Supprimer définitivement ce client ?"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden" name="id" value="${client.id}"><button type="submit">Supprimer</button></form></div></td></tr></c:forEach>
  <c:if test="${empty clients}"><tr><td colspan="5" class="rf-client-empty">Aucun client trouvé pour cette recherche.</td></tr></c:if>
  </tbody></table></div></section>
  <footer class="rf-footer">© <span id="rfYear"></span> RentFlow PRO · Gestion intelligente de votre agence</footer>
 </div>
</main></div>
<script>(function(){var b=document.body,s=document.getElementById('rfSidebar'),m=document.getElementById('rfMenu');if(m)m.addEventListener('click',function(){b.classList.toggle('rf-sidebar-open');});var d=new Date(),t=document.getElementById('rfToday'),y=document.getElementById('rfYear');if(t)t.textContent=d.toLocaleDateString('fr-FR',{weekday:'long',day:'numeric',month:'long',year:'numeric'});if(y)y.textContent=d.getFullYear();})();</script>
<script src="<c:url value='/js/app.js'/>" defer></script><script src="<c:url value='/js/confirmation.js'/>" defer></script><script src="<c:url value='/js/validation.js'/>" defer></script>
</body></html>
