# -*- coding: utf-8 -*-
"""Genera EF_GRUPO_03.pdf: HTML -> Microsoft Edge (PDF) -> numeración con PyMuPDF."""
import json
import shutil
import subprocess
import tempfile
from pathlib import Path

import pymupdf

ROOT = Path(__file__).resolve().parent.parent
HERE = ROOT / "informe"
SHOTS = ROOT / "evidencias"
OUT = ROOT / "output" / "pdf" / "EF_GRUPO_03.pdf"
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

flow = json.loads((SHOTS / "resultado-flujo-navegador.json").read_text(encoding="utf-8"))
api = (SHOTS / "resultado-api.txt").read_text(encoding="utf-8-sig")
checks_ok = sum(c["ok"] for c in flow["checks"])
api_lines = [l for l in api.splitlines() if l.startswith(("OK ", "FAIL "))]
api_ok = sum(l.startswith("OK ") for l in api_lines)

figure_no = 0


def fig(name, caption, css=""):
    global figure_no
    figure_no += 1
    path = SHOTS / f"{name}.png"
    if not path.exists():
        path = SHOTS / f"{name}.jpg"
    assert path.exists(), path
    return (f'<figure class="{css}"><div class="frame"><img src="{path.as_uri()}"></div>'
            f"<figcaption>Figura {figure_no}. {caption}</figcaption></figure>")


def table(head, rows):
    h = "".join(f"<th>{c}</th>" for c in head)
    b = "".join("<tr>" + "".join(f"<td>{c}</td>" for c in r) + "</tr>" for r in rows)
    return f"<table><thead><tr>{h}</tr></thead><tbody>{b}</tbody></table>"


def console(name):
    text = (SHOTS / name).read_text(encoding="utf-8-sig").strip()
    return "<pre>" + text.replace("&", "&amp;").replace("<", "&lt;") + "</pre>"


def box(x, title, sub, y=30, w=150):
    return (f'<rect x="{x}" y="{y}" width="{w}" height="74" rx="8" fill="#eef4f8" stroke="#2f66c8"/>'
            f'<text x="{x + w / 2}" y="{y + 32}" text-anchor="middle" font-weight="bold" font-size="13">{title}</text>'
            f'<text x="{x + w / 2}" y="{y + 52}" text-anchor="middle" font-size="10.5">{sub}</text>')


def arrow(x1, x2, label):
    return (f'<line x1="{x1}" y1="67" x2="{x2}" y2="67" stroke="#12304a" stroke-width="1.5" marker-end="url(#a)" marker-start="url(#a)"/>'
            f'<text x="{(x1 + x2) / 2}" y="22" text-anchor="middle" font-size="10">{label}</text>')


diagram = ('<svg viewBox="0 0 680 220" width="100%" font-family="Arial">'
           '<defs><marker id="a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">'
           '<path d="M0 0L10 5L0 10z" fill="#12304a"/></marker></defs>'
           + box(5, "Navegador", "Angular 21 · :4200") + arrow(158, 262, "HTTP/JSON + JWT")
           + box(265, "API REST", "Spring Boot 4.1.1 · :8080") + arrow(418, 522, "JPA / JDBC")
           + box(525, "MySQL 8.0", "gestion_mantenimiento")
           + '<rect x="90" y="140" width="500" height="62" rx="8" fill="#fff" stroke="#12304a" stroke-dasharray="4 3"/>'
           '<text x="340" y="163" text-anchor="middle" font-size="11.5" font-weight="bold">Capas del backend</text>'
           '<text x="340" y="186" text-anchor="middle" font-size="11">Security (filtro JWT) → Controller → Service → Repository → Model / DTO</text>'
           '<line x1="340" y1="106" x2="340" y2="138" stroke="#12304a" stroke-dasharray="4 3"/></svg>')

body = []
add = body.append

