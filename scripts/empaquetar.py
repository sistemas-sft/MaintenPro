"""Genera ENTREGA_FINAL sin dependencias, compilados, respaldos ni secretos."""
import shutil
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEST = ROOT / "ENTREGA_FINAL"
EXCLUDED_DIRS = {"node_modules", "target", ".angular", "dist", ".git", ".vscode", ".idea", "coverage", "__pycache__"}
EXCLUDED_SUFFIXES = {".log", ".tmp", ".class", ".pem", ".p12", ".jks", ".key"}


def allowed(path: Path) -> bool:
    relative = path.relative_to(ROOT)
    if EXCLUDED_DIRS.intersection(relative.parts[:-1]):
        return False
    name = path.name
    if name.startswith(".env") and name != ".env.example":
        return False
    return path.suffix.lower() not in EXCLUDED_SUFFIXES


def pack(zip_name: str, sources: list[str]) -> None:
    with zipfile.ZipFile(DEST / zip_name, "w", zipfile.ZIP_DEFLATED) as archive:
        for source in sources:
            item = ROOT / source
            files = [item] if item.is_file() else sorted(p for p in item.rglob("*") if p.is_file())
            for file in files:
                if allowed(file):
                    archive.write(file, file.relative_to(ROOT).as_posix())
        print(zip_name, len(archive.namelist()), "archivos")


DEST.mkdir(exist_ok=True)
pack("EF_BE_GRUPO_03.zip", ["backend", "scripts/crear-usuario-demo.ps1", "scripts/crear-demo-local.ps1", "render.yaml", ".env.example"])
pack("EF_FE_GRUPO_03.zip", ["frontend"])
for generated in ["pdf/EF_GRUPO_03.pdf", "pdf/GUIA_SUSTENTACION.pdf", "ppt/EF_PPT_GRUPO_03.pptx"]:
    source = ROOT / "output" / generated
    if source.exists():
        shutil.copy2(source, DEST / source.name)
    else:
        print("AVISO: falta", source.relative_to(ROOT).as_posix())
for document in ["T3_BD_GRUPO_03.sql", "README.md", "MANUAL_PROFESOR.md", "AUDITORIA_PROYECTO.md",
                 "DESPLIEGUE.md", "GUIA_SUSTENTACION.md", "RECOMENDACION_GIT.md"]:
    shutil.copy2(ROOT / document, DEST / document)
