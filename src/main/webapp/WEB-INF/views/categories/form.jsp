<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Category form. Opened by GET (action=new or action=edit) and sent by POST to
  CategoryServlet (action=create or action=update). Request attribute: form.
--%>
<c:set var="isEdit" value="${not empty form.categoryId}" />
<c:set var="pageTitle" value="${isEdit ? 'Modificar categoría' : 'Registrar categoría'}" />
<c:set var="activeMenu" value="categories" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<nav class="breadcrumb" aria-label="Ruta de navegación">
  <a href="${pageContext.request.contextPath}/categories">Categorías</a>
  <span aria-hidden="true">&#8250;</span>
  <span class="current">${isEdit ? 'Modificar' : 'Nueva'}</span>
</nav>

<div class="card" style="max-width:640px;">
  <div class="card-header">
    <h2><c:out value="${pageTitle}" /></h2>
    <p>Los campos marcados con * son obligatorios.</p>
  </div>
  <div class="card-body">
    <jsp:include page="/WEB-INF/views/layout/messages.jsp" />

    <form method="post" action="${pageContext.request.contextPath}/categories">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
      <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
      <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${fn:escapeXml(form.categoryId)}">
      </c:if>

      <div class="field">
        <label for="name">Nombre *</label>
        <input type="text" id="name" name="name" value="${fn:escapeXml(form.name)}" maxlength="50" required>
      </div>

      <div class="field">
        <label for="description">Descripción</label>
        <input type="text" id="description" name="description" value="${fn:escapeXml(form.description)}"
               maxlength="150">
      </div>

      <div class="flex-between" style="margin-top:var(--space-5);">
        <span class="text-muted" style="font-size:var(--font-size-xs);">
          Los datos se validan también en el servidor.
        </span>
        <div style="display:flex; gap:var(--space-2);">
          <a href="${pageContext.request.contextPath}/categories" class="btn btn-secondary">Cancelar</a>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </div>
    </form>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
