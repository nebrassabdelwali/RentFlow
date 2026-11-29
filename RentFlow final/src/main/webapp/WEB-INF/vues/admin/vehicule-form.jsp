<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/>
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<main class="container">
<h1>${vehicule.id <= 0 ? 'Ajouter un véhicule' : 'Modifier un véhicule'}</h1>
<c:if test="${not empty erreurs}"><ul class="errors"><c:forEach var="e" items="${erreurs}"><li><c:out value="${e}"/></li></c:forEach></ul></c:if>
<form class="card form-grid" method="post" action="${vehicule.id > 0 ? pageContext.request.contextPath.concat('/app/vehicule-modifier') : pageContext.request.contextPath.concat('/app/vehicule-ajouter')}">
<c:if test="${vehicule.id > 0}"><input type="hidden" name="id" value="${vehicule.id}"></c:if>
<input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
<label>Marque<input name="marque" required maxlength="60" value="<c:out value='${vehicule.marque}'/>"></label>
<label>Modèle<input name="modele" required maxlength="60" value="<c:out value='${vehicule.modele}'/>"></label>
<label>Immatriculation<input name="immatriculation" required maxlength="20" value="<c:out value='${vehicule.immatriculation}'/>"></label>
<label>Catégorie<select name="categorieId" required><option value="">Choisir</option><c:forEach var="c" items="${categories}"><option value="${c.id}" ${c.id == vehicule.categorieId ? 'selected' : ''}><c:out value="${c.nom}"/></option></c:forEach></select></label>
<label>Prix journalier (MAD)<input name="prixJournalier" type="number" min="0.01" step="0.01" required value="<c:out value='${vehicule.prixJournalier}'/>"></label>
<label>Statut<select name="statut" required><c:forEach var="s" items="${statutsVehicule}"><option value="${s.code}" ${s == vehicule.statut ? 'selected' : ''}><c:out value="${s.libelle}"/></option></c:forEach></select></label>
<label class="wide">Photo (chemin relatif)<input name="photo" maxlength="255" data-photo-input value="<c:out value='${vehicule.photo}'/>"></label>
<div class="wide rf-photo-preview"><span>Aperçu de la photo</span><img data-photo-preview data-base="${pageContext.request.contextPath}/" data-fallback="<c:url value='/images/vehicules/default.svg'/>" src="${pageContext.request.contextPath}/${vehicule.photo}" alt="Aperçu du véhicule"></div>
<label class="wide">Description<textarea name="description" maxlength="500"><c:out value="${vehicule.description}"/></textarea></label>
<div class="actions"><button type="submit">Enregistrer</button><a href="<c:url value='/app/vehicules'/>">Annuler</a></div>
</form></main>
<jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
