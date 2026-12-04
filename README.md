# SGI Inventory Web

Aplicación web en Java con **servlets y JSP** que gestiona los **productos**, las **categorías** y los **proveedores** del Sistema de Gestión de Inventarios (SGI) de una ferretería. Usa **formularios HTML** que envían a servlets por **GET y POST**, vistas **JSP** con JSTL y Expression Language, y **MySQL por medio de JDBC**.

| | |
|---|---|
| Programa | Análisis y Desarrollo de Software (SENA) |
| Evidencia | GA7-220501096-AA2-EV02: Módulos de software codificados y probados |
| Aprendiz | Jorge Luis Arévalo |
| Módulo | Gestión de productos, con categorías y proveedores |
| Proyecto anterior | [sgi-inventory-jdbc](https://github.com/jorgeluisarevalo09027/sgi-inventory-jdbc) (GA7-220501096-AA2-EV01, consola con JDBC) |

## Contenido

1. [Indicadores de la evidencia](#1-indicadores-de-la-evidencia)
2. [Funcionalidades](#2-funcionalidades)
3. [Tecnologías](#3-tecnologías)
4. [Arquitectura MVC](#4-arquitectura-mvc)
5. [Estructura del proyecto](#5-estructura-del-proyecto)
6. [Instalación y ejecución](#6-instalación-y-ejecución)
7. [Formularios, GET y POST](#7-formularios-get-y-post)
8. [Elementos JSP](#8-elementos-jsp)
9. [Ciclo de vida y sesión](#9-ciclo-de-vida-y-sesión)
10. [Seguridad](#10-seguridad)
11. [Historias de usuario y trazabilidad](#11-historias-de-usuario-y-trazabilidad)
12. [Estándar de codificación](#12-estándar-de-codificación)
13. [Versionamiento](#13-versionamiento)
14. [Pruebas](#14-pruebas)
15. [Decisiones técnicas](#15-decisiones-técnicas)

## 1. Indicadores de la evidencia

| Indicador | Dónde se cumple |
|---|---|
| 1. Formularios HTML con servlets | Formularios de `products/form.jsp`, `categories/form.jsp` y `suppliers/form.jsp`, más el buscador y los botones de eliminar, que envían a `ProductServlet`, `CategoryServlet` y `SupplierServlet` ([sección 7](#7-formularios-get-y-post)) |
| 2. Métodos GET y POST con parámetros | `doGet` lee parámetros de la URL (`q`, `categoryId`, `view`, `action`, `id`); `doPost` lee los campos del formulario con `request.getParameter` ([sección 7](#7-formularios-get-y-post)) |
| 3. Elementos de JSP | Directivas, acciones, EL, JSTL, objetos implícitos, declaración y expresiones ([sección 8](#8-elementos-jsp)) |
| 4. Versionamiento | Git y GitHub, ramas por funcionalidad y commits convencionales ([sección 13](#13-versionamiento)) |

## 2. Funcionalidades

| Módulo | Consultar (GET) | Registrar (POST) | Modificar (POST) | Eliminar (POST) |
|---|---|---|---|---|
| Productos | Listar, buscar por SKU, filtrar por categoría, stock bajo | Sí | Sí | Sí, con confirmación |
| Categorías | Listar | Sí | Sí | Sí, con confirmación |
| Proveedores | Listar | Sí | Sí | Sí, con confirmación |

Reglas que aplica el sistema (las mismas de la evidencia anterior):

- SKU, nombre de categoría y NIT únicos.
- Precio y stock no negativos; precio con hasta 2 decimales.
- La categoría y el proveedor de un producto deben existir.
- No se elimina una categoría o un proveedor con productos, ni un producto con movimientos u órdenes de compra.
- Longitudes máximas según la base de datos y formato válido de correo.

Si un dato no es válido, el formulario se vuelve a mostrar **con lo que el usuario escribió** y el motivo del error.

## 3. Tecnologías

| Elemento | Versión |
|---|---|
| Java | 21 |
| Maven | 3.9 o superior (empaquetado `war`) |
| Apache Tomcat | 10.1 (Servlet 6.0, JSP 3.1, EL 5.0) |
| API de servlets | `jakarta.servlet-api` 6.0.0 (la aporta Tomcat) |
| JSTL | API 3.0.0 e implementación de GlassFish 3.0.1 |
| MySQL Connector/J | 9.7.0 |
| MySQL | 8.x |
| Interfaz | CSS de los prototipos del proyecto (GA6-220501096-AA4-EV03) |

## 4. Arquitectura MVC

```
Navegador ──GET/POST──> Servlet (controlador) ──> Service ──> DAO (JDBC) ──> MySQL
    ^                        │ request.setAttribute(...)
    └──────── HTML <── JSP (vista) <── forward
```

| Rol | Paquete o carpeta | Responsabilidad |
|---|---|---|
| Controlador | `web` | Servlets que leen parámetros, llaman al servicio y eligen la vista |
| Datos de formulario | `web.form` | `ProductForm`, `CategoryForm`, `SupplierForm`: guardan lo escrito y lo convierten al modelo |
| Vista | `WEB-INF/views` | JSP con JSTL y EL; sin lógica de negocio |
| Modelo | `service`, `dao`, `dao.jdbc`, `model`, `exception`, `config` | Reglas de negocio y acceso a datos con JDBC, **reutilizados sin cambios** de `sgi-inventory-jdbc` (commit `99e4e1a`) |

## 5. Estructura del proyecto

```
sgi-inventory-web/
├── pom.xml
├── README.md
├── database/
│   ├── sgi_inventarios.sql        esquema de la base de datos
│   ├── sample_data.sql            datos ficticios de ejemplo
│   └── create_user.sql            usuario de la aplicación con permisos mínimos
└── src/main/
    ├── java/com/sgi/inventory/
    │   ├── config/ model/ dao/ dao/jdbc/ service/ exception/     (de sgi-inventory-jdbc)
    │   └── web/
    │       ├── AppContextListener.java   crea los servicios al iniciar; libera el driver al detener
    │       ├── BaseServlet.java          ciclo de vida, CSRF, vistas, redirección, parámetros
    │       ├── ProductServlet.java       /products
    │       ├── CategoryServlet.java      /categories
    │       ├── SupplierServlet.java      /suppliers
    │       ├── FlashMessage.java         mensaje que sobrevive a la redirección
    │       ├── CsrfToken.java            token contra falsificación de peticiones
    │       └── form/                     ProductForm, CategoryForm, SupplierForm
    └── webapp/
        ├── index.jsp                     redirige a /products
        ├── css/                          tokens, components, layout-app (prototipo) y app.css
        ├── js/app.js                     menú lateral y confirmación de borrado
        └── WEB-INF/
            ├── web.xml                   UTF-8, sesión, páginas de error
            └── views/
                ├── layout/               header.jspf, footer.jspf, messages.jsp
                ├── products/             list.jsp, form.jsp
                ├── categories/           list.jsp, form.jsp
                ├── suppliers/            list.jsp, form.jsp
                └── error.jsp
```

## 6. Instalación y ejecución

### 6.1 Base de datos

En MySQL Workbench, con una cuenta administradora, ejecute en este orden los scripts de `database/`:

1. `sgi_inventarios.sql`: crea el esquema `sgi_inventarios`.
2. `create_user.sql`: crea el usuario `sgi_app` con permisos de solo `SELECT`, `INSERT`, `UPDATE` y `DELETE`. Antes de ejecutarlo, reemplace `CHANGE_ME` por una contraseña propia.
3. `sample_data.sql`: carga datos de ejemplo.

Si ya instaló la evidencia anterior (`sgi-inventory-jdbc`), la base y el usuario ya existen.

### 6.2 Variables de entorno

Las credenciales no están en el código. La aplicación las lee de:

| Variable | Obligatoria | Valor por defecto |
|---|---|---|
| `SGI_DB_PASSWORD` | Sí | |
| `SGI_DB_USER` | No | `root` |
| `SGI_DB_URL` | No | `jdbc:mysql://localhost:3306/sgi_inventarios?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |

En PowerShell, para guardarlas en el usuario sin que la contraseña quede visible:

```powershell
[Environment]::SetEnvironmentVariable('SGI_DB_USER', 'sgi_app', 'User')
$secret = Read-Host 'Contraseña de sgi_app' -AsSecureString
[Environment]::SetEnvironmentVariable('SGI_DB_PASSWORD',
    [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)), 'User')
```

Tomcat toma las variables de la terminal desde la que se inicia: **abra una terminal nueva** después de guardarlas. Si falta la contraseña, la aplicación muestra una página que indica la variable que falta.

### 6.3 Tomcat

1. Descargue Apache Tomcat 10.1 (zip para Windows) desde <https://tomcat.apache.org/download-10.cgi> y descomprímalo, por ejemplo en `C:\tools\apache-tomcat-10.1.62`.
2. Si la variable `JAVA_HOME` no está definida, cree `bin\setenv.bat` con la ruta del JDK 21:

   ```bat
   @echo off
   set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.10"
   ```

3. Defina `CATALINA_HOME` con la carpeta de Tomcat. `catalina.bat` deduce esa carpeta a partir de la **carpeta actual** de la terminal, no de su propia ubicación; si se ejecuta desde la carpeta del proyecto sin esta variable, muestra `The CATALINA_HOME environment variable is not defined correctly`.

   Para la terminal actual:

   ```powershell
   $env:CATALINA_HOME = "C:\tools\apache-tomcat-10.1.62"
   ```

   Para guardarla de forma permanente, use `[Environment]::SetEnvironmentVariable('CATALINA_HOME', 'C:\tools\apache-tomcat-10.1.62', 'User')` y abra una terminal nueva.

> **Variables que no se ven en la terminal del IDE.** Un IDE (por ejemplo Kiro o VS Code) hereda las variables de entorno con las que se abrió. Si guardó una variable y la terminal integrada no la muestra (`$env:CATALINA_HOME` aparece vacío), cierre el IDE por completo, incluidos sus procesos en segundo plano, y ábralo de nuevo. Mientras tanto, defina las variables con `$env:NOMBRE = "valor"` en esa terminal, incluidas `SGI_DB_USER` y `SGI_DB_PASSWORD`.

### 6.4 Compilar y desplegar

Desde la carpeta del proyecto, con `CATALINA_HOME` definido:

```powershell
mvn clean package
Copy-Item target\sgi-inventory-web.war "$env:CATALINA_HOME\webapps\"
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

Abra <http://localhost:8080/sgi-inventory-web/>. Tomcat se detiene con **Ctrl+C** en su ventana. Para actualizar la aplicación con Tomcat en marcha, basta con ejecutar en otra terminal `mvn clean package` y volver a copiar el `war`: Tomcat la redespliega solo. No ejecute `catalina.bat run` por segunda vez, porque el puerto 8080 ya está ocupado.

## 7. Formularios, GET y POST

Cada recurso tiene un servlet. **GET** consulta o abre formularios y nunca modifica datos. **POST** registra, modifica o elimina, siempre desde un formulario HTML con el token CSRF. Después de un POST correcto, el servlet **redirige** a la lista (patrón Post/Redirect/Get), para que recargar la página no repita la operación.

### 7.1 Productos (`/products`)

| Método | Parámetros | Qué hace | Vista |
|---|---|---|---|
| GET | | Lista todos los productos | `products/list.jsp` |
| GET | `q` | Busca por SKU | `products/list.jsp` |
| GET | `categoryId` | Filtra por categoría | `products/list.jsp` |
| GET | `view=low-stock` | Productos con stock en el mínimo o por debajo | `products/list.jsp` |
| GET | `action=new` | Formulario vacío | `products/form.jsp` |
| GET | `action=edit`, `id` | Formulario con los datos actuales | `products/form.jsp` |
| POST | `action=create` + `sku`, `name`, `description`, `categoryId`, `supplierId`, `unitPrice`, `currentStock`, `minimumStock` | Registra | Redirección a la lista |
| POST | `action=update`, `id` + los mismos campos | Modifica | Redirección a la lista |
| POST | `action=delete`, `id` | Elimina | Redirección a la lista |

### 7.2 Categorías (`/categories`) y proveedores (`/suppliers`)

Mismo patrón: GET lista, `action=new` y `action=edit&id=`; POST `create`, `update` y `delete`. Campos de categoría: `name`, `description`. Campos de proveedor: `companyName`, `taxId`, `phone`, `email`, `address`.

### 7.3 Ejemplo: formulario y servlet

El formulario envía por POST al servlet:

```jsp
<form method="post" action="${pageContext.request.contextPath}/products">
  <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">
  <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
  <input type="text" id="sku" name="sku" value="${fn:escapeXml(form.sku)}" maxlength="20" required>
  ...
  <button type="submit" class="btn btn-primary">Guardar</button>
</form>
```

El servlet lee los parámetros y decide la respuesta:

```java
@WebServlet(name = "ProductServlet", urlPatterns = "/products")
public class ProductServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (readText(request, PARAM_ACTION)) {
            case ACTION_NEW -> showForm(request, response, new ProductForm());
            case ACTION_EDIT -> showEditForm(request, response);
            default -> showList(request, response);
        }
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductForm form = ProductForm.fromRequest(request);   // request.getParameter(...)
        try {
            int productId = productService.create(form.toProduct());
            redirect(request, response, PATH, FlashMessage.success("Producto registrado con ID " + productId + "."));
        } catch (ValidationException | DataAccessException e) {
            showFormWithError(request, response, form, e);      // forward con lo escrito y el error
        }
    }
}
```

El buscador de productos es un formulario **GET**: sus campos viajan en la URL (`/products?q=HM-MAR-001&categoryId=4`).

## 8. Elementos JSP

| Elemento | Ejemplo | Archivo |
|---|---|---|
| Directiva `page` | `<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>` | Todas las vistas |
| Directiva `taglib` | `<%@ taglib prefix="c" uri="jakarta.tags.core" %>`, `fmt`, `fn` | Todas las vistas |
| Directiva `include` | `<%@ include file="/WEB-INF/views/layout/header.jspf" %>` | Todas las vistas |
| Acción `<jsp:include>` | `<jsp:include page="/WEB-INF/views/layout/messages.jsp" />` | Listas y formularios |
| Expression Language | `${product.name}`, `${param.q}`, `${form.sku}` | Todas las vistas |
| JSTL core | `<c:forEach>`, `<c:if>`, `<c:choose>`, `<c:out>`, `<c:url>`, `<c:set>`, `<c:remove>`, `<c:redirect>` | Listas, formularios, `messages.jsp`, `index.jsp` |
| JSTL fmt | `<fmt:setLocale value="es_CO" />`, `<fmt:formatNumber type="currency">` | `products/list.jsp` |
| JSTL functions | `fn:escapeXml`, `fn:length`, `fn:toUpperCase`, `fn:substring` | Listas y formularios |
| Objetos implícitos | `pageContext`, `param`, `sessionScope`, `requestScope` | Layout, formularios, mensajes |
| Declaración `<%! %>` | `<%! private static final String APPLICATION_NAME = "SGI Inventory Web"; %>` | `layout/footer.jspf` |
| Expresión `<%= %>` | `<%= APPLICATION_NAME %>`, `<%= java.time.Year.now() %>` | `layout/footer.jspf` |
| Comentario JSP | `<%-- ... --%>` | Todas las vistas |

La declaración y las expresiones se usan solo en el pie de página, para mostrarlas sin poner lógica en las vistas. Todo lo demás se resuelve con EL y JSTL, que es la práctica recomendada. Las vistas están dentro de `WEB-INF`, así que solo se llega a ellas a través de los servlets.

## 9. Ciclo de vida y sesión

- **`AppContextListener`** (`@WebListener`): al iniciar la aplicación crea la conexión, los DAO y los servicios **una sola vez** y los guarda en el `ServletContext`. Al detenerla, libera el driver de MySQL.
- **Servlets**: `init()` toma los servicios compartidos y registra el evento en el log; `destroy()` también se registra. En el log de Tomcat se ve, por ejemplo, `ProductServlet: init`.
- **`HttpSession`**:
  - `FlashMessage`: el mensaje de confirmación ("Producto registrado…") se guarda en la sesión antes de redirigir y la vista lo elimina con `<c:remove>` después de mostrarlo una vez.
  - `CsrfToken`: un token aleatorio por sesión que todos los formularios POST deben devolver.

## 10. Seguridad

| Riesgo | Medida |
|---|---|
| Inyección SQL | `PreparedStatement` en todas las consultas (capa de datos de la evidencia anterior) |
| XSS (código en datos del usuario) | Texto con `<c:out>` y valores de atributos con `fn:escapeXml` |
| CSRF (peticiones falsificadas) | Token por sesión en un campo oculto `_csrf`, comparado en tiempo constante; si falta o no coincide, 403 |
| Reenvío al recargar | Post/Redirect/Get |
| Acceso directo a las vistas | JSP dentro de `WEB-INF` |
| Cookie de sesión | `HttpOnly` y `SameSite=Lax`, sesión de 30 minutos |
| Detalles técnicos en pantalla | `error.jsp` genérica para 400, 403, 404, 405, 500 y excepciones; el detalle va al log |
| Credenciales | Variables de entorno; usuario de base de datos con permisos mínimos |

## 11. Historias de usuario y trazabilidad

El módulo sigue los artefactos del proyecto: requisitos y casos de uso (GA4-220501095-AA2-EV02), diagrama de clases (GA4-220501095-AA2-EV04), prototipos (GA5-220501095-AA1-EV03 y GA6-220501096-AA4-EV03) y base de datos (GA6-220501096-AA2-EV03).

| Historia | Pantalla | Método | Requisito | Caso de uso | Prototipo |
|---|---|---|---|---|---|
| HU-01 Registrar producto | Formulario de producto | GET para abrir, POST para guardar | RF-03 | UC-04 | P-06 |
| HU-02 Consultar productos | Lista con buscador y filtro | GET con `q` y `categoryId` | RF-05 | UC-06 | P-05 |
| HU-03 Modificar producto | Formulario con datos actuales | GET `action=edit`, POST `action=update` | RF-04 | UC-05 | P-06 |
| HU-04 Eliminar producto | Botón en la tabla, con confirmación | POST `action=delete` | RF-01 | UC-05 | P-05 |
| HU-05 Stock bajo | Lista filtrada con insignia | GET `view=low-stock` | RF-10 | UC-11 | P-04 / P-05 |
| HU-06 Gestionar categorías | Lista y formulario | GET y POST | RF-07 | UC-08 | |
| HU-07 Gestionar proveedores | Lista y formulario | GET y POST | RF-06 | UC-07 | P-07 |

## 12. Estándar de codificación

Se mantiene el estándar de la evidencia anterior ([README de sgi-inventory-jdbc, sección 9](https://github.com/jorgeluisarevalo09027/sgi-inventory-jdbc#9-estándar-de-codificación)): paquetes en minúscula bajo `com.sgi.inventory`, clases en PascalCase, métodos y variables en camelCase, constantes en `UPPER_SNAKE_CASE`, identificadores en inglés y mensajes en español, Javadoc en lo público, líneas de máximo 120 caracteres y sin números mágicos.

Reglas adicionales para la capa web:

| Elemento | Regla | Ejemplo |
|---|---|---|
| Servlets | Sufijo `Servlet`, uno por recurso | `ProductServlet` |
| Rutas | Minúscula, plural en inglés | `/products`, `/categories` |
| Parámetros de petición | camelCase en inglés | `categoryId`, `unitPrice` |
| Formularios de la capa web | Sufijo `Form` | `ProductForm` |
| Vistas | Carpeta por recurso con `list.jsp` y `form.jsp` | `products/form.jsp` |
| Fragmentos incluidos | Extensión `.jspf` | `header.jspf` |
| Atributos de petición | camelCase | `products`, `errorMessage` |
| `id` HTML y clases CSS | Minúscula con guiones (convención del prototipo) | `unit-price`, `data-table` |
| Acciones de formularios | Valor en minúscula del parámetro `action` | `create`, `update`, `delete` |

## 13. Versionamiento

- **Git** local y **GitHub** remoto.
- **Ramas** por funcionalidad, fusionadas a `main` con `--no-ff` para que queden visibles en el historial: `feature/web-foundation`, `feature/product-web`, `feature/category-web`, `feature/supplier-web`, `feature/coding-standard` y `docs/readme`.
- **Mensajes de commit** con *Conventional Commits*, citando la historia o la tarea: `feat(product): add product form with post create and update (HU-01, HU-03, T-08)`.
- El commit `chore: import business and data layers from sgi-inventory-jdbc 99e4e1a (T-02)` deja constancia del código reutilizado de la evidencia anterior.

## 14. Pruebas

Se probaron con peticiones HTTP reales contra Tomcat y MySQL (sesión, token CSRF y formularios). Cada caso corresponde a un criterio de aceptación de las historias de usuario. Todos pasan.

| Área | Casos | Ejemplos |
|---|---|---|
| Base de la aplicación | 7 | Redirección inicial, página de error, vistas protegidas, UTF-8, cookie segura |
| Productos | 30 | Búsqueda y filtros por GET, validaciones al registrar y modificar, SKU duplicado, eliminación con movimientos asociados, XSS, CSRF |
| Categorías | 8 | Nombre duplicado o demasiado largo, eliminación con productos |
| Proveedores | 8 | Correo inválido, NIT duplicado, eliminación con productos |
| Calidad | 5 | Javadoc sin avisos, líneas de 120 caracteres o menos, salidas escapadas |

## 15. Decisiones técnicas

- **Jakarta (`jakarta.servlet`) en lugar de `javax.servlet`.** Tomcat 10.1 implementa Jakarta EE 10. Muchos ejemplos del material de estudio usan `javax.servlet` (Tomcat 9 o anterior); las clases y los conceptos son los mismos y solo cambia el nombre del paquete.
- **Reutilización de la evidencia anterior.** Las capas de negocio y datos se copiaron sin cambios de `sgi-inventory-jdbc` (commit `99e4e1a`), así cada evidencia conserva su propio repositorio y el estado entregado de la anterior no cambia.
- **Registro explícito del driver.** Tomcat inicializa `DriverManager` antes de cargar la aplicación, así que el driver de MySQL que va dentro del `war` se registra con `Class.forName` en `AppContextListener`.
- **UTF-8 en los fragmentos JSP.** `web.xml` declara `page-encoding` UTF-8 para `*.jsp` y `*.jspf`, porque los fragmentos incluidos sin esa declaración se leen como ISO-8859-1.
- **Eliminar por POST.** Los formularios HTML solo admiten GET y POST; PUT y DELETE se dejarán para una API REST en una fase posterior.
- **Sin inicio de sesión.** No lo pide la evidencia; `HttpSession` se usa para los mensajes y el token CSRF.
