<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %><%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/><jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<main class="container"><h1>Mes paiements</h1><p>Historique comptable des paiements associés à vos locations.</p>
<table><thead><tr><th>Date</th><th>Location</th><th>Véhicule</th><th>Montant</th><th>Moyen</th><th>Statut</th></tr></thead><tbody>
<c:forEach var="p" items="${paiements}"><tr><td><c:out value="${p.datePaiementFormatee}"/></td><td>#${p.locationId}</td><td><c:out value="${p.libelleVehicule}"/></td><td><fmt:formatNumber value="${p.montant}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td><td><c:out value="${p.moyen.libelle}"/></td><td><c:out value="${p.statut.libelle}"/></td></tr></c:forEach>
<c:if test="${empty paiements}"><tr><td colspan="6">Aucun paiement enregistré pour vos locations.</td></tr></c:if></tbody></table></main><jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
