<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Messages block, included dynamically with <jsp:include>.
  - The flash message comes from the session (after a redirect) and is removed once shown.
  - The error message comes from the request (form shown again with an error).
--%>
<c:if test="${not empty sessionScope.flash}">
  <div class="alert alert-${sessionScope.flash.type}" role="status">
    <c:out value="${sessionScope.flash.text}" />
  </div>
  <c:remove var="flash" scope="session" />
</c:if>
<c:if test="${not empty requestScope.errorMessage}">
  <div class="alert alert-error" role="alert">
    <c:out value="${requestScope.errorMessage}" />
  </div>
</c:if>
