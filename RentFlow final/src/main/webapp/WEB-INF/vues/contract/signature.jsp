
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Signature électronique | RentFlow</title>

    <link rel="stylesheet" href="<c:url value='/css/contract.css' />">
</head>
<body>

<main class="contract-paper">

    <header>
        <div class="contract-logo">R</div>
        <div>
            <b>RENTFLOW PRO</b>
            <small>SIGNATURE ÉLECTRONIQUE</small>
        </div>
    </header>

    <h1>Signer votre contrat</h1>

    <p class="contract-intro">
        Vérifiez les informations de votre location avant de confirmer votre signature.
    </p>

    <section>
        <h2>Réservation #<c:out value="${location.id}" /></h2>

        <div class="contract-grid">

            <div>
                <small>Véhicule</small>
                <b><c:out value="${location.libelleVehicule}" /></b>
            </div>

            <div>
                <small>Période</small>
                <b>
                    <c:out value="${location.dateDebutFormatee}" />
                    au
                    <c:out value="${location.dateFinFormatee}" />
                </b>
            </div>

            <div>
                <small>Montant total</small>
                <b>
                    <c:out value="${location.prixTotal}" /> MAD
                </b>
            </div>

        </div>
    </section>

    <c:choose>

        <c:when test="${alreadySigned}">

            <div class="rf-signed">
                <b>✓ Contrat déjà signé</b>

                <p>
                    Signataire :
                    <c:out value="${signedName}" />
                </p>

                <small>
                    Date :
                    <c:out value="${signedAt}" />
                </small>
            </div>

        </c:when>

        <c:otherwise>

            <form method="post" class="rf-sign-form">

                <input
                    type="hidden"
                    name="_csrf"
                    value="<c:out value='${sessionScope.csrfToken}' />"
                >

                <label for="typedName">
                    Nom complet (signature)
                </label>

                <input
                    type="text"
                    id="typedName"
                    name="typedName"
                    maxlength="160"
                    minlength="3"
                    autocomplete="name"
                    required
                    placeholder="Votre nom et prénom"
                >

                <label class="rf-consent">
                    <input
                        type="checkbox"
                        name="consent"
                        value="yes"
                        required
                    >

                    <span>
                        Je confirme avoir lu les informations du contrat
                        et j'accepte de le signer électroniquement.
                    </span>
                </label>

                <button type="submit">
                    Confirmer ma signature
                </button>

            </form>

        </c:otherwise>

    </c:choose>

    <p class="contract-note">
        Cette signature est associée à votre compte RentFlow connecté
        et horodatée dans le système.
    </p>

</main>

</body>
</html>
