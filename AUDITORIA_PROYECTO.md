# Auditoría del proyecto MaintenPro

**Fecha:** 3 de diciembre de 2026 · **Grupo:** 03 · **Integrante:** Adrian Caleb Chunga Mateo

Esta versión sustituye a la auditoría generada horas antes el mismo día (conservada en `respaldo_previo_20261203_1350/`). Aquella documentaba mejoras ya aplicadas, pero no había probado el sistema en ejecución. Aquí los hallazgos se comprobaron ejecutando el proyecto.

## 1. Cómo se verificó

| Verificación | Entorno | Resultado inicial |
|---|---|---|
| `mvnw.cmd test` | H2 en memoria | 31 pruebas, 0 fallos, 0 errores |
| `npm.cmd test -- --watch=false` | Vitest/jsdom | 2 pruebas satisfactorias |
| Build de producción Angular | local | correcto |
| Importación de `T3_BD_GRUPO_03.sql` | MySQL 8.0.46 temporal, puerto 3307 | correcta |
| 28 comprobaciones HTTP de extremo a extremo | backend + MySQL temporal | 25 correctas, **3 fallidas** |
| Login con contraseña errónea en navegador | Angular en `localhost:4200` | **fallido** |

La base MySQL local del equipo (puerto 3306) no se consultó ni se modificó.

## 2. Estado actual y funcionalidades comprobadas

- **Arquitectura:** Controller, Service, Repository, Model, DTO, Config y Security en Spring Boot 4.1.1 (Java 25). Angular 21 standalone.
- **Autenticación:** registro (201), correo repetido (409), datos inválidos (400), login (200 con JWT) y clave errónea (401). BCrypt en el registro.
- **Autorización:** sin token o token inválido (401); rol USER en endpoint administrativo (403).
- **CRUD:** crear (201), consultar por ID (200), actualizar (200), eliminar (204), inexistente (404), datos o fecha inválidos (400). Acentos preservados en MySQL.
- **Paginación:** devuelve contenido, número, tamaño, total de elementos y total de páginas; parámetros fuera de rango responden 400.
- **CORS:** permite `http://localhost:4200` y rechaza un origen ajeno.
- **Swagger:** `/swagger-ui/index.html` y `/v3/api-docs` responden 200.

## 3. Problemas detectados

### Críticos (afectan la demostración)

1. **La interfaz no se actualiza tras errores.** La aplicación Angular funciona sin Zone.js y los componentes mutan campos simples. Con una contraseña errónea, el botón queda indefinidamente en «Ingresando...» y no aparece ningún mensaje. El mismo patrón afecta a los errores al guardar o eliminar.
2. **Errores HTTP convertidos en 500.** El manejador de `Exception` intercepta las excepciones estándar de Spring MVC: ruta inexistente (404), método no permitido (405) y tipo de contenido no soportado (415) responden 500.

### Importantes

3. La fecha por defecto del formulario se calcula en UTC; en Perú (UTC−5) por la noche propone el día siguiente.
4. El guard solo comprueba que exista un token; un token expirado o mal formado permite abrir la vista protegida hasta que falla la primera petición.
5. El login muestra «No se pudo conectar con el servidor» ante cualquier error distinto de 401, incluido un 400 de validación.
6. El formulario permite pulsar varias veces «Registrar» mientras se guarda (riesgo de duplicados).
7. Un mismo error se muestra dos veces (formulario y listado).
8. La cabecera muestra «Administrador» fijo, aunque la cuenta tenga rol USER.
9. Swagger no documenta los códigos de respuesta de cada operación.
10. El filtro JWT registra cada petición autenticada en nivel `INFO` y los tokens vencidos como `ERROR`.

### Entrega y documentación

11. No existe repositorio Git: no hay historial ni evidencias de trabajo colaborativo.
12. No hay despliegue ni archivos de configuración de despliegue.
13. El SQL no declara `SET NAMES utf8mb4`, y el comando del README (`Get-Content | mysql`) puede dañar los acentos en Windows PowerShell 5.1.
14. El SQL no crea la cuenta de demostración: la contraseña definida por el integrante no está disponible (correctamente, no figura en ningún archivo).
15. El informe PDF existente tiene 5 páginas y no contiene capturas reales.
16. La carpeta `tmp/` conserva una copia intermedia del código; no forma parte de la entrega.