add("""<section class="cover">
<div class="mark">M</div>
<p class="kicker">INFORME FINAL · PROYECTO INTEGRADOR</p>
<h1 class="title">MaintenPro</h1>
<p class="subtitle">Sistema de Gestión de Mantenimiento</p>
<table class="data">
<tr><th>Curso</th><td>Soluciones Web y Aplicaciones Distribuidas</td></tr>
<tr><th>Grupo</th><td>03</td></tr>
<tr><th>Integrante</th><td>Adrian Caleb Chunga Mateo</td></tr>
<tr><th>Docente</th><td>Jhon Paul Anampa Garcia</td></tr>
<tr><th>Periodo académico</th><td>2026-2</td></tr>
</table></section>""")

add("""<h2>1. Introducción</h2>
<h3>1.1 Descripción del proyecto</h3>
<p>MaintenPro es una aplicación web para organizar el mantenimiento de equipos. Permite registrar cada intervención con el equipo, el tipo de mantenimiento (preventivo, correctivo o predictivo), la descripción del trabajo, la fecha, el responsable y el estado (pendiente, en proceso o completado). Fue desarrollada como proyecto integrador del curso Soluciones Web y Aplicaciones Distribuidas.</p>
<h3>1.2 Solución implementada</h3>
<p>La solución separa la interfaz y la lógica del servidor. El cliente, construido con Angular, consume una API REST desarrollada con Spring Boot, que persiste la información en MySQL. El acceso se protege mediante autenticación con JSON Web Token (JWT) y contraseñas cifradas con BCrypt. El usuario autenticado dispone de un panel principal y un módulo de mantenimientos con registro, consulta paginada, edición y eliminación. La API se documenta con Swagger/OpenAPI.</p>
<p>La versión descrita en este informe se verificó en un entorno local. En Internet solo se publicó el frontend; el resto quedó preparado (sección 8).</p>

<h2>2. Situación problemática</h2>
<h3>2.1 Problema identificado</h3>
<p>Cuando el control de los mantenimientos se lleva en anotaciones, hojas de cálculo separadas o comunicaciones informales, la información de los equipos queda dispersa. No existe un único lugar para saber qué trabajo se programó, quién es responsable y en qué estado se encuentra. Este escenario es el planteamiento académico que motiva el proyecto; no corresponde a una medición realizada en una organización específica.</p>
<h3>2.2 Consecuencias</h3>
<ul><li>Dificultad para dar seguimiento a las actividades pendientes y en proceso.</li>
<li>Riesgo de registros duplicados, incompletos o inconsistentes.</li>
<li>Demoras para consultar el historial de intervenciones.</li>
<li>Responsabilidades poco claras sobre cada tarea.</li>
<li>Acceso sin control a la información cuando los archivos se comparten libremente.</li></ul>
<h3>2.3 Necesidad de solución</h3>
<p>Se requiere un sistema que centralice los registros, valide los datos al ingresarlos, restrinja el acceso a usuarios autenticados y permita consultar y actualizar la información desde un navegador.</p>

<h2>3. Justificación</h2>
<h3>3.1 Justificación tecnológica</h3>
<p>Spring Boot facilita la construcción de servicios REST con una arquitectura por capas, validación declarativa, persistencia con Spring Data JPA y control de acceso con Spring Security. Angular permite crear una interfaz de una sola página con rutas protegidas e interceptores. MySQL aporta persistencia relacional con restricciones de integridad. La comunicación mediante HTTP y JSON desacopla ambas aplicaciones, de modo que pueden desplegarse y evolucionar por separado.</p>
<h3>3.2 Beneficios de centralizar la gestión de mantenimiento</h3>
<ul><li>Una sola fuente de información para equipos, responsables, fechas y estados.</li>
<li>Datos más consistentes gracias a las validaciones en cliente y servidor.</li>
<li>Consulta ordenada y paginada de los registros.</li>
<li>Acceso restringido a usuarios autenticados.</li>
<li>Base para incorporar en el futuro reportes, alertas o historiales por equipo.</li></ul>

<h2>4. Relación con el ODS 9</h2>
<p>El Objetivo de Desarrollo Sostenible 9 busca construir infraestructuras resilientes, promover la industrialización inclusiva y sostenible y fomentar la innovación (Naciones Unidas, s. f.-a). MaintenPro es un proyecto académico de alcance acotado que se relaciona con este objetivo de la siguiente manera:</p>
<ul><li><strong>Innovación:</strong> aplica tecnologías web actuales a una actividad operativa que suele gestionarse manualmente.</li>
<li><strong>Modernización de procesos:</strong> sustituye anotaciones dispersas por un registro digital con estados y responsables.</li>
<li><strong>Infraestructura tecnológica:</strong> propone una arquitectura cliente-servidor reutilizable y desplegable en servicios en la nube.</li>
<li><strong>Beneficios potenciales:</strong> un mejor seguimiento del mantenimiento puede contribuir a prolongar la vida útil de los equipos y a reducir interrupciones. Estos efectos no se han medido en este proyecto.</li></ul>
""")

