# Despliegue de MaintenPro

**Estado real al 3 de diciembre de 2026: despliegue parcial.** El **frontend** está publicado en https://mainten-pro.vercel.app (Vercel, plan Hobby). El **backend y la base de datos no están desplegados**, por lo que el inicio de sesión en la página publicada no funciona para el público.

El proyecto de Vercel es `mainten-pro`, conectado a la rama `main` del repositorio público. `API_URL` apunta provisionalmente a `http://localhost:8080/api`; debe cambiarse por la dirección del backend y volver a desplegar.

## 1. Alternativas evaluadas

| Componente | Opción | A favor | En contra |
|---|---|---|---|
| Frontend | **Vercel** (recomendada) | Hosting estático sencillo, HTTPS | Requiere cuenta |
| Frontend | Netlify | Equivalente | Requiere cuenta |
| Backend | **Render** (recomendada) | Admite Docker (necesario para Java) y variables de entorno | El plan gratuito se suspende por inactividad |
| Backend | Railway | Despliegue ágil e incluye MySQL | Uso gratuito limitado; puede generar cobros |
| MySQL | **Aiven for MySQL** (recomendada) | Ofrece MySQL administrado con plan gratuito | Capacidad limitada, exige TLS |
| MySQL | Railway MySQL | Junto al backend | Posible costo |

Los precios y límites cambian: confírmelos en la web de cada proveedor antes de crear nada y no registre un medio de pago sin decidirlo expresamente.

## 2. Arquitectura propuesta

Navegador → Vercel (Angular estático) → HTTPS/JSON + JWT → Render (Spring Boot en Docker) → JDBC con TLS → MySQL administrado.

## 3. Requisitos previos

- Repositorio en GitHub con este proyecto (Render y Vercel despliegan desde Git). Revise antes [RECOMENDACION_GIT.md](RECOMENDACION_GIT.md).
- Cuentas propias en los proveedores.

## 4. Base de datos

1. Cree el servicio MySQL y anote host, puerto, usuario y contraseña en un lugar privado.
2. Importe el script (si el proveedor ya creó otra base, edite `CREATE DATABASE` y `USE` en una copia):

```powershell
cmd /c "mysql --default-character-set=utf8mb4 --ssl-mode=REQUIRED -h HOST -P PUERTO -u USUARIO -p < T3_BD_GRUPO_03.sql"
```

## 5. Backend en Render

Cree un Blueprint a partir de `render.yaml` (o un servicio web Docker con directorio raíz `backend`) y complete:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:PUERTO/gestion_mantenimiento?sslMode=REQUIRED` |
| `DB_USERNAME`, `DB_PASSWORD` | credenciales del proveedor |
| `APP_JWT_SECRET` | clave Base64 aleatoria nueva (distinta de la local) |
| `CORS_ALLOWED_ORIGINS` | origen exacto del frontend, sin barra final |
| `JPA_DDL_AUTO` | `validate` |
| `SWAGGER_ENABLED` | `true` durante la evaluación |

Render asigna `PORT` automáticamente.

## 6. Frontend en Vercel

1. Importe el repositorio y seleccione `frontend` como directorio raíz.
2. Defina `API_URL=https://SU-BACKEND/api`.
3. Despliegue. `vercel.json` compila, escribe `config.js` y redirige las rutas de Angular a `index.html`.
4. Copie el dominio asignado en `CORS_ALLOWED_ORIGINS` y reinicie el backend.

## 7. Cuenta de demostración

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\crear-usuario-demo.ps1 -ApiUrl https://SU-BACKEND/api
```

## 8. Verificación de conectividad

- [ ] `https://SU-BACKEND/v3/api-docs` responde 200.
- [ ] `https://SU-BACKEND/api/mantenimientos` sin token responde 401.
- [ ] El login desde el frontend publicado funciona y la consola no muestra errores CORS.
- [ ] Registrar, editar, eliminar y paginar.
- [ ] Recargar `https://SU-FRONTEND/mantenimientos` no produce 404.
- [ ] Añadir la URL real y las capturas al README e informe.

Antes de la sustentación abra el sistema unos minutos antes, por la posible suspensión del plan gratuito.
