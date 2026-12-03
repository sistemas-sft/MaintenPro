# Git: estado y recomendación

## Estado

El 3 de diciembre de 2026 no existía un repositorio. Ese día, durante la revisión final, se creó uno **local** en la rama `main`, con commits agrupados por área. El historial empieza ahí: no refleja el desarrollo anterior. **No hay remoto ni se publicó nada.**

Si el proyecto tiene un repositorio anterior en GitHub u otra ubicación, conviene clonar ese y copiar encima los cambios, para conservar su historial.

```powershell
git log --oneline --graph
```

## Publicar en un remoto

Cree en su cuenta un repositorio vacío (privado, salvo que el curso pida lo contrario) y reemplace la URL:

```powershell
git remote add origin https://github.com/SU_USUARIO/SU_REPOSITORIO.git
```

```powershell
git push -u origin main
```

Los commits llevan el nombre y correo configurados en Git y una línea `Co-Authored-By` del asistente de IA utilizado.

## Evidencias colaborativas

El proyecto declara un solo integrante. No se deben inventar colaboradores. Evidencias legítimas: historial propio de commits, ramas por funcionalidad, pull requests revisados y, si existió, observaciones reales del docente o compañeros registradas como *issues*. Consulte con el docente cómo se evalúa el criterio en un grupo de una persona. El uso de asistentes de IA debe declararse según las normas del curso.