add("<h2>5. Arquitectura final</h2><h3>5.1 Arquitectura cliente-servidor</h3>"
    "<p>El navegador ejecuta la aplicación Angular. Cada petición protegida incluye el token en la cabecera <code>Authorization</code>. "
    "Spring Security valida el token antes de que la solicitud llegue al controlador; el servicio aplica la lógica y el repositorio accede a MySQL.</p>"
    "<h3>5.2 Diagrama de arquitectura</h3>" + diagram +
    "<h3>5.3 Tecnologías utilizadas</h3>" + table(["Capa", "Tecnología y versión"], [
        ["Lenguaje del servidor", "Java 25"],
        ["Backend", "Spring Boot 4.1.1, Maven, Spring Data JPA, Spring Security"],
        ["Autenticación", "JWT (JJWT 0.12.6), BCrypt"],
        ["Documentación", "Springdoc OpenAPI 3.2.0 (Swagger UI)"],
        ["Frontend", "Angular 21, TypeScript 5.9, HTML, CSS"],
        ["Base de datos", "MySQL 8.0"],
        ["Pruebas", "JUnit, Spring Test, Mockito, H2 en memoria, Vitest"]]))

add("""<h2>6. Desarrollo realizado</h2>
<h3>6.1 Backend</h3>
<p>El código se organiza en los paquetes <code>config</code>, <code>controller</code>, <code>service</code>, <code>repository</code>, <code>model</code>, <code>dto</code> y <code>security</code>. Los controladores solo traducen HTTP; la lógica de mantenimientos reside en <code>MantenimientoService</code> y la de usuarios en <code>AuthService</code>. Existen dos entidades, <code>Usuario</code> y <code>Mantenimiento</code>, sin relación entre sí en el modelo actual.</p>
<h3>6.2 Frontend</h3>
<p>Aplicación Angular con componentes independientes (<em>standalone</em>): inicio de sesión, panel principal y módulo de mantenimientos. Incluye un servicio de autenticación, un guard de rutas y un interceptor HTTP. La interfaz se adapta a pantallas pequeñas.</p>
<h3>6.3 Integración Angular y Spring Boot</h3>
<p>Angular consume la API con <code>HttpClient</code>. La dirección del backend se define en <code>public/config.js</code>, lo que permite cambiarla al desplegar sin modificar el código. El backend autoriza por CORS únicamente los orígenes configurados en <code>CORS_ALLOWED_ORIGINS</code>.</p>
<h3>6.4 Seguridad JWT</h3>""" + table(["Aspecto", "Implementación"], [
    ["Contraseñas", "Hash BCrypt; nunca se devuelven en las respuestas"],
    ["Token", "JWT firmado, expiración configurable (24 horas por defecto)"],
    ["Sesión", "Sin estado en el servidor; token en sessionStorage en el cliente"],
    ["Roles", "USER y ADMIN; /api/admin/** exige ADMIN"],
    ["Errores", "401 sin identidad válida; 403 sin permiso"],
    ["Secretos", "Credenciales y clave JWT mediante variables de entorno"],
    ["Cliente", "El guard comprueba formato y expiración; ante un 401 se cierra la sesión"]]) +
    """<h3>6.5 CRUD</h3>""" + table(["Operación", "Método y ruta", "Éxito"], [
    ["Crear", "POST /api/mantenimientos", "201"], ["Listar", "GET /api/mantenimientos", "200"],
    ["Consultar por ID", "GET /api/mantenimientos/{id}", "200"],
    ["Actualizar", "PUT /api/mantenimientos/{id}", "200"],
    ["Eliminar", "DELETE /api/mantenimientos/{id}", "204"]]) +
    """<h3>6.6 Validaciones</h3>
<p>Jakarta Validation exige los campos obligatorios; limita el equipo a 2–100 caracteres, la descripción a 5–1000 y el responsable a 3–100; y restringe el tipo y el estado a los valores permitidos. La fecha usa el formato ISO (AAAA-MM-DD). El formulario Angular replica estas reglas y el script SQL añade restricciones <code>CHECK</code> para tipo, estado y rol.</p>
<h3>6.7 Paginación</h3>
<p>El listado recibe <code>page</code>, <code>size</code> (1 a 100), <code>sortBy</code> (id, equipo o fecha) y <code>direction</code>. Devuelve contenido, número y tamaño de página, total de elementos y total de páginas. La interfaz ofrece 5, 10, 20 o 50 registros, botones Anterior y Siguiente y el rango mostrado.</p>
<h3>6.8 Manejo de errores</h3>""" + table(["Código", "Situación"], [
    ["400", "Datos, formato o parámetros inválidos"], ["401", "Falta de autenticación o credenciales incorrectas"],
    ["403", "Rol sin permiso"], ["404", "Mantenimiento o ruta inexistente"],
    ["405 / 415", "Método o tipo de contenido no admitido"], ["409", "Correo ya registrado o conflicto de datos"],
    ["500", "Error interno, con mensaje genérico y sin trazas"]]) +
    """<h3>6.9 Swagger/OpenAPI</h3>
<p>Swagger UI se publica en <code>/swagger-ui/index.html</code>. Documenta registro, inicio de sesión, CRUD, consulta por ID, paginación, endpoint administrativo, códigos de respuesta y el esquema Bearer JWT accesible con el botón <em>Authorize</em>.</p>
<h3>6.10 Correcciones de la revisión final</h3>""" + table(["Problema comprobado", "Corrección"], [
    ["Con una contraseña errónea el botón quedaba en «Ingresando...» sin mensaje", "Notificación de cambios a Angular (aplicación sin Zone.js) y prueba de regresión"],
    ["Ruta inexistente, método no permitido y contenido no soportado respondían 500", "El manejador global conserva 404, 405 y 415"],
    ["La fecha por defecto se calculaba en UTC", "Uso de la fecha local y pruebas de regresión"],
    ["Un token expirado permitía abrir vistas protegidas", "El guard valida formato y expiración"],
    ["Posible doble envío del formulario", "Estado «Guardando...» y botón deshabilitado"],
    ["La cabecera mostraba siempre «Administrador»", "Muestra el correo de la sesión"],
    ["Swagger sin códigos de respuesta", "Anotaciones de respuesta por operación"],
    ["El acceso parecía trabado mientras el servidor gratuito arrancaba", "Aviso en pantalla cuando la respuesta tarda más de 5 segundos"],
    ["Editar obligaba a desplazarse hasta el formulario", "Ventanas flotantes para editar y confirmar la eliminación, y aviso emergente"]]))

