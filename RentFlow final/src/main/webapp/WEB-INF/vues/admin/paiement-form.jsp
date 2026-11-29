<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/>
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>

<div class="page-header">
  <h1>Enregistrer un paiement</h1>
</div>

<p class="form-hint">Simple enregistrement comptable : aucune donnée de carte n'est saisie ni transmise.</p>

<form class="card" method="post" action="<c:url value='/app/admin/paiement-ajouter'/>" novalidate data-validate>
  <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

  <div class="form-grid">
    <div class="form-group form-group--full">
      <label for="locationId" class="required">Location</label>
      <select id="locationId" name="locationId" required>
        <option value="">-- Choisir une location --</option>
        <c:forEach var="l" items="${locations}">
          <option value="${l.id}" ${l.id == paiement.locationId ? 'selected' : ''}>
            #<c:out value="${l.id}"/> - <c:out value="${l.nomClient}"/> - <c:out value="${l.libelleVehicule}"/>
            (<c:out value="${l.statut.libelle}"/>, reste
            <fmt:formatNumber value="${l.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/> MAD)
          </option>
        </c:forEach>
      </select>
    </div>

    <div class="form-group">
      <label for="montant" class="required">Montant (MAD)</label>
      <input type="text" id="montant" name="montant" inputmode="decimal" required data-rule="prix"
             value="<c:out value='${paiement.montant}'/>">
    </div>

    <div class="form-group">
      <label for="datePaiement">Date (facultative, aujourd'hui par défaut)</label>
      <input type="date" id="datePaiement" name="datePaiement"
             value="<c:out value='${datePaiementSaisie}'/>">
    </div>

    <div class="form-group">
      <label for="moyen" class="required">Moyen de paiement</label>
      <select id="moyen" name="moyen" required>
        <option value="">-- Choisir --</option>
        <c:forEach var="m" items="${moyens}">
          <option value="${m.code}" ${m == paiement.moyen ? 'selected' : ''}><c:out value="${m.libelle}"/></option>
        </c:forEach>
      </select>
    </div>

    <div class="form-group">
      <label for="statut" class="required">Statut</label>
      <select id="statut" name="statut" required>
        <option value="">-- Choisir --</option>
        <c:forEach var="s" items="${statuts}">
          <option value="${s.code}" ${s == paiement.statut ? 'selected' : ''}><c:out value="${s.libelle}"/></option>
        </c:forEach>
      </select>
    </div>
  </div>

  <div class="form-actions">
    <button type="submit" class="btn btn--primaire">Enregistrer</button>
    <a class="btn btn--secondaire" href="<c:url value='/app/admin/paiements'/>">Annuler</a>
  </div>
</form>

<jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>