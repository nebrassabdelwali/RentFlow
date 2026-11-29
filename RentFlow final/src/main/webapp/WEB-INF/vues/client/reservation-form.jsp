<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/>
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>

<div class="page-header">
  <h1>Réserver un véhicule</h1>
</div>

<form class="card" method="post" action="<c:url value='/app/client/reserver'/>" novalidate data-validate data-estimation>
  <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

  <div class="form-grid">
    <div class="form-group form-group--full">
      <label for="vehiculeId" class="required">Véhicule</label>
      <select id="vehiculeId" name="vehiculeId" required data-role="vehicule">
        <option value="" data-prix="">-- Choisir un véhicule --</option>
        <c:forEach var="v" items="${vehicules}">
          <option value="${v.id}" data-prix="<c:out value='${v.prixJournalier}'/>"
                  ${v.id == vehiculeIdChoisi ? 'selected' : ''}>
            <c:out value="${v.marque}"/> <c:out value="${v.modele}"/> -
            <fmt:formatNumber value="${v.prixJournalier}" minFractionDigits="2" maxFractionDigits="2"/> MAD / jour
          </option>
        </c:forEach>
      </select>
    </div>

    <div class="form-group">
      <label for="debut" class="required">Date de début</label>
      <input type="date" id="debut" name="dateDebut" required data-role="debut" value="<c:out value='${debut}'/>">
    </div>

    <div class="form-group">
      <label for="fin" class="required">Date de fin (jour de retour)</label>
      <input type="date" id="fin" name="dateFin" required data-role="fin" data-rule="date-fin" data-debut="#debut"
             value="<c:out value='${fin}'/>">
      <p class="form-hint">Le jour de retour est libre : une autre location peut commencer ce jour-là.</p>
    </div>

    <div class="form-group form-group--full">
      <output class="estimation" data-estimation-sortie aria-live="polite"></output>
    </div>
  </div>

  <div class="form-actions">
    <button type="submit" class="btn btn--primaire">Réserver</button>
    <a class="btn btn--secondaire" href="<c:url value='/app/client/catalogue'/>">Retour au catalogue</a>
  </div>
</form>

<jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>