add("""<h2>7. Despliegue</h2>
<h3>7.1 Estado real del despliegue</h3>
<p><strong>Sistema desplegado.</strong> Frontend: https://mainten-pro.vercel.app (Vercel, plan Hobby). Backend: https://maintenpro-backend.onrender.com (Render con Docker, plan gratuito, se suspende por inactividad). Base de datos: MySQL administrado en Aiven (periodo de prueba de la plataforma). Código fuente: https://github.com/sistemas-sft/MaintenPro</p>
<h3>7.2 Entorno utilizado</h3>
<p>Windows 11, JDK 25 (Temurin), Node.js 24 y MySQL 8.0.46. Para las pruebas de extremo a extremo se inició una instancia MySQL temporal y aislada, cargada con el script de instalación; la base de datos habitual del equipo no se modificó.</p>
<h3>7.3 Configuración utilizada</h3>""" + table(["Componente", "Servicio", "Archivo utilizado"], [
    ["Frontend", "Vercel", "vercel.json"],
    ["Backend", "Render con Docker", "Dockerfile, render.yaml"],
    ["Base de datos", "MySQL en Aiven con TLS", "T3_BD_GRUPO_03.sql"]]) +
    "<p>La imagen Docker del backend se construyó y ejecutó en local contra una base MySQL temporal (28 de 28 comprobaciones HTTP). En la nube se comprobaron la documentación OpenAPI, el rechazo sin token (401), CORS, el inicio de sesión, el listado, el registro, la edición y la paginación.</p>"
    "<h3>7.4 Variables de entorno</h3>" + table(["Variable", "Propósito"], [
        ["DB_URL, DB_USERNAME, DB_PASSWORD", "Conexión a MySQL"], ["APP_JWT_SECRET", "Clave de firma del token"],
        ["APP_JWT_EXPIRATION", "Vigencia del token en milisegundos"], ["CORS_ALLOWED_ORIGINS", "Orígenes autorizados"],
        ["JPA_DDL_AUTO", "Gestión del esquema (validate en producción)"], ["SWAGGER_ENABLED", "Publicación de Swagger"],
        ["PORT", "Puerto del servidor"], ["API_URL", "URL de la API al compilar el frontend"]]) +
    "<h3>7.5 Acceso al sistema</h3><p>Acceso local: <code>http://localhost:4200</code> (interfaz) y <code>http://localhost:8080/swagger-ui/index.html</code> (API). "
    "Cuenta de demostración: <code>prueba4@maintenpro.com</code>; la contraseña se entrega por un canal privado.</p>")

