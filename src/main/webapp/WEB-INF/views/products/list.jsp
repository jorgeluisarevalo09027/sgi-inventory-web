<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Product list (prototype P-05). Data comes from ProductServlet.doGet as request attributes:
  products, categories, query, selectedCategoryId, lowStockView.
--%>
<c:set var="pageTitle" value="${lowStockView ? 'Stock bajo' : 'Productos'}" />
<c:set var="activeMenu" value="${lowStockView ? 'low-stock' : 'products'}" />
<fmt:setLocale value="es_CO" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-header">
  <div>
    <h1 class="page-title"><c:out value="${pageTitle}" /></h1>
    <p class="page-subtitle">
      <c:choose>
        <c:when test="${lowStockView}">
          Productos con el stock actual en el mínimo o por debajo, de mayor a menor faltante.
        </c:when>
        <c:otherwise>Gestiona los productos, precios y niveles de stock de la ferretería.</c:otherwise>
      </c:choose>
    </p>
  </div>
  <c:url var="newProductUrl" value="/products">
    <c:param name="action" value="new" />
  </c:url>
  <a href="${fn:escapeXml(newProductUrl)}" class="btn btn-primary btn-sm">+ Agregar producto</a>
</div>

<jsp:include page="/WEB-INF/views/layout/messages.jsp" />

<div class="card">
  <c:if test="${not lowStockView}">
    <%-- Search and filter: GET form, the values travel as URL parameters (q, categoryId) --%>
    <div class="table-toolbar">
      <form method="get" action="${pageContext.request.contextPath}/products" class="filter-form">
        <div class="field">
          <label for="q">Buscar por SKU</label>
          <input type="text" id="q" name="q" value="${fn:escapeXml(query)}" maxlength="20" placeholder="Ej. HM-MAR-001">
        </div>
        <div class="field">
          <label for="category-id">Categoría</label>
          <select id="category-id" name="categoryId">
            <option value="">Todas</option>
            <c:forEach var="category" items="${categories}">
              <option value="${category.categoryId}" ${category.categoryId == selectedCategoryId ? 'selected' : ''}>
                <c:out value="${category.name}" />
              </option>
            </c:forEach>
          </select>
        </div>
        <button type="submit" class="btn btn-secondary btn-sm">Buscar</button>
        <a href="${pageContext.request.contextPath}/products" class="btn btn-secondary btn-sm">Limpiar</a>
      </form>
    </div>
  </c:if>

  <c:choose>
    <c:when test="${empty products}">
      <p class="empty-state">
        <c:choose>
          <c:when test="${lowStockView}">Ningún producto tiene el stock en el mínimo o por debajo.</c:when>
          <c:otherwise>No hay productos para mostrar.</c:otherwise>
        </c:choose>
      </p>
    </c:when>
    <c:otherwise>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Producto</th>
              <th>Categoría</th>
              <th>Proveedor</th>
              <th class="text-right">Precio</th>
              <th>Stock / mínimo</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="product" items="${products}">
              <c:set var="isLowStock" value="${product.currentStock <= product.minimumStock}" />
              <tr>
                <td>${product.productId}</td>
                <td>
                  <c:out value="${product.name}" />
                  <span class="sku">SKU <c:out value="${product.sku}" /></span>
                </td>
                <td><span class="badge badge-info"><c:out value="${product.categoryName}" /></span></td>
                <td><c:out value="${product.supplierName}" /></td>
                <td class="text-right"><fmt:formatNumber value="${product.unitPrice}" type="currency" /></td>
                <td>
                  <span class="stock-dot ${isLowStock ? 'low' : 'ok'}" aria-hidden="true"></span>
                  ${product.currentStock} / ${product.minimumStock}
                  <c:if test="${isLowStock}"><span class="badge badge-warning">Stock bajo</span></c:if>
                </td>
                <td class="row-actions">
                  <c:url var="editUrl" value="/products">
                    <c:param name="action" value="edit" />
                    <c:param name="id" value="${product.productId}" />
                  </c:url>
                  <a href="${fn:escapeXml(editUrl)}">&#9998; Editar</a>
                  <%-- Delete: POST form with the CSRF token; the browser asks for confirmation first --%>
                  <form method="post" action="${pageContext.request.contextPath}/products"
                        data-confirm="¿Eliminar el producto ${fn:escapeXml(product.name)}?">
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${product.productId}">
                    <button type="submit" class="delete">&#128465; Eliminar</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
      <p class="table-footer">${fn:length(products)} producto(s).</p>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
