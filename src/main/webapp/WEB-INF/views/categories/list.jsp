<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Category list. Request attribute from CategoryServlet.doGet: categories. --%>
<c:set var="pageTitle" value="Categorías" />
<c:set var="activeMenu" value="categories" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-header">
  <div>
    <h1 class="page-title">Categorías</h1>
    <p class="page-subtitle">Clasificación de los productos de la ferretería.</p>
  </div>
  <c:url var="newCategoryUrl" value="/categories">
    <c:param name="action" value="new" />
  </c:url>
  <a href="${fn:escapeXml(newCategoryUrl)}" class="btn btn-primary btn-sm">+ Agregar categoría</a>
</div>

<jsp:include page="/WEB-INF/views/layout/messages.jsp" />

<div class="card">
  <c:choose>
    <c:when test="${empty categories}">
      <p class="empty-state">No hay categorías registradas.</p>
    </c:when>
    <c:otherwise>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr><th>ID</th><th>Nombre</th><th>Descripción</th><th>Acciones</th></tr>
          </thead>
          <tbody>
            <c:forEach var="category" items="${categories}">
              <tr>
                <td>${category.categoryId}</td>
                <td><span class="badge badge-info"><c:out value="${category.name}" /></span></td>
                <td><c:out value="${category.description}" /></td>
                <td class="row-actions">
                  <c:url var="editUrl" value="/categories">
                    <c:param name="action" value="edit" />
                    <c:param name="id" value="${category.categoryId}" />
                  </c:url>
                  <a href="${fn:escapeXml(editUrl)}">&#9998; Editar</a>
                  <form method="post" action="${pageContext.request.contextPath}/categories"
                        data-confirm="¿Eliminar la categoría ${fn:escapeXml(category.name)}?">
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${category.categoryId}">
                    <button type="submit" class="delete">&#128465; Eliminar</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
      <p class="table-footer">${fn:length(categories)} categoría(s).</p>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