add('<h2 class="break">8. Evidencias de desarrollo</h2>'
    "<p>Las capturas provienen de la ejecución real de la aplicación el 3 de diciembre de 2026, obtenidas con Microsoft Edge en modo automatizado, "
    "sobre una base MySQL temporal con datos ficticios.</p><h3>8.1 Inicio de sesión</h3>"
    + fig("01-inicio-de-sesion", "Pantalla de inicio de sesión.", "mid")
    + fig("02-error-de-credenciales", "Respuesta ante credenciales incorrectas.", "mid")
    + "<h3>8.2 Panel principal</h3>" + fig("03-panel-principal", "Panel principal tras autenticarse.")
    + "<h3>8.3 CRUD: registro y consulta</h3>" + fig("04-modulo-mantenimientos", "Módulo de mantenimientos.")
    + fig("08-validaciones-formulario", "Validaciones del formulario.")
    + fig("09-registro-formulario", "Formulario completado para un nuevo registro.")
    + fig("10-registro-confirmado", "Confirmación del registro; el total pasa a 13.")
    + "<h3>8.4 Edición</h3>" + fig("11-edicion-ventana", "Edición en una ventana flotante.")
    + fig("12-edicion-confirmada", "Actualización confirmada y visible en el listado.")
    + "<h3>8.5 Eliminación</h3><p>Antes de eliminar se abre una ventana de confirmación. El texto mostrado durante la ejecución fue: <em>«"
    + flow["dialogs"][0] + "»</em>.</p>" + fig("13-ventana-eliminacion", "Ventana de confirmación.")
    + fig("13-eliminacion-confirmada", "Mensaje posterior a la eliminación.")
    + "<h3>8.6 Paginación</h3>" + fig("05-paginacion-pagina-1", "Página 1 de 3, cinco registros.")
    + fig("06-paginacion-pagina-2", "Página 2 de 3.") + fig("07-paginacion-10-por-pagina", "Diez registros por página.", "mid")
    + "<h3>8.7 Consumo de servicios</h3><p>Peticiones a la API registradas por el navegador durante el flujo (muestra de la ejecución real):</p>"
    + table(["Método", "Ruta", "Token enviado", "Estado"],
            [[r["method"], r["url"].replace("http://localhost:8080", ""), "Sí" if r["auth"] else "No", r["status"]] for r in flow["traffic"]])
    + f"<p>Comprobaciones HTTP directas contra la API con MySQL: {api_ok} de {len(api_lines)} satisfactorias.</p>" + console("resultado-api.txt")
    + fig("14-error-de-conexion", "Mensaje ante la pérdida de conexión (peticiones bloqueadas en el navegador).")
    + fig("15-vista-movil", "Vista en una pantalla de 390 píxeles de ancho.", "phone")
    + fig("15b-movil-edicion", "Ventana de edición en pantalla móvil.", "phone")
    + "<h3>8.8 Swagger</h3>" + fig("16-swagger-operaciones", "Operaciones documentadas en Swagger UI.", "mid")
    + fig("17-swagger-authorize", "Ventana Authorize para el token Bearer.", "mid")
    + fig("18-swagger-respuesta-protegida", "Respuesta 200 de un endpoint protegido (se ocultó el comando que contenía el token).", "crop")
    + "<h3>8.9 Pruebas automatizadas</h3><p>Las salidas siguientes son texto copiado de la consola, no capturas de pantalla.</p>"
    + "<p><strong>Backend</strong> (<code>mvnw.cmd test</code>):</p>" + console("resultado-pruebas-backend.txt")
    + "<p><strong>Frontend</strong> (<code>npm.cmd test -- --watch=false</code>):</p>" + console("resultado-pruebas-frontend.txt")
    + f"<p>Flujo automatizado en navegador: {checks_ok} de {len(flow['checks'])} comprobaciones satisfactorias. Los builds de producción de ambos proyectos finalizaron correctamente.</p>"
    + "<h3>8.10 Sistema desplegado</h3><p>Capturas del sistema publicado (Vercel, Render y Aiven), tomadas el 3 de diciembre de 2026 en un navegador. Las confirmaciones de registro y edición corresponden a la versión anterior a las ventanas flotantes.</p>"
    + fig("19-frontend-publicado", "Pantalla de acceso publicada en https://mainten-pro.vercel.app.")
    + fig("20-nube-panel", "Panel principal con la sesión de demostración.")
    + fig("21-nube-mantenimientos", "Módulo de mantenimientos con datos de la base en la nube.")
    + fig("22-nube-registro", "Registro confirmado en la nube (versión anterior).")
    + fig("23-nube-edicion", "Edición confirmada en la nube (versión anterior).")
    + fig("26-nube-ventana-edicion", "Ventana flotante de edición en la nube.")
    + fig("27-nube-ventana-eliminacion", "Ventana de confirmación de eliminación en la nube (se canceló).")
    + fig("24-nube-paginacion", "Página 2 del listado en la nube.")
    + fig("25-nube-swagger", "Swagger UI del backend publicado."))

