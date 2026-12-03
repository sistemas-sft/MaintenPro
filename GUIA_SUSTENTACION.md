# Guía de sustentación – MaintenPro

## Guion sugerido (10 a 12 minutos)

1. **Problema (1 min):** registros dispersos de mantenimiento dificultan el seguimiento.
2. **Arquitectura (2 min):** Angular → API REST (JSON + JWT) → Spring Boot → JPA → MySQL.
3. **Demostración (4 min):** pasos 1 a 12 del manual del profesor.
4. **Seguridad (2 min):** BCrypt, JWT, filtro, roles, 401 y 403, CORS.
5. **Swagger y pruebas (2 min):** Authorize, una operación, ejecución de pruebas.
6. **Cierre (1 min):** conclusiones, limitaciones y estado del despliegue.

## Antes de empezar

- [ ] MySQL, backend y frontend iniciados.
- [ ] Inicio de sesión probado con la cuenta de demostración.
- [ ] Swagger abierto en otra pestaña.
- [ ] No mostrar en pantalla contraseñas, tokens ni variables de entorno.

## Recorrido de una petición

| Paso | Archivo |
|---|---|
| El formulario envía los datos | `pages/mantenimientos/mantenimientos.ts` |
| El interceptor añade el token | `core/interceptors/auth.interceptor.ts` |
| El filtro valida el JWT | `security/JwtAuthenticationFilter.java` |
| Reglas de acceso | `config/SecurityConfig.java` |
| El controlador recibe y valida | `controller/MantenimientoController.java` |
| Lógica de negocio | `service/MantenimientoService.java` |
| Persistencia | `repository/MantenimientoRepository.java` |
| Errores uniformes | `controller/GlobalExceptionHandler.java` |

## Preguntas probables

- **¿Qué contiene el JWT?** El correo (`sub`), la emisión y la expiración, firmado con HMAC. No está cifrado: no debe llevar datos sensibles. El rol se consulta en la base en cada petición.
- **¿Por qué BCrypt?** Es un hash lento con sal; no permite recuperar la contraseña.
- **¿Diferencia entre 401 y 403?** 401: no hay identidad válida. 403: hay identidad, pero sin permiso.
- **¿Por qué se desactiva CSRF?** La API no usa cookies de sesión; el token viaja en la cabecera `Authorization`.
- **¿Qué hace el Auth Guard si el backend es quien valida?** Mejora la navegación comprobando formato y expiración; la seguridad real está en el backend.
- **¿Cómo funciona la paginación?** Angular envía `page`, `size`, `sortBy` y `direction`; el servicio los valida y crea un `Pageable`.
- **¿Por qué `sessionStorage`?** La sesión termina al cerrar la pestaña. Es legible por JavaScript, así que depende de evitar XSS.
- **¿Qué es CORS?** El permiso del servidor para que un origen distinto consuma la API.
- **¿Por qué H2 en las pruebas?** Para no modificar la base MySQL real.

## Dificultades resueltas (explicables)

1. Angular sin Zone.js no actualizaba la vista tras un error: se notifica el cambio con `ChangeDetectorRef` y se añadió una prueba.
2. Rutas inexistentes respondían 500: el manejador global ahora respeta el código de las excepciones de Spring MVC.

## Limitaciones y trabajo futuro

Sin despliegue publicado; sin formulario de registro en Angular; sin relación entre mantenimientos y usuarios; sin límite de intentos de login; estadísticas por página y no globales.
