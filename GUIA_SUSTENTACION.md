# Guía de presentación – MaintenPro (Grupo 03)

## 1. Qué entregar

Confirme primero lo que pide el aula virtual o el docente. Entrega recomendada, desde la carpeta `ENTREGA_FINAL`:

| Archivo | Qué es | ¿Subir? |
|---|---|---|
| `EF_GRUPO_03.pdf` | Informe final | Sí |
| `EF_BE_GRUPO_03.zip` | Código del backend | Sí |
| `EF_FE_GRUPO_03.zip` | Código del frontend | Sí |
| `T3_BD_GRUPO_03.sql` | Script de la base de datos | Sí |
| `EF_PPT_GRUPO_03.pptx` | Presentación | Sí |
| `MANUAL_PROFESOR.md` | Cómo evaluar el sistema | Recomendado |
| `README.md` | Instalación | Opcional (si lo piden) |
| `DESPLIEGUE.md`, `AUDITORIA_PROYECTO.md`, `RECOMENDACION_GIT.md` | Notas de trabajo | Solo si lo piden |
| `GUIA_SUSTENTACION` (`.md` y `.pdf`) | Esta guía, para usted | No |

La contraseña de demostración se entrega al docente por un canal privado, nunca dentro de los archivos.

## 2. Qué tener abierto

Abra todo **10 minutos antes**, en este orden:

| N.º | Ventana | Dirección o archivo |
|---|---|---|
| 1 | Presentación en PowerPoint | `EF_PPT_GRUPO_03.pptx` (F5 para iniciar) |
| 2 | Swagger (despierta el backend) | https://maintenpro-backend.onrender.com/swagger-ui/index.html |
| 3 | Aplicación, con la pantalla de acceso | https://mainten-pro.vercel.app |
| 4 | Repositorio | https://github.com/sistemas-sft/MaintenPro |
| 5 | Editor de código | Carpeta del proyecto, con los archivos de la sección 5 |
| 6 | Informe, por si piden una página | `EF_GRUPO_03.pdf` |

- La primera carga en Render puede tardar 50 segundos o más. Espere a que Swagger aparezca antes de empezar.
- Cierre WhatsApp, correo, Aiven, los paneles con variables y cualquier archivo con contraseñas.
- Tenga la contraseña de demostración anotada en privado.
- Al pulsar **Editar** debe abrirse una ventana flotante. Si el formulario aparece arriba, la nube aún tiene la versión anterior.

## 3. Guion (10 a 12 minutos)

| Tiempo | Diapositivas | Contenido |
|---|---|---|
| 0:00 – 1:30 | 1 y 2 | Presentación y problema |
| 1:30 – 3:30 | 3 a 5 | Solución, arquitectura y tecnologías |
| 3:30 – 5:30 | 6 y 7 | Seguridad y API (mostrar Swagger) |
| 5:30 – 9:30 | 8 y 9 | **Demostración en vivo** |
| 9:30 – 11:00 | 10 a 12 | Despliegue, pruebas, dificultades |
| 11:00 – 12:00 | 13 | Conclusión y preguntas |

Cada diapositiva tiene notas del orador con lo que puede decir.

## 4. Demostración paso a paso

| Paso | Qué hacer | Qué debe verse | Qué decir |
|---|---|---|---|
| 1 | Entrar a la aplicación con una contraseña incorrecta | «Credenciales incorrectas» | El backend rechaza el acceso |
| 2 | Entrar con `prueba4@maintenpro.com` | Panel principal | Se recibe un token JWT |
| 3 | Abrir **Mantenimientos** | Tabla y total | Datos que vienen de MySQL en la nube |
| 4 | Registrar el equipo `DEMO-SUSTENTACION` | Aviso verde y total +1 | Validación en cliente y servidor |
| 5 | **Editar** ese registro, cambiar a Completado y guardar | Ventana flotante y aviso | Petición PUT sin perder la posición |
| 6 | Pulsar **Siguiente** y **Anterior** | Cambio de página | La paginación la hace el servidor |
| 7 | **Eliminar** `DEMO-SUSTENTACION` y confirmar | Ventana de confirmación; total vuelve al anterior | Petición DELETE |
| 8 | **Cerrar sesión** | Pantalla de acceso | Sin token no hay acceso |

Elimine solo el registro que usted creó.

### Si algo falla (plan B)

- **No carga o tarda:** es el plan gratuito. Si la pantalla de acceso avisa que el servidor está iniciando, espere hasta 2 minutos sin cerrarla.
- **No hay Internet:** use las diapositivas 8 y 9 y las capturas del informe, o ejecute en local (README, secciones 2 a 5). Ensáyelo antes.
- **La sesión expiró:** vuelva a iniciar sesión.
- **La base no responde:** revise antes en Aiven que el servicio diga `Running`; la prueba de la plataforma tiene duración limitada.

## 5. Archivos para explicar el código

### Recorrido de una petición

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

## 6. Preguntas probables

- **¿Qué contiene el JWT?** El correo (`sub`), la emisión y la expiración, firmado con HMAC. No está cifrado: no debe llevar datos sensibles. El rol se consulta en la base en cada petición.
- **¿Por qué BCrypt?** Es un hash lento con sal; no permite recuperar la contraseña.
- **¿Diferencia entre 401 y 403?** 401: no hay identidad válida. 403: hay identidad, pero sin permiso.
- **¿Por qué se desactiva CSRF?** La API no usa cookies de sesión; el token viaja en la cabecera `Authorization`.
- **¿Qué hace el Auth Guard si el backend es quien valida?** Mejora la navegación comprobando formato y expiración; la seguridad real está en el backend.
- **¿Cómo funciona la paginación?** Angular envía `page`, `size`, `sortBy` y `direction`; el servicio los valida y crea un `Pageable`.
- **¿Por qué `sessionStorage`?** La sesión termina al cerrar la pestaña. Es legible por JavaScript, así que depende de evitar XSS.
- **¿Qué es CORS?** El permiso del servidor para que un origen distinto consuma la API.
- **¿Por qué H2 en las pruebas?** Para no modificar la base MySQL real.

## 7. Dificultades resueltas

1. Angular sin Zone.js no actualizaba la vista tras un error: se notifica el cambio con `ChangeDetectorRef` y se añadió una prueba.
2. Rutas inexistentes respondían 500: el manejador global ahora respeta el código de las excepciones de Spring MVC.
3. Editar obligaba a desplazarse hasta el formulario: ahora se usa una ventana flotante (`<dialog>`), reutilizando el mismo componente de formulario.

## 8. Limitaciones y trabajo futuro

Sin formulario de registro de usuarios en Angular; sin relación entre mantenimientos y usuarios; sin límite de intentos de inicio de sesión; estadísticas por página y no globales; el plan gratuito del backend se suspende por inactividad.

## 9. Lista final

- [ ] Ensayo completo con cronómetro.
- [ ] Contraseña de demostración probada ese mismo día.
- [ ] Aiven en estado `Running` y Swagger cargado.
- [ ] Archivos de `ENTREGA_FINAL` subidos al aula virtual.