add("""<h2>9. Conclusiones</h2><ol>
<li>La separación entre Angular y Spring Boot mediante una API REST permitió integrar, probar y configurar cada parte de manera independiente.</li>
<li>La autenticación con JWT y BCrypt, junto con Spring Security, protege los endpoints; la validación en el cliente mejora la navegación, pero la seguridad se garantiza en el servidor.</li>
<li>La arquitectura por capas concentra la lógica de negocio en los servicios y facilita escribir pruebas unitarias y de integración.</li>
<li>Aplicar validaciones en la interfaz, en la API y en la base de datos reduce el ingreso de información inconsistente.</li>
<li>Las pruebas en ejecución real revelaron defectos que las pruebas previas no detectaban, como la interfaz detenida tras un error y códigos HTTP incorrectos; probar el flujo completo es indispensable.</li>
<li>Externalizar credenciales, URL y orígenes CORS en la configuración evita exponer secretos y prepara la aplicación para el despliegue.</li>
<li>Desde lo académico, el proyecto integra contenidos de servicios web, seguridad, persistencia y aplicaciones distribuidas en una solución relacionada con la modernización de procesos del ODS 9.</li>
<li>Quedan como trabajo futuro el formulario de registro, estadísticas globales y la relación entre usuarios y mantenimientos.</li></ol>

<h2>10. Referencias</h2><div class="refs">
<p>Angular. (s. f.). <em>What is Angular?</em> Google. https://angular.dev/overview</p>
<p>Jones, M., Bradley, J. y Sakimura, N. (2015). <em>JSON Web Token (JWT)</em> (RFC 7519). Internet Engineering Task Force. https://datatracker.ietf.org/doc/html/rfc7519</p>
<p>Naciones Unidas. (s. f.-a). <em>Goal 9: Industry, innovation and infrastructure</em>. https://sdgs.un.org/goals/goal9</p>
<p>Naciones Unidas. (s. f.-b). <em>Infraestructura – Desarrollo Sostenible</em>. https://www.un.org/sustainabledevelopment/es/infrastructure/</p>
<p>Naciones Unidas. (2015). <em>Transforming our world: The 2030 Agenda for Sustainable Development</em>. https://sdgs.un.org/2030agenda</p>
<p>OpenAPI Initiative. (s. f.). <em>OpenAPI Specification</em>. https://spec.openapis.org/oas/latest.html</p>
<p>Oracle. (s. f.). <em>MySQL 8.0 Reference Manual</em>. https://dev.mysql.com/doc/refman/8.0/en/</p>
<p>SmartBear Software. (s. f.). <em>Swagger documentation</em>. https://swagger.io/docs/</p>
<p>Spring. (s. f.-a). <em>Spring Boot reference documentation</em>. https://docs.spring.io/spring-boot/index.html</p>
<p>Spring. (s. f.-b). <em>Spring Security reference documentation</em>. https://docs.spring.io/spring-security/reference/index.html</p>
<p>springdoc-openapi. (s. f.). <em>OpenAPI 3 library for Spring Boot</em>. https://springdoc.org/</p>
</div>""")

