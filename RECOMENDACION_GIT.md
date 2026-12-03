# Git: estado y recomendación

## Estado

El 3 de diciembre de 2026 no existía un repositorio. Ese día, durante la revisión final, se creó uno **local** en la rama `main`, con commits agrupados por área. El historial empieza ahí: no refleja el desarrollo anterior. El remoto es un repositorio **público** en GitHub: https://github.com/sistemas-sft/MaintenPro

Si el proyecto tiene un repositorio anterior en GitHub u otra ubicación, conviene clonar ese y copiar encima los cambios, para conservar su historial.

```powershell
git log --oneline --graph
```

## Subir cambios

```powershell
git push
```

Al ser público, el docente puede revisar el historial sin invitación. No suba contraseñas ni archivos `.env`. Los commits llevan el nombre y correo configurados en Git.

## Evidencias colaborativas

El proyecto declara un solo integrante. No se deben inventar colaboradores. Evidencias legítimas: historial propio de commits, ramas por funcionalidad, pull requests revisados y, si existió, observaciones reales del docente o compañeros registradas como *issues*. Consulte con el docente cómo se evalúa el criterio en un grupo de una persona. El uso de asistentes de IA debe declararse según las normas del curso.
