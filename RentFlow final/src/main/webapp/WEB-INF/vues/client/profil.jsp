<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/><jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<main class="container"><h1>Mon profil</h1><form class="card form-grid" method="post" action="<c:url value='/app/client/profil'/>"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
<label>Nom<input name="nom" required value="<c:out value='${client.nom}'/>"></label><label>Prénom<input name="prenom" required value="<c:out value='${client.prenom}'/>"></label>
<label>Email<input type="email" name="email" required value="<c:out value='${client.email}'/>"></label><label>Téléphone<input name="telephone" required value="<c:out value='${client.telephone}'/>"></label>
<label>Adresse<input name="adresse" value="<c:out value='${client.adresse}'/>"></label><label>Numéro de permis<input name="numeroPermis" required value="<c:out value='${client.numeroPermis}'/>"></label><button type="submit">Enregistrer</button></form></main><jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
