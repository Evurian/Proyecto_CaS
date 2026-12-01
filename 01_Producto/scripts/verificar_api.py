"""Evidencia HTTP de persistencia y control de stock de Pliego."""
import argparse
import csv
from datetime import datetime
from http.cookiejar import CookieJar
import json
import os
from pathlib import Path
import subprocess
import time
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import HTTPCookieProcessor, ProxyHandler, Request, build_opener


class Cliente:
    def __init__(self, port):
        self.base = f"http://127.0.0.1:{port}/api"
        self.opener = build_opener(ProxyHandler({}), HTTPCookieProcessor(CookieJar()))

    def llamar(self, ruta, cuerpo=None, metodo="GET", esperado=200, csrf=True):
        cabeceras = {"Accept": "application/json"}
        if metodo != "GET" and csrf:
            token = self.llamar("/auth/csrf")
            cabeceras[token["headerName"]] = token["token"]
        if isinstance(cuerpo, dict):
            cabeceras["Content-Type"] = "application/json"
            cuerpo = json.dumps(cuerpo).encode()
        if isinstance(cuerpo, bytes) and ruta == "/auth/login":
            cabeceras["Content-Type"] = "application/x-www-form-urlencoded"
        solicitud = Request(self.base + ruta, headers=cabeceras, method=metodo, data=cuerpo)
        try:
            with self.opener.open(solicitud, timeout=10) as respuesta:
                recibido = respuesta.status
                contenido = respuesta.read()
        except HTTPError as error:
            recibido = error.code
            contenido = error.read()
        assert recibido == esperado, (ruta, recibido, esperado, contenido[:400])
        return json.loads(contenido) if contenido else None

    def login(self, usuario="administrador"):
        predeterminada = "PliegoDemoAdmin2026" if usuario == "administrador" else "PliegoDemoVenta2026"
        variable = "PLIEGO_DEMO_ADMIN" if usuario == "administrador" else "PLIEGO_DEMO_VENDEDOR"
        datos = urlencode({"username": usuario, "password": os.getenv(variable, predeterminada)}).encode()
        self.llamar("/auth/login", datos, "POST", 204)
        return self.llamar("/auth/sesion")

    def crear_producto(self, codigo, stock=10):
        return self.llamar("/admin/productos", {"codigo": codigo, "titulo": "Ejemplar de verificación",
                            "categoria": "Pruebas", "precio": 10, "stockInicial": stock, "stockMinimo": 3}, "POST", 201)

    def esperar(self):
        limite = time.monotonic() + 100
        while time.monotonic() < limite:
            try:
                if self.llamar("/estado")["estado"] == "disponible":
                    self.login()
                    return
            except (ConnectionError, URLError, AssertionError, TimeoutError):
                time.sleep(1)
        raise RuntimeError("El backend no quedó disponible con datos demo.")

    def snapshot(self, id_pedido):
        vendedor = Cliente(self.base.split(":")[2].split("/")[0])
        return {
            "productos": self.llamar("/admin/productos?limite=100"),
            "pedidos": self.llamar("/admin/pedidos?limite=100"),
            "detalle": self.llamar(f"/admin/pedidos/{id_pedido}"),
            "ingresos": self.llamar("/admin/ingresos?limite=100"),
            "administrador": self.llamar("/auth/sesion"),
            "vendedor": vendedor.login("vendedor"),
        }


def guardar(path, datos):
    path.write_text(json.dumps(datos, ensure_ascii=False, indent=2), encoding="utf-8")


def arranque(args, nombre, extra=()):
    logs = args.output / (nombre + ".log")
    jdbc = "jdbc:h2:file:" + (args.output / "db" / "pliego").resolve().as_posix() + ";LOCK_TIMEOUT=10000;WRITE_DELAY=0"
    with logs.open("wb") as log:
        return subprocess.Popen([args.java, "-Xms128m", "-Xmx512m", "-XX:-UsePerfData", "-jar", str(args.jar),
                                 "--spring.profiles.active=demo", f"--server.port={args.port}",
                                 f"--spring.datasource.url={jdbc}", *extra],
                                stdout=log, stderr=subprocess.STDOUT)


def parar(proceso):
    proceso.terminate()
    proceso.wait(timeout=25)


