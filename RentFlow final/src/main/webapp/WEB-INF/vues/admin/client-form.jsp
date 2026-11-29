
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/vues/fragments/header.jsp" />
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp" />

<main class="container">

    <h1>
        ${mode == 'ajout' ? 'Ajouter un client' : 'Modifier un client'}
    </h1>

    <form class="card form-grid"
          method="post"
          action="${mode == 'modification'
              ? pageContext.request.contextPath.concat('/app/client-modifier')
              : pageContext.request.contextPath.concat('/app/client-ajouter')}">

        <!-- Identifiant du client en mode modification -->
        <c:if test="${mode == 'modification'}">
            <input type="hidden" name="id"
                   value="${client.id}">
        </c:if>

        <!-- Jeton de sécurité CSRF -->
        <input type="hidden" name="_csrf"
               value="${sessionScope.csrfToken}">

        <!-- Nom -->
        <label>
            Nom
            <input type="text"
                   name="nom"
                   required
                   value="${client.nom}">
        </label>

        <!-- Prénom -->
        <label>
            Prénom
            <input type="text"
                   name="prenom"
                   required
                   value="${client.prenom}">
        </label>

        <!-- Email -->
        <label>
            Email
            <input type="email"
                   name="email"
                   required
                   value="${client.email}">
        </label>

        <!-- Téléphone -->
        <label>
            Téléphone
            <input type="tel"
                   name="telephone"
                   required
                   value="${client.telephone}">
        </label>

        <!-- Adresse -->
        <label>
            Adresse
            <input type="text"
                   name="adresse"
                   value="${client.adresse}">
        </label>

        <!-- Numéro de permis -->
        <label>
            Numéro de permis
            <input type="text"
                   name="numeroPermis"
                   required
                   value="${client.numeroPermis}">
        </label>

        <!-- Mot de passe uniquement lors de l'ajout -->
        <c:if test="${mode == 'ajout'}">
            <label>
                Mot de passe initial
               <input type="password"
       name="motDePasse"
       required
       pattern=".{8,}"
       title="Le mot de passe doit contenir au moins 8 caractères">
            </label>
        </c:if>

        <!-- Boutons -->
        <div class="actions">
            <button type="submit">
                Enregistrer
            </button>

            <a href="${pageContext.request.contextPath}/app/clients">
                Annuler
            </a>
        </div>

    </form>

</main>

<jsp:include page="/WEB-INF/vues/fragments/footer.jsp" />
