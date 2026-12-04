# Manual del profesor – MaintenPro (Grupo 03)

Estado: se puede evaluar en la **nube** o en **local**. El sistema está **desplegado**: frontend en https://mainten-pro.vercel.app (Vercel, plan Hobby), backend en https://maintenpro-backend.onrender.com (Render, plan gratuito) y base de datos MySQL en Aiven (periodo de prueba de la plataforma, sin tarjeta). El plan gratuito de Render se suspende por inactividad: la primera petición puede tardar 50 segundos o más. Ingrese con `prueba4@maintenpro.com`; la contraseña se entrega en privado. Swagger: https://maintenpro-backend.onrender.com/swagger-ui/index.html

## A. Puesta en marcha (resumen)

1. Instale JDK 25, Node.js 24 y MySQL 8.0.
2. Descomprima los dos ZIP en una misma carpeta y copie allí `T3_BD_GRUPO_03.sql`.
3. Importe el SQL, defina las variables y ejecute backend y frontend (README, secciones 2 a 5).
4. Cree la cuenta `prueba4@maintenpro.com` si no existe (README, sección 6). La contraseña se entrega en privado.

## B. Evaluación paso a paso

| # | Acción | Resultado esperado |
|---|---|---|
| 1 | Abrir `http://localhost:4200` | Pantalla de inicio de sesión |
| 2 | Ingresar una contraseña incorrecta | «Credenciales incorrectas»; el botón vuelve a estar disponible |
| 3 | Ingresar la cuenta de demostración | Panel principal; el correo aparece en la cabecera |
| 4 | Entrar a **Mantenimientos** | 12 registros de ejemplo, página 1 de 3 |
| 5 | **Siguiente** y **Anterior** | Cambia la página y el rango mostrado |
| 6 | Cambiar **Mostrar** a 10 | Página 1 de 2 |
| 7 | Escribir datos demasiado cortos | Mensajes de validación; botón deshabilitado |
| 8 | Registrar un mantenimiento válido | Mensaje de éxito; aparece primero; total 13 |
| 9 | **Editar** (abre una ventana flotante), cambiar estado, guardar | Mensaje de actualización y cambio visible |
| 10 | **Eliminar** y confirmar con «Sí, eliminar» | Mensaje de eliminación; total 12 |
| 11 | **Cerrar sesión** | Vuelve al login |
| 12 | Escribir `/mantenimientos` en la barra | Redirige al login |
| 13 | Iniciar sesión, detener el backend y pulsar **Actualizar** | «No se pudo conectar con el servidor.» |

Los totales suponen una base recién importada.

## C. API y seguridad (Swagger)

Abra `http://localhost:8080/swagger-ui/index.html`.

| Prueba | Esperado |
|---|---|
| `GET /api/mantenimientos` sin autorizar | 401 |
| `POST /api/auth/login`, copiar token, **Authorize** | Listado devuelve 200 |
| `GET /api/admin/prueba` con rol USER | 403 |
| Crear con `tipoMantenimiento: "Otro"` | 400 |
| `GET /api/mantenimientos/999999` | 404 |
| Registrar de nuevo el mismo correo | 409 |

Para probar `ADMIN` en una base de evaluación, cambie el rol de un usuario de prueba:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE email = '<correo de prueba>';
```

## D. Verificar el cifrado de contraseñas

```sql
SELECT email, rol, LEFT(password, 4) AS prefijo, CHAR_LENGTH(password) AS longitud FROM usuarios;
```

Se espera el prefijo `$2a$` (BCrypt) y longitud 60.

## E. Pruebas automatizadas

`.\mvnw.cmd test` en `backend` (35 pruebas) y `npm.cmd test -- --watch=false` en `frontend` (10 pruebas). Resultados obtenidos el 3 de diciembre de 2026: todas satisfactorias.

## F. Evidencias

El informe `EF_GRUPO_03.pdf` incluye capturas reales de una ejecución local con una base MySQL temporal y datos ficticios.
