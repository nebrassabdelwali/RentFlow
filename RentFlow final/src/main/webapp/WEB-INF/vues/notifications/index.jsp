
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/vues/fragments/header.jsp" />
<jsp:include page="/WEB-INF/vues/fragments/messages.jsp" />

<main class="container">

    <div class="page-title">
        <h1>Notifications &amp; suivi</h1>

        <form method="post">
            <input type="hidden" name="_csrf"
                   value="<c:out value='${sessionScope.csrfToken}'/>" />
            <input type="hidden" name="id" value="all" />
            <button type="submit">Tout marquer comme lu</button>
        </form>
    </div>

    <section class="rf-notifications">

        <c:forEach var="n" items="${notifications}">

            <article class="rf-notice ${n.lu ? 'is-read' : 'is-new'}">

                <span class="rf-notice-icon">
                    <c:choose>
                        <c:when test="${n.type == 'MESSAGE'}">✉</c:when>
                        <c:when test="${n.type == 'RESERVATION'}">▣</c:when>
                        <c:otherwise>•</c:otherwise>
                    </c:choose>
                </span>

                <div class="rf-notice-content">
                    <b><c:out value="${n.titre}" /></b>

                    <p><c:out value="${n.contenu}" /></p>

                    <small><c:out value="${n.date}" /></small>

                    <c:if test="${not empty n.lien}">
                        <a href="<c:url value='${n.lien}'/>">Ouvrir</a>
                    </c:if>
                </div>

                <c:if test="${not n.lu}">
                    <form method="post" class="rf-notice-action">
                        <input type="hidden" name="_csrf"
                               value="<c:out value='${sessionScope.csrfToken}'/>" />
                        <input type="hidden" name="id"
                               value="<c:out value='${n.id}'/>" />
                        <button type="submit">Marquer lu</button>
                    </form>
                </c:if>

            </article>

        </c:forEach>

        <c:if test="${empty notifications}">
            <p class="rf-notice-empty">
                Aucune notification pour le moment.
            </p>
        </c:if>

    </section>

</main>

<style>
.rf-notifications {
    display: grid;
    gap: 10px;
}

.rf-notice {
    display: flex;
    align-items: flex-start;
    gap: 13px;
    padding: 16px;
    background: #fff;
    border: 1px solid #e5eaf2;
    border-radius: 12px;
}

.rf-notice.is-new {
    border-left: 4px solid #2563eb;
    background: #f9fbff;
}

.rf-notice.is-read {
    opacity: 0.8;
}

.rf-notice-icon {
    width: 34px;
    height: 34px;
    min-width: 34px;
    border-radius: 10px;
    background: #eaf1ff;
    display: grid;
    place-items: center;
    color: #2458a6;
}

.rf-notice-content {
    flex: 1;
    min-width: 0;
}

.rf-notice b {
    font-size: 13px;
}

.rf-notice p {
    margin: 4px 0;
    color: #59677d;
    font-size: 12px;
}

.rf-notice small {
    font-size: 10px;
    color: #94a0b0;
}

.rf-notice a {
    display: inline-block;
    margin-left: 12px;
    font-size: 11px;
}

.rf-notice-action {
    margin-left: auto;
}

.rf-notice button {
    font-size: 10px;
    padding: 6px 9px;
    cursor: pointer;
}

.rf-notice-empty {
    padding: 35px;
    text-align: center;
    color: #8290a4;
    background: #fff;
    border-radius: 12px;
}

@media (max-width: 600px) {
    .rf-notice {
        flex-wrap: wrap;
    }

    .rf-notice-action {
        width: 100%;
        margin-left: 47px;
    }
}
</style>

<jsp:include page="/WEB-INF/vues/fragments/footer.jsp" />
