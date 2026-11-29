<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/>
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>

<div class="page-header">
  <h1>Paiements</h1>
  <a class="btn btn--primaire" href="<c:url value='/app/admin/paiements/ajouter'/>">Enregistrer un paiement</a>
</div>

<c:choose>
  <c:when test="${empty paiements}">
    <div class="empty-state">
      <p>Aucun paiement enregistré.</p>
      <a class="btn btn--primaire" href="<c:url value='/app/admin/paiements/ajouter'/>">Enregistrer un paiement</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="table-wrapper">
      <table class="table table--cards">
        <caption class="visually-hidden">Liste des paiements</caption>
        <thead>
          <tr>
            <th scope="col">N°</th>
            <th scope="col">Location</th>
            <th scope="col">Client</th>
            <th scope="col">Véhicule</th>
            <th scope="col">Date</th>
            <th scope="col" class="num">Montant</th>
            <th scope="col">Moyen</th>
            <th scope="col">Statut</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${paiements}">
            <tr>
              <td data-label="N°"><c:out value="${p.id}"/></td>
              <td data-label="Location">#<c:out value="${p.locationId}"/></td>
              <td data-label="Client"><c:out value="${p.nomClient}"/></td>
              <td data-label="Véhicule"><c:out value="${p.libelleVehicule}"/></td>
              <td data-label="Date"><c:out value="${p.datePaiementFormatee}"/></td>
              <td data-label="Montant" class="num">
                <fmt:formatNumber value="${p.montant}" minFractionDigits="2" maxFractionDigits="2"/> MAD
              </td>
              <td data-label="Moyen"><c:out value="${p.moyen.libelle}"/></td>
              <td data-label="Statut">
                <span class="badge badge--${p.statut.cssClass}"><c:out value="${p.statut.libelle}"/></span>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>