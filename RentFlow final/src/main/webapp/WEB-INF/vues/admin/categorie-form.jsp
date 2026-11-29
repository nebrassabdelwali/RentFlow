<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/><jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<main class="container"><h1>${categorie.id <= 0 ? 'Ajouter une catégorie' : 'Modifier une catégorie'}</h1>
<form class="card form-grid" method="post"><c:choose><c:when test="${categorie.id > 0}"><input type="hidden" name="id" value="${categorie.id}"></c:when></c:choose>
<input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
<label>Nom<input name="nom" required maxlength="80" value="<c:out value='${categorie.nom}'/>"></label>
<label>Description<textarea name="description" maxlength="255"><c:out value="${categorie.description}"/></textarea></label>
<div class="actions"><button type="submit">Enregistrer</button><a href="<c:url value='/app/admin/categories'/>">Annuler</a></div></form></main><jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