# La estructura pedida numera la portada como apartado 1.
html_body = "".join(body)
for old in range(10, 0, -1):
    html_body = html_body.replace(f"<h2>{old}. ", f"<h2>{old + 1}. ").replace(f'<h2 class="break">{old}. ', f'<h2 class="break">{old + 1}. ')
    for sub in range(1, 11):
        html_body = html_body.replace(f"<h3>{old}.{sub} ", f"<h3>{old + 1}.{sub} ")
html_body = html_body.replace("(sección 8)", "(sección 8, Despliegue)")

css = """
@page { size: A4; margin: 20mm 19mm 20mm 19mm; }
body { font-family: Arial, sans-serif; font-size: 10.6pt; line-height: 1.5; color: #1d2b38; margin: 0; }
h2 { color: #12304a; font-size: 15pt; border-bottom: 2px solid #2f66c8; padding-bottom: 3px; margin: 20px 0 8px; break-after: avoid; }
h2.break { break-before: page; margin-top: 0; }
h3 { color: #2f66c8; font-size: 11.5pt; margin: 12px 0 4px; break-after: avoid; }
p { margin: 5px 0 8px; text-align: justify; } li { margin-bottom: 3px; }
code { font-family: Consolas, monospace; font-size: 9.3pt; }
pre { font-family: Consolas, monospace; font-size: 7.6pt; line-height: 1.35; background: #f3f6f9; border: 1px solid #dce4ea; padding: 8px; white-space: pre-wrap; word-break: break-word; }
table { width: 100%; border-collapse: collapse; margin: 6px 0 12px; font-size: 9.3pt; }
th, td { border: 1px solid #cdd9e3; padding: 4px 7px; text-align: left; vertical-align: top; }
thead th { background: #12304a; color: #fff; } tr { break-inside: avoid; }
figure { margin: 10px 0 14px; break-inside: avoid; text-align: center; }
figure img { max-width: 100%; max-height: 112mm; border: 1px solid #cdd9e3; }
figure.mid img { max-height: 90mm; } figure.phone img { max-height: 135mm; }
figure.crop .frame { height: 175mm; overflow: hidden; border: 1px solid #cdd9e3; }
figure.crop img { width: 135mm; max-height: none; border: 0; }
figcaption { font-size: 8.8pt; color: #58697a; margin-top: 4px; }
.warn { background: #fff6e5; border-left: 4px solid #d98e04; padding: 8px 10px; }
.refs p { padding-left: 26px; text-indent: -26px; text-align: left; overflow-wrap: anywhere; }
.cover { height: 250mm; break-after: page; display: flex; flex-direction: column; justify-content: center; align-items: center; text-align: center; }
.cover p { text-align: center; }
.mark { width: 74px; height: 74px; border-radius: 18px; background: #2f66c8; color: #fff; font-size: 40px; font-weight: bold; line-height: 74px; }
.kicker { letter-spacing: 2px; color: #58697a; font-size: 9.5pt; margin-top: 24px; }
.title { font-size: 36pt; color: #12304a; margin: 4px 0; } .subtitle { font-size: 15pt; margin-bottom: 40px; }
.data { width: 82%; font-size: 11pt; } .data th { width: 34%; background: #eef4f8; } .data th, .data td { padding: 9px 12px; }
"""
html = f'<!doctype html><html lang="es"><meta charset="utf-8"><title>EF_GRUPO_03 - MaintenPro</title><style>{css}</style><body>{html_body}</body></html>'
source = HERE / "EF_GRUPO_03.html"
source.write_text(html, encoding="utf-8")

