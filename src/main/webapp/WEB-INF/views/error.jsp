<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Generic error page. It is used by web.xml (error-page) and by BaseServlet when the
  application could not start. It never shows technical details; those go to the log.
--%>
<c:set var="pageTitle" value="Error" />
<c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="card" style="max-width:640px;">
  <div class="card-header">
    <h2>
      <c:choose>
        <c:when test="${statusCode == 404}">Página no encontrada</c:when>
        <c:when test="${statusCode == 403}">Solicitud no permitida</c:when>
        <c:when test="${statusCode == 400 || statusCode == 405}">Solicitud no válida</c:when>
        <c:when test="${not empty errorMessage}">La aplicación no está disponible</c:when>
        <c:otherwise>Ocurrió un error inesperado</c:otherwise>
      </c:choose>
    </h2>
  </div>
  <div class="card-body">
    <p>
      <c:choose>
        <c:when test="${statusCode == 404}">La dirección solicitada no existe.</c:when>
        <c:when test="${statusCode == 403}">
          El formulario expiró o no es válido. Vuelva a abrirlo e intente de nuevo.
        </c:when>
        <c:when test="${statusCode == 400 || statusCode == 405}">La operación solicitada no es válida.</c:when>
        <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}" /></c:when>
        <c:otherwise>Intente de nuevo más tarde. El detalle quedó registrado en el log del servidor.</c:otherwise>
      </c:choose>
    </p>
    <a href="${pageContext.request.contextPath}/products" class="btn btn-primary">Ir a productos</a>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
