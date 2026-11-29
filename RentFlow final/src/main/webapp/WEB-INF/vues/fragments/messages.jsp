<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty sessionScope.succes}"><div class="notice success"><c:out value="${sessionScope.succes}"/></div><c:remove var="succes" scope="session"/></c:if>
<c:if test="${not empty sessionScope.erreur}"><div class="notice error"><c:out value="${sessionScope.erreur}"/></div><c:remove var="erreur" scope="session"/></c:if>
<c:if test="${not empty sessionScope.flashSucces}"><div class="notice success"><c:out value="${sessionScope.flashSucces}"/></div><c:remove var="flashSucces" scope="session"/></c:if>
<c:if test="${not empty sessionScope.flashErreur}"><div class="notice error"><c:out value="${sessionScope.flashErreur}"/></div><c:remove var="flashErreur" scope="session"/></c:if>
<c:if test="${not empty erreur}"><div class="notice error"><c:out value="${erreur}"/></div></c:if>
