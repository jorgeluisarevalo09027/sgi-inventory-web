<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Product form (prototype P-06). Opened by GET (action=new or action=edit) and sent by POST
  to ProductServlet (action=create or action=update). Request attributes: form, categories, suppliers.
--%>
<c:set var="isEdit" value="${not empty form.productId}" />
<c:set var="pageTitle" value="${isEdit ? 'Modificar producto' : 'Registrar producto'}" />
<c:set var="activeMenu" value="products" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<nav class="breadcrumb" aria-label="Ruta de navegación">
  <a href="${pageContext.request.contextPath}/products">Productos</a>
  <span aria-hidden="true">&#8250;</span>
  <span class="current">${isEdit ? 'Modificar' : 'Nuevo'}</span>
</nav>

<div class="card" style="max-width:720px;">
  <div class="card-header">
    <h2><c:out value="${pageTitle}" /></h2>
    <p>Ingrese los datos del producto. Los campos marcados con * son obligatorios.</p>
  </div>
  <div class="card-body">
    <jsp:include page="/WEB-INF/views/layout/messages.jsp" />

    <form method="post" action="${pageContext.request.contextPath}/products">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
      <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
      <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${fn:escapeXml(form.productId)}">
      </c:if>

      <div class="form-row">
        <div class="field">
          <label for="sku">SKU *</label>
          <input type="text" id="sku" name="sku" value="${fn:escapeXml(form.sku)}" maxlength="20" required>
          <span class="hint">Código único del producto, por ejemplo HM-MAR-001.</span>
        </div>
        <div class="field">
          <label for="name">Nombre del producto *</label>
          <input type="text" id="name" name="name" value="${fn:escapeXml(form.name)}" maxlength="80" required>
        </div>
      </div>

      <div class="field">
        <label for="description">Descripción</label>
        <input type="text" id="description" name="description"
               value="${fn:escapeXml(form.description)}" maxlength="200">
      </div>

      <div class="form-row">
        <div class="field">
          <label for="category-id">Categoría *</label>
          <select id="category-id" name="categoryId" required>
            <option value="">Seleccionar categoría</option>
            <c:forEach var="category" items="${categories}">
              <option value="${category.categoryId}"
                      ${form.categoryId eq category.categoryId.toString() ? 'selected' : ''}>
                <c:out value="${category.name}" />
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="supplier-id">Proveedor *</label>
          <select id="supplier-id" name="supplierId" required>
            <option value="">Seleccionar proveedor</option>
            <c:forEach var="supplier" items="${suppliers}">
              <option value="${supplier.supplierId}"
                      ${form.supplierId eq supplier.supplierId.toString() ? 'selected' : ''}>
                <c:out value="${supplier.companyName}" />
              </option>
            </c:forEach>
          </select>
        </div>
      </div>

      <div class="form-row">
        <div class="field">
          <label for="unit-price">Precio unitario *</label>
          <div class="input-group">
            <span class="icon" aria-hidden="true">$</span>
            <input type="number" id="unit-price" name="unitPrice" class="input-with-icon"
                   value="${fn:escapeXml(form.unitPrice)}" min="0" step="0.01" required>
          </div>
        </div>
        <div class="field">
          <label for="current-stock">Stock actual *</label>
          <input type="number" id="current-stock" name="currentStock"
                 value="${fn:escapeXml(form.currentStock)}" min="0" step="1" required>
        </div>
        <div class="field">
          <label for="minimum-stock">Stock mínimo *</label>
          <input type="number" id="minimum-stock" name="minimumStock"
                 value="${fn:escapeXml(form.minimumStock)}" min="0" step="1" required>
        </div>
      </div>

      <div class="flex-between" style="margin-top:var(--space-5);">
        <span class="text-muted" style="font-size:var(--font-size-xs);">
          Los datos se validan también en el servidor.
        </span>
        <div style="display:flex; gap:var(--space-2);">
          <a href="${pageContext.request.contextPath}/products" class="btn btn-secondary">Cancelar</a>
          <button type="submit" class="btn btn-primary">Guardar</button>
        </div>
      </div>
    </form>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
