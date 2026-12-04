# MaintenPro – Sistema de Gestión de Mantenimiento

Proyecto integrador del curso **Soluciones Web y Aplicaciones Distribuidas** · Grupo 03 · Periodo 2026-2
Integrante: Adrian Caleb Chunga Mateo · Docente: Jhon Paul Anampa Garcia

## Descripción

Aplicación web para registrar, consultar, actualizar y eliminar mantenimientos de equipos, con acceso autenticado y la información centralizada en MySQL.

## Tecnologías

| Capa | Tecnologías |
|---|---|
| Backend | Java 25, Spring Boot 4.1.1, Maven, Spring Data JPA, Spring Security, JWT (JJWT 0.12.6), BCrypt, Springdoc OpenAPI 3.2.0 |
| Frontend | Angular 21, TypeScript 5.9, HTML, CSS |
| Base de datos | MySQL 8.0 |
| Pruebas | JUnit, Spring Test, Mockito, H2 en memoria, Vitest |

## Requisitos previos

- JDK 25 (`java -version`).
- Node.js 24 LTS (probado con 24.22.3) y npm.
- MySQL Server 8.0.
- Conexión a Internet la primera vez (descarga de dependencias).

Si trabaja con los ZIP de entrega, descomprima `EF_BE_GRUPO_03.zip` y `EF_FE_GRUPO_03.zip` **en la misma carpeta**. Los comandos se ejecutan desde esa carpeta raíz.

## 1. Instalar MySQL

Instale MySQL Server 8.0 con MySQL Installer (https://dev.mysql.com/downloads/installer/), defina la clave del usuario `root` y verifique que el servicio `MySQL80` esté iniciado.

## 2. Importar la base de datos

```powershell
cmd /c "`"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`" --default-character-set=utf8mb4 -u root -p < T3_BD_GRUPO_03.sql"
```

También puede abrir el archivo en MySQL Workbench y ejecutarlo completo. El script crea la base `gestion_mantenimiento`, las tablas `usuarios` y `mantenimientos` con sus restricciones, y 12 registros ficticios `DEMO-MP-001` a `012`. No borra ni modifica datos existentes y puede repetirse.

> Use la importación de `cmd` anterior y no `Get-Content ... | mysql`: Windows PowerShell 5.1 puede dañar los acentos.

## 3. Configurar el backend (variables de entorno)

En la terminal de PowerShell donde ejecutará Spring Boot:

```powershell
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '<su clave de MySQL>'
$bytes = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes); $env:APP_JWT_SECRET = [Convert]::ToBase64String($bytes)
```

| Variable | Obligatoria | Valor por defecto |
|---|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | sí | – |
| `APP_JWT_SECRET` (Base64, mínimo 32 bytes) | sí | – |
| `DB_URL` | no | `jdbc:mysql://localhost:3306/gestion_mantenimiento` |
| `APP_JWT_EXPIRATION` (ms) | no | `86400000` (24 h) |
| `CORS_ALLOWED_ORIGINS` (separados por coma) | no | `http://localhost:4200` |
| `JPA_DDL_AUTO` | no | `update` |
| `SWAGGER_ENABLED` | no | `true` |
| `PORT` | no | `8080` |

No guarde estos valores en archivos del proyecto.

## 4. Ejecutar Spring Boot

```powershell
cd backend
```

```powershell
.\mvnw.cmd spring-boot:run
```

API en `http://localhost:8080`.

## 5. Ejecutar Angular

En otra terminal, desde la carpeta raíz:

```powershell
cd frontend
```

```powershell
npm.cmd ci
```

```powershell
npm.cmd start
```

Abra `http://localhost:4200`. La URL de la API está en `frontend/public/config.js`.

## 6. Cuenta de demostración

Usuario: `prueba4@maintenpro.com`. La contraseña **no figura en ningún archivo**; el integrante la entrega al docente por un canal privado.