def reinicio(args):
    cliente = Cliente(args.port)
    app = arranque(args, "primero")
    try:
        cliente.esperar()
        producto = cliente.crear_producto("RNF05-FIJO")
        cliente.llamar("/admin/ingresos", {"productoId": producto["id"], "proveedor": "Fixture persistencia",
                       "cantidad": 2, "costoUnitario": 4}, "POST", 201)
        pedido = cliente.llamar("/pedidos", {"items": [{"productoId": producto["id"], "cantidad": 7}]}, "POST", 201)
        cliente.llamar(f"/admin/pedidos/{pedido['id']}/confirmar", None, "POST")
        antes = cliente.snapshot(pedido["id"])
        guardar(args.output / "antes.json", antes)
    finally:
        parar(app)
    reiniciado = arranque(args, "reiniciado")
    try:
        despues_cliente = Cliente(args.port)
        despues_cliente.esperar()
        despues = despues_cliente.snapshot(pedido["id"])
        guardar(args.output / "despues.json", despues)
        assert antes == despues
    finally:
        parar(reiniciado)
    return {"resultado": "aprobado", "grupos_comparados": list(antes), "pedido_confirmado": pedido["id"],
            "comparacion": "Coinciden los datos completos de la muestra antes y después del reinicio del proceso Java y H2."}


def traza(args):
    cliente = Cliente(args.port)
    app = arranque(args, "sql", ("--logging.level.org.hibernate.SQL=DEBUG",))
    try:
        cliente.esperar()
        log = args.output / "sql.log"
        antes = log.stat().st_size
        pedido = cliente.llamar("/pedidos", {"items": [{"productoId": id, "cantidad": 1} for id in (1, 9, 11)]}, "POST", 201)
        with log.open("rb") as archivo:
            archivo.seek(antes)
            sql = archivo.read().decode("utf-8", errors="replace").splitlines()
        relevantes = [linea.split(" : ", 1)[-1] for linea in sql if "org.hibernate.SQL" in linea]
        consultas = [linea for linea in relevantes if " from producto " in linea.lower()]
        assert consultas and pedido["estado"] == "REGISTRADO"
        return {"resultado": "aprobado", "id_pedido": pedido["id"], "lineas": 3, "consultas_producto": len(consultas),
                "sql_registro": relevantes}
    finally:
        parar(app)


def concurrencia(args):
    cliente = Cliente(args.port)
    cliente.esperar()
    codigo = "RNF08-CARGA-" + str(int(time.time()))
    producto = cliente.crear_producto(codigo)
    jtl = args.output / "resultados.jtl"
    comando = [args.jmeter, "-n", "-t", str(args.plan), f"-Jport={args.port}", f"-Jproducto={producto['id']}",
               "-Jusuario=administrador", "-l", str(jtl), "-e", "-o", str(args.output / "html"),
               "-j", str(args.output / "jmeter.log")]
    subprocess.run(comando, check=True)
    with jtl.open(newline="", encoding="utf-8") as log:
        finales = [r for r in csv.DictReader(log) if r["label"] == "RNF-08 Confirmación concurrente"]
    codigos = [r["responseCode"] for r in finales]
    inventario = cliente.llamar("/catalogo?" + urlencode({"q": codigo}))["items"][0]
    assert len(codigos) == 10 and codigos.count("200") == 1 and codigos.count("409") == 9, codigos
    assert all(r["success"] == "true" for r in finales)
    assert inventario["stockFisico"] == 3 and inventario["stockVendible"] == 0
    return {"resultado": "aprobado", "respuestas": codigos, "inventario_final": inventario,
            "stock_inicial": 10, "minimo": 3, "unidades_por_solicitud": 7}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("prueba", choices=("reinicio", "traza", "concurrencia"))
    parser.add_argument("--revision", required=True)
    parser.add_argument("--port", required=True, type=int)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--jar", type=Path)
    parser.add_argument("--java", default="java.exe")
    parser.add_argument("--jmeter")
    parser.add_argument("--plan", type=Path)
    args = parser.parse_args()
    args.output = args.output.resolve()
    args.output.mkdir(parents=True, exist_ok=True)
    evidencia = {"fecha": datetime.now().astimezone().isoformat(), "revision": args.revision, "version": "1.0.0",
                 "prueba": args.prueba, "puerto": args.port}
    prueba = {"reinicio": reinicio, "traza": traza, "concurrencia": concurrencia}[args.prueba]
    try:
        evidencia.update(prueba(args))
    except Exception as error:
        evidencia.update({"resultado": "fallo", "detalle": str(error)})
        raise
    finally:
        guardar(args.output / "verificacion.json", evidencia)