## 4. Mejoras necesarias

Corregir los puntos 1–10 con cambios acotados y pruebas de regresión; preparar configuración de despliegue; completar SQL, README, manual, informe con capturas reales, guía de sustentación y paquete ZIP limpio.

## 5. Riesgos técnicos

- `ddl-auto=update` puede alterar el esquema al arrancar; conviene `validate` en producción.
- El token en `sessionStorage` es legible por JavaScript (riesgo ante XSS); se conserva por ser la arquitectura definida. Angular escapa las plantillas por defecto.
- El registro es público y cualquier usuario autenticado puede modificar todos los mantenimientos. Es coherente con el alcance actual, pero debe conocerse antes de publicar.
- No hay limitación de intentos de inicio de sesión.
- Swagger es público; puede desactivarse por variable de entorno en producción.
- Los planes gratuitos de hosting suelen suspender el servicio por inactividad y el primer acceso puede tardar.

## 6. Plan de trabajo

1. Backend: errores HTTP, registros, documentación OpenAPI, configuración de producción y pruebas.
2. Frontend: actualización de vista, fecha, guard, mensajes, doble envío y pruebas.
3. Verificación real en navegador y Swagger, con capturas.
4. Despliegue preparado (sin publicar) y script SQL.
5. README, manual, informe PDF, guía de sustentación, recomendación de Git y `ENTREGA_FINAL`.

## 7. Resultado tras las correcciones (3 de diciembre de 2026)

Las secciones 1 a 6 describen el estado **antes** de esta revisión.

| Problema | Estado |
|---|---|
| 1. Vista detenida tras errores | Corregido y verificado en navegador; prueba nueva |
| 2. 404/405/415 como 500 | Corregido; 3 pruebas nuevas |
| 3. Fecha en UTC | Corregido; 2 pruebas nuevas |
| 4. Guard sin expiración | Corregido; 3 pruebas nuevas |
| 5–8. Mensajes de login, doble envío, error duplicado, cabecera | Corregidos |
| Formulario vacío con errores tras guardar (detectado en capturas) | Corregido |
| 9. Códigos de respuesta en Swagger | Documentados; prueba nueva |
| 10. Nivel de registro del filtro JWT | `DEBUG` y `WARN` |
| 11. Repositorio Git | Repositorio público en GitHub (`sistemas-sft/MaintenPro`); el historial empieza el 3 de diciembre. Ver `RECOMENDACION_GIT.md` |
| 12. Despliegue | Desplegado: frontend en https://mainten-pro.vercel.app, backend en https://maintenpro-backend.onrender.com y MySQL en Aiven. Verificados acceso, listado, registro, edición, paginación y Swagger; eliminación en la nube sin verificar |
| 13. SQL y acentos | Corregido; 12 registros y restricciones `CHECK` |
| 14. Cuenta de demostración | Script `scripts/crear-usuario-demo.ps1`; el SQL no contiene contraseña ni hash |
| 15. Informe PDF | Regenerado con capturas reales |

### Verificaciones finales

- Backend: 35 pruebas, 0 fallos, 0 errores.
- Frontend: 10 pruebas satisfactorias; build de producción correcto.
- `mvnw.cmd spring-boot:run` con MySQL temporal: 28 de 28 comprobaciones.
- Imagen Docker del backend construida y ejecutada con `JPA_DDL_AUTO=validate`: 28 de 28 comprobaciones.
- API con MySQL 8.0.46 temporal: 28 de 28 comprobaciones.
- Navegador (Edge automatizado): 27 de 27 comprobaciones, incluidas las ventanas flotantes de edición y eliminación.
- SQL: importado dos veces sin duplicar; esquema aceptado por Hibernate con `JPA_DDL_AUTO=validate`; contraseña almacenada con prefijo `$2a$` y 60 caracteres.

### Sin verificar

- La base MySQL habitual del equipo (puerto 3306) y la cuenta de demostración que pueda existir en ella.
- Backend en Render, base en Aiven y alternativa Netlify. En Vercel solo se comprobó la carga del frontend (`/`, `/config.js` y `/mantenimientos` responden 200).
- Navegadores distintos de Edge.

Si la base local ya tiene las tablas, el script no las altera ni añade las restricciones `CHECK`.
