<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Supplier list (prototype P-07). Request attribute from SupplierServlet.doGet: suppliers. --%>
<c:set var="pageTitle" value="Proveedores" />
<c:set var="activeMenu" value="suppliers" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-header">
  <div>
    <h1 class="page-title">Proveedores</h1>
    <p class="page-subtitle">Empresas que abastecen los productos de la ferretería.</p>
  </div>
  <c:url var="newSupplierUrl" value="/suppliers">
    <c:param name="action" value="new" />
  </c:url>
  <a href="${fn:escapeXml(newSupplierUrl)}" class="btn btn-primary btn-sm">+ Agregar proveedor</a>
</div>

<jsp:include page="/WEB-INF/views/layout/messages.jsp" />

<div class="card">
  <c:choose>
    <c:when test="${empty suppliers}">
      <p class="empty-state">No hay proveedores registrados.</p>
    </c:when>
    <c:otherwise>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr><th>ID</th><th>Proveedor</th><th>Correo</th><th>Teléfono</th><th>Dirección</th><th>Acciones</th></tr>
          </thead>
          <tbody>
            <c:forEach var="supplier" items="${suppliers}">
              <tr>
                <td>${supplier.supplierId}</td>
                <td>
                  <div class="provider-cell">
                    <%-- Initials with JSTL functions: first two letters in upper case --%>
                    <span class="provider-avatar" aria-hidden="true">
                      <c:out value="${fn:toUpperCase(fn:substring(supplier.companyName, 0, 2))}" />
                    </span>
                    <div>
                      <c:out value="${supplier.companyName}" />
                      <span class="sku">NIT <c:out value="${supplier.taxId}" /></span>
                    </div>
                  </div>
                </td>
                <td><c:out value="${supplier.email}" /></td>
                <td><c:out value="${supplier.phone}" /></td>
                <td><c:out value="${supplier.address}" /></td>
                <td class="row-actions">
                  <c:url var="editUrl" value="/suppliers">
                    <c:param name="action" value="edit" />
                    <c:param name="id" value="${supplier.supplierId}" />
                  </c:url>
                  <a href="${fn:escapeXml(editUrl)}">&#9998; Editar</a>
                  <form method="post" action="${pageContext.request.contextPath}/suppliers"
                        data-confirm="¿Eliminar el proveedor ${fn:escapeXml(supplier.companyName)}?">
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${supplier.supplierId}">
                    <button type="submit" class="delete">&#128465; Eliminar</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
      <p class="table-footer">${fn:length(suppliers)} proveedor(es).</p>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