OUT.parent.mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as tmp:
    raw = Path(tmp) / "raw.pdf"
    subprocess.run([EDGE, "--headless=new", f"--user-data-dir={tmp}\\profile", "--no-pdf-header-footer",
                    f"--print-to-pdf={raw}", source.as_uri()], check=True, timeout=90, capture_output=True)
    doc = pymupdf.open(raw)
    for number, page in enumerate(doc, start=1):
        if number == 1:
            continue
        w, h = page.rect.width, page.rect.height
        page.insert_text((54, h - 26), "MaintenPro · Informe final · Grupo 03", fontsize=8, color=(.35, .41, .48))
        page.insert_text((w - 70, h - 26), str(number), fontsize=9, color=(.35, .41, .48))
    doc.set_metadata({"title": "EF_GRUPO_03 - MaintenPro", "author": "Adrian Caleb Chunga Mateo"})
    doc.save(OUT, garbage=4, deflate=True)
    print("PDF:", OUT, "páginas:", doc.page_count, "figuras:", figure_no)
    previews = Path(tempfile.gettempdir()) / "maintenpro_preview"
    shutil.rmtree(previews, ignore_errors=True)
    previews.mkdir()
    sheet = pymupdf.open()
    per = 8
    for start in range(0, doc.page_count, per):
        canvas = sheet.new_page(width=1200, height=850)
        for i in range(start, min(start + per, doc.page_count)):
            c, r = (i - start) % 4, (i - start) // 4
            canvas.show_pdf_page(pymupdf.Rect(c * 300 + 4, r * 425 + 4, c * 300 + 296, r * 425 + 420), doc, i)
            canvas.draw_rect(pymupdf.Rect(c * 300 + 4, r * 425 + 4, c * 300 + 296, r * 425 + 420), color=(.5, .5, .5))
        canvas.get_pixmap().save(previews / f"sheet{start // per + 1}.png")
    print("previews:", previews)
    doc.close()
