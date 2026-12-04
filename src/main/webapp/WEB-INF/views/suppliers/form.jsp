<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Supplier form. Opened by GET (action=new or action=edit) and sent by POST to
  SupplierServlet (action=create or action=update). Request attribute: form.
--%>
<c:set var="isEdit" value="${not empty form.supplierId}" />
<c:set var="pageTitle" value="${isEdit ? 'Modificar proveedor' : 'Registrar proveedor'}" />
<c:set var="activeMenu" value="suppliers" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<nav class="breadcrumb" aria-label="Ruta de navegación">
  <a href="${pageContext.request.contextPath}/suppliers">Proveedores</a>
  <span aria-hidden="true">&#8250;</span>
  <span class="current">${isEdit ? 'Modificar' : 'Nuevo'}</span>
</nav>

<div class="card" style="max-width:720px;">
  <div class="card-header">
    <h2><c:out value="${pageTitle}" /></h2>
    <p>Los campos marcados con * son obligatorios.</p>
  </div>
  <div class="card-body">
    <jsp:include page="/WEB-INF/views/layout/messages.jsp" />

    <form method="post" action="${pageContext.request.contextPath}/suppliers">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
      <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
      <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${fn:escapeXml(form.supplierId)}">
      </c:if>

      <div class="form-row">
        <div class="field">
          <label for="company-name">Nombre de la empresa *</label>
          <input type="text" id="company-name" name="companyName" value="${fn:escapeXml(form.companyName)}"
                 maxlength="80" required>
        </div>
        <div class="field">
          <label for="tax-id">NIT *</label>
          <input type="text" id="tax-id" name="taxId" value="${fn:escapeXml(form.taxId)}" maxlength="20" required>
          <span class="hint">Ejemplo: 900123456-1</span>
        </div>
      </div>

      <div class="form-row">
        <div class="field">
          <label for="phone">Teléfono</label>
          <input type="tel" id="phone" name="phone" value="${fn:escapeXml(form.phone)}" maxlength="20">
        </div>
        <div class="field">
          <label for="email">Correo</label>
          <input type="email" id="email" name="email" value="${fn:escapeXml(form.email)}" maxlength="80">
        </div>
      </div>

      <div class="field">
        <label for="address">Dirección</label>
        <input type="text" id="address" name="address" value="${fn:escapeXml(form.address)}" maxlength="120">
      </div>

      <div class="flex-between" style="margin-top:var(--space-5);">
        <span class="text-muted" style="font-size:var(--font-size-xs);">
          Los datos se validan también en el servidor.
        </span>
        <div style="display:flex; gap:var(--space-2);">
          <a href="${pageContext.request.contextPath}/suppliers" class="btn btn-secondary">Cancelar</a>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </div>
    </form>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
