"""Respalda el repositorio completo y verifica la etiqueta en una restauración."""
import argparse
import gzip
import hashlib
import json
from pathlib import Path
import re
from shutil import copyfileobj
import subprocess
from datetime import datetime
from xml.etree import ElementTree


def ejecutar(*argumentos):
    return subprocess.check_output(argumentos, encoding="utf-8", errors="replace").strip()


def huellas(carpeta):
    return {p.relative_to(carpeta).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
            for p in carpeta.rglob("*") if p.is_file()}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path("lab/svn"))
    parser.add_argument("--verificacion", type=Path, default=Path("lab/restauracion-final"))
    parser.add_argument("--etiqueta", default="v1.0.0")
    parser.add_argument("--revision-probada", type=int, help="Revisión en la que se probaron las fuentes de una etiqueta nueva.")
    args = parser.parse_args()
    if not re.fullmatch(r"[a-zA-Z0-9][a-zA-Z0-9.-]*", args.etiqueta):
        parser.error("Etiqueta SVN inválida.")
    if args.etiqueta != "v1.0.0" and args.revision_probada is None:
        parser.error("Indica la revisión probada de la etiqueta nueva.")
    repo = args.repo.resolve()
    verificacion = args.verificacion.resolve()
    verificacion.mkdir(parents=True, exist_ok=False)
    guia = Path(__file__).resolve().parent
    respaldo = guia / "repo_respaldo" / f"pliego-{args.etiqueta}.svndump.gz"
    if respaldo.exists():
        raise FileExistsError("Ya existe un respaldo final. Conserva su versión antes de repetir.")
    etiqueta = f"tags/{args.etiqueta}"
    revision = ejecutar("svnlook", "youngest", str(repo))
    fuente = repo.as_uri()
    restored_repo = verificacion / "svn"
    svn_opts = ["--non-interactive", "--no-auth-cache", "--config-dir", str(verificacion / "config")]
    ejecutar("svnlook", "tree", str(repo), etiqueta, "--non-recursive")
    creacion = ElementTree.fromstring(
        ejecutar("svn", "log", "-l", "1", "--verbose", "--xml", fuente + "/" + etiqueta, *svn_opts)
    ).find("logentry")
    copia = creacion.find("paths/path[@copyfrom-path='/trunk']")
    if copia is None or copia.text != "/" + etiqueta:
        raise RuntimeError("La etiqueta debe ser una copia de una revisión de trunk.")
    revision_contenido = copia.attrib["copyfrom-rev"]
    revisiones_probadas = {
        "01_Producto/backend/src/main": "6",
        "01_Producto/db": "6",
        "01_Producto/frontend": "11",
        "01_Producto/backend/src/test": "12",
        "01_Producto/backend/pom.xml": "12",
    }
    if args.revision_probada is not None:
        revisiones_probadas = {ruta: str(args.revision_probada) for ruta in revisiones_probadas}
    for ruta, ref in revisiones_probadas.items():
        diferencias = ejecutar("svn", "diff", "--summarize", f"{fuente}/trunk/{ruta}@{ref}",
                               f"{fuente}/{etiqueta}/{ruta}@{revision}", *svn_opts)
        if diferencias:
            raise RuntimeError(f"La etiqueta difiere de la revisión probada r{ref} en {ruta}.")

    with subprocess.Popen(["svnadmin", "dump", "--quiet", str(repo)], stdout=subprocess.PIPE) as dump:
        with gzip.open(respaldo, "wb", compresslevel=5) as comprimido:
            copyfileobj(dump.stdout, comprimido)
        if dump.wait():
            raise RuntimeError("No se pudo generar el dump.")
    ejecutar("svnadmin", "create", str(restored_repo))
    with subprocess.Popen(["svnadmin", "load", "--quiet", str(restored_repo)], stdin=subprocess.PIPE) as carga:
        with gzip.open(respaldo, "rb") as comprimido:
            copyfileobj(comprimido, carga.stdin)
        carga.stdin.close()
        if carga.wait():
            raise RuntimeError("No se pudo restaurar el dump.")
    restaurada = ejecutar("svnlook", "youngest", str(restored_repo))
    assert revision == restaurada
    origen = verificacion / "origen"
    recuperada = verificacion / "recuperada"
    ejecutar("svn", "export", fuente + "/" + etiqueta, str(origen), *svn_opts)
    ejecutar("svn", "export", restored_repo.as_uri() + "/" + etiqueta, str(recuperada), *svn_opts)
    hashes = huellas(origen)
    assert hashes == huellas(recuperada) and "01_Producto/backend/pom.xml" in hashes
    evidencia = {
        "fecha": datetime.now().astimezone().isoformat(), "version": "1.0.0",
        "etiqueta": etiqueta, "revision_etiqueta": creacion.attrib["revision"],
        "revision_contenido": revision_contenido, "ultima_revision": revision, "revision_restaurada": restaurada,
        "comparacion_fuentes_probadas": revisiones_probadas,
        "archivos_iguales": len(hashes), "resultado": "aprobado",
        "sha256_respaldo": hashlib.sha256(respaldo.read_bytes()).hexdigest(),
        "procedimiento": "svnadmin dump, gzip, svnadmin load, svn export y comparación SHA-256 por archivo",
    }
    nombre_evidencia = "verificacion_respaldo.json" if args.etiqueta == "v1.0.0" else f"verificacion_respaldo-{args.etiqueta}.json"
    (guia / "evidencias" / nombre_evidencia).write_text(
        json.dumps(evidencia, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    print(json.dumps(evidencia, ensure_ascii=False))


if __name__ == "__main__":
    main()