Si la cuenta no existe en la base (instalación nueva), créela con el backend en ejecución, desde la carpeta raíz. El script pide la contraseña de forma oculta:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\crear-usuario-demo.ps1
```

El backend almacena solo el hash BCrypt y asigna el rol `USER`.

## 7. Funcionalidades

- Inicio y cierre de sesión con JWT; rutas protegidas.
- Panel principal.
- Registro, consulta, edición y eliminación de mantenimientos; edición y confirmación en ventanas flotantes.
- Validaciones en formulario y servidor; mensajes de éxito y error.
- Paginación con 5, 10, 20 o 50 registros por página.
- Registro de usuarios mediante la API.
- Roles `USER` y `ADMIN`; endpoint administrativo de prueba.
- Documentación Swagger/OpenAPI.

Las tarjetas «Pendientes» y «Completados» cuentan los registros de la página visible.

## 8. API

| Método y ruta | Acceso | Respuestas principales |
|---|---|---|
| `POST /api/auth/register` | público | 201, 400, 409 |
| `POST /api/auth/login` | público | 200, 400, 401 |
| `GET /api/mantenimientos?page=0&size=5&sortBy=id&direction=desc` | token | 200, 400, 401 |
| `GET /api/mantenimientos/{id}` | token | 200, 401, 404 |
| `POST /api/mantenimientos` | token | 201, 400, 401 |
| `PUT /api/mantenimientos/{id}` | token | 200, 400, 401, 404 |
| `DELETE /api/mantenimientos/{id}` | token | 204, 401, 404 |
| `GET /api/admin/prueba` | `ADMIN` | 200, 401, 403 |

Ejemplo de cuerpo:

```json
{
  "equipo": "Compresor C-01",
  "tipoMantenimiento": "Preventivo",
  "descripcion": "Revisión de presión y filtros",
  "fecha": "2026-12-03",
  "responsable": "Técnico de turno",
  "estado": "Pendiente"
}
```

La respuesta paginada incluye `content`, `number`, `size`, `totalElements` y `totalPages`.

## 9. Swagger

Con el backend activo: `http://localhost:8080/swagger-ui/index.html`.
Ejecute `POST /api/auth/login`, copie `token`, pulse **Authorize**, péguelo (sin escribir `Bearer`) y pruebe los endpoints protegidos.

## 10. Pruebas

- **Autenticación:** una clave errónea muestra «Credenciales incorrectas»; sin sesión, `/mantenimientos` redirige al login.
- **CRUD:** registre un equipo, cambie su estado y elimínelo.
- **Paginación:** con los 12 registros de ejemplo y tamaño 5 hay 3 páginas.

Automatizadas:

```powershell
cd backend; .\mvnw.cmd test
```

```powershell
cd frontend; npm.cmd test -- --watch=false
```

```powershell
cd frontend; npm.cmd run build
```

Las pruebas del backend usan H2 en memoria y no tocan MySQL.

## 11. Despliegue

El sistema está **desplegado**: frontend en https://mainten-pro.vercel.app (Vercel, plan Hobby), backend en https://maintenpro-backend.onrender.com (Render, plan gratuito) y base de datos MySQL en Aiven (periodo de prueba de la plataforma, sin tarjeta). El plan gratuito de Render se suspende por inactividad: la primera petición puede tardar 50 segundos o más. Swagger: https://maintenpro-backend.onrender.com/swagger-ui/index.html. Repositorio: https://github.com/sistemas-sft/MaintenPro. Detalles en [DESPLIEGUE.md](DESPLIEGUE.md).

## 12. Solución de problemas

| Síntoma | Solución |
|---|---|
| `Could not resolve placeholder 'DB_USERNAME'` o `'APP_JWT_SECRET'` | Defina las variables en la misma terminal. |
| `Access denied for user` | Revise `DB_USERNAME` y `DB_PASSWORD`. |
| `Unknown database` | Importe el SQL. |
| Puerto 8080 o 4200 ocupado | Cierre el otro proceso; si cambia puertos, ajuste `config.js` y CORS. |
| «No se pudo conectar con el servidor» | Verifique el backend y `frontend/public/config.js`. |
| Error CORS en la consola | `CORS_ALLOWED_ORIGINS` debe coincidir con el origen de Angular; reinicie. |
| Vuelve al login | La sesión expiró; ingrese de nuevo. |
| 403 en `/api/admin/prueba` | Es lo esperado con rol `USER`. |
| Acentos dañados | Reimporte en una base nueva con el comando de la sección 2. |

## Documentos

[MANUAL_PROFESOR.md](MANUAL_PROFESOR.md) · [AUDITORIA_PROYECTO.md](AUDITORIA_PROYECTO.md) · [DESPLIEGUE.md](DESPLIEGUE.md) · [GUIA_SUSTENTACION.md](GUIA_SUSTENTACION.md) · [RECOMENDACION_GIT.md](RECOMENDACION_GIT.md)

## Cuenta de demostración en un solo paso

Compila, enciende el backend si hace falta, crea la cuenta si no existe y lo apaga. Pide las contraseñas sin mostrarlas.

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\crear-demo-local.ps1
```
