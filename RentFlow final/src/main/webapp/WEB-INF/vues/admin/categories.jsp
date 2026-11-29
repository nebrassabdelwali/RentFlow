<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/><jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<main class="container"><div class="page-title"><h1>Catégories</h1><a class="button" href="<c:url value='/app/admin/categorie-ajouter'/>">Ajouter</a></div>
<table><thead><tr><th>Nom</th><th>Description</th><th>Actions</th></tr></thead><tbody><c:forEach var="c" items="${categories}"><tr><td><c:out value="${c.nom}"/></td><td><c:out value="${c.description}"/></td><td><a href="<c:url value='/app/categorie-modifier'><c:param name='id' value='${c.id}'/></c:url>">Modifier</a>
<form method="post" action="<c:url value='/app/categorie-supprimer'/>" class="inline"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden" name="id" value="${c.id}"><button type="submit">Supprimer</button></form></td></tr></c:forEach>
<c:if test="${empty categories}"><tr><td colspan="3">Aucune catégorie.</td></tr></c:if></tbody></table></main><jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
