"""Regresión de Pliego ejecutada contra Next.js integrado con Spring Boot."""
from datetime import datetime
import json
import os
from pathlib import Path
import re
from time import perf_counter
import unittest
import uuid

import selenium
from selenium import webdriver
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait

BASE = os.getenv("PLIEGO_WEB_TEST_URL", "http://127.0.0.1:3000")
REVISION = os.getenv("PLIEGO_TEST_REVISION", "local")
DESTINO = Path(os.getenv("PLIEGO_TEST_OUTPUT", str(Path(__file__).resolve().parents[1] / "reportes_y_capturas" / REVISION)))
CUENTAS = {
    "administrador": os.getenv("PLIEGO_DEMO_ADMIN", "PliegoDemoAdmin2026"),
    "vendedor": os.getenv("PLIEGO_DEMO_VENDEDOR", "PliegoDemoVenta2026"),
}


class PliegoWeb(unittest.TestCase):
    navegador = None

    @classmethod
    def setUpClass(cls):
        DESTINO.mkdir(parents=True, exist_ok=True)
        opciones = Options()
        opciones.add_argument("--headless=new")
        opciones.add_argument("--window-size=1440,1000")
        opciones.add_argument("--disable-background-networking")
        if chrome := os.getenv("CHROME_BINARY"):
            opciones.binary_location = chrome
        driver = os.getenv("CHROME_DRIVER")
        cls.navegador = webdriver.Chrome(options=opciones, service=Service(executable_path=driver) if driver else Service())
        cls.espera = WebDriverWait(cls.navegador, 12)

    @classmethod
    def tearDownClass(cls):
        if cls.navegador:
            cls.navegador.quit()

    def setUp(self):
        self.navegador.get(BASE + "/login")
        self.navegador.delete_all_cookies()
        self.navegador.get(BASE + "/login")
        self.visible(By.NAME, "username")

    def visible(self, by, valor):
        return self.espera.until(EC.visibility_of_element_located((by, valor)))

    def selector(self, id):
        return '[data-testid="' + id + '"]'

    def click(self, id):
        self.espera.until(EC.element_to_be_clickable((By.CSS_SELECTOR, self.selector(id)))).click()

    def ruta(self, trayectoria, titulo):
        self.navegador.get(BASE + trayectoria)
        self.espera.until(lambda n: self.visible(By.TAG_NAME, "h1").text == titulo)

    def texto(self, selector, esperado):
        return self.espera.until(EC.text_to_be_present_in_element((By.CSS_SELECTOR, selector), esperado))

    def entrar(self, rol, clave=None):
        self.visible(By.NAME, "username").send_keys(rol)
        self.visible(By.NAME, "password").send_keys(clave if clave is not None else CUENTAS[rol])
        self.click("iniciar-sesion")
        if clave is None:
            self.texto("h1", "Inicio")

    def captura(self, nombre):
        self.navegador.save_screenshot(str(DESTINO / (nombre + ".png")))

    def pedido_valido(self):
        self.ruta("/pedidos/nuevo", "Nuevo pedido")
        for codigo in ("LIB-001", "PAP-001", "PAP-003"):
            self.click("agregar-" + codigo)
        self.click("guardar-pedido")
        self.texto(".notice.exito", "registrado")
        aviso = self.visible(By.CSS_SELECTOR, ".notice.exito").text
        id_pedido = int(re.search(r"#(\d+)", aviso).group(1))
        self.assertGreater(id_pedido, 0)
        return id_pedido

    def test_pw01_acceso_correcto(self):
        self.captura("v01-acceso")
        self.entrar("administrador")
        self.texto(".inicio-metricas", "Total vendido")
        self.assertTrue(self.navegador.current_url.endswith("/inicio"))
        self.captura("v08-inicio")
        self.ruta("/admin/pedidos", "Pedidos")
        self.texto("tbody", "Mateo Quiroz")
        self.captura("v04-pedidos")

    def test_pw02_credenciales_invalidas(self):
        self.entrar("vendedor", "entrada-invalida")
        self.texto('[role="alert"]', "no son correctos")
        self.assertTrue(self.navegador.current_url.endswith("/login"))

    def test_pw03_restriccion_de_rol_en_api_y_ui(self):
        self.entrar("vendedor")
        estado = self.navegador.execute_async_script("""
          const done = arguments[0];
          fetch('/api/admin/pedidos').then(r => done(r.status)).catch(() => done(-1));
        """)
        self.assertEqual(estado, 403)
        self.ruta("/admin/pedidos", "Acceso restringido")

    def test_pw04_registro_valido(self):
        self.entrar("vendedor")
        inicio = perf_counter()
        self.pedido_valido()
        segundos = round(perf_counter() - inicio, 3)
        (DESTINO / "ensayo_automatizado_rnf04.json").write_text(json.dumps({
            "pasos": 5, "tiempo_automatizado_segundos": segundos, "revision": REVISION,
            "acciones": ["abrir Nuevo pedido", "agregar LIB-001", "agregar PAP-001",
                         "agregar PAP-003", "Registrar pedido"],
            "alcance": "Tiempo del controlador Selenium. El ensayo con un vendedor nuevo es independiente."
        }, ensure_ascii=False, indent=2), encoding="utf-8")
        self.captura("v03-pedido")

    def test_pw05_importe_cero_en_ingreso_y_pedido_vacio(self):
        self.entrar("administrador")
        self.ruta("/pedidos/nuevo", "Nuevo pedido")
        self.assertFalse(self.visible(By.CSS_SELECTOR, self.selector("guardar-pedido")).is_enabled())
        self.ruta("/admin/reposicion", "Reposición")
        cantidad = self.visible(By.NAME, "cantidad")
        cantidad.send_keys("1")
        costo = self.visible(By.NAME, "costo")
        costo.send_keys("0")
        self.assertFalse(self.navegador.execute_script("return arguments[0].checkValidity()", costo))

    def test_pw06_consulta_catalogo(self):
        self.entrar("vendedor")
        self.ruta("/catalogo", "Catálogo")
        self.visible(By.CSS_SELECTOR, self.selector("buscar")).send_keys("cien")
        self.texto("tbody", "Cien años de soledad")
        self.espera.until(lambda n: len(n.find_elements(By.CSS_SELECTOR, "tbody tr")) == 1)
        self.texto("tbody", "LIB-001")
        self.captura("v02-catalogo")

    def test_pw07_confirmacion_y_entrega(self):
        self.entrar("administrador")
        pedido = self.pedido_valido()
        self.ruta("/admin/pedidos", "Pedidos")
        self.click(f"pedido-{pedido}")
        self.click("accion-confirmar")
        self.click("aplicar-accion")
        self.click("accion-entregar")
        self.click("aplicar-accion")
        self.texto("dialog .tag", "Entregado")

    def test_pw08_cierre_de_sesion(self):
        self.entrar("vendedor")
        self.click("cerrar-sesion")
        self.texto("h1", "Iniciar sesión")
        self.assertEqual(self.navegador.execute_async_script("""
            const done = arguments[0]; fetch('/api/auth/sesion').then(r => done(r.status));
        """), 401)

    def test_pw09_reposicion_auditable(self):
        self.entrar("administrador")
        self.ruta("/admin/reposicion", "Reposición")
        opciones = Select(self.visible(By.NAME, "producto"))
        self.espera.until(lambda n: any("PAP-005" in o.text for o in opciones.options))
        item = next(o for o in opciones.options if "PAP-005" in o.text)
        opciones.select_by_value(item.get_attribute("value"))
        proveedor = "Proveedor Selenium " + uuid.uuid4().hex[:8]
        self.visible(By.NAME, "proveedor").send_keys(proveedor)
        self.visible(By.NAME, "cantidad").send_keys("1")
        self.visible(By.NAME, "costo").send_keys("3.25")
        self.click("registrar-ingreso")
        self.texto(".notice.exito", "Ingreso registrado")
        self.texto("tbody", proveedor)
        self.captura("v06-reposicion")

    def test_pw10_productos_y_reporte(self):
        self.entrar("administrador")
        self.ruta("/admin/productos", "Productos")
        self.texto("tbody", "Cien años de soledad")
        self.captura("v05-productos")
        self.ruta("/admin/reportes", "Reportes")
        self.texto(".stat-copy", "Total vendido")
        self.captura("v07-reportes")

    def test_pw11_vista_estrecha(self):
        self.entrar("administrador")
        self.navegador.execute_cdp_cmd("Emulation.setDeviceMetricsOverride", {
            "width": 390, "height": 844, "deviceScaleFactor": 1, "mobile": True
        })
        try:
            self.ruta("/admin/pedidos", "Pedidos")
            self.texto("tbody", "Registrado")
            ancho = self.navegador.execute_script("return document.documentElement.scrollWidth <= window.innerWidth")
            self.assertTrue(ancho)
            self.captura("v04-pedidos-movil")
        finally:
            self.navegador.execute_cdp_cmd("Emulation.clearDeviceMetricsOverride", {})

    def test_pw12_inicio_filtra_y_permite_explorar_con_teclado(self):
        self.entrar("vendedor")
        self.texto(".inicio-metricas", "Mis pedidos")
        self.assertEqual(self.navegador.find_elements(By.ID, "inicio-alertas-titulo"), [])
        self.captura("v08-inicio-vendedor")
        self.navegador.execute_cdp_cmd("Emulation.setDeviceMetricsOverride", {
            "width": 390, "height": 844, "deviceScaleFactor": 1, "mobile": True
        })
        try:
            dia = self.visible(By.CSS_SELECTOR, '.inicio-barra[aria-pressed="true"]')
            valor_anterior = dia.get_attribute("aria-label")
            dia.send_keys(Keys.HOME)
            self.espera.until(lambda n: n.find_element(By.CSS_SELECTOR, '.inicio-barra[aria-pressed="true"]').get_attribute("aria-label") != valor_anterior)
            periodo = self.navegador.find_element(By.XPATH, '//button[normalize-space()="30 días"]')
            periodo.click()
            self.espera.until(lambda n: len(n.find_elements(By.CSS_SELECTOR, ".inicio-barra")) == 30)
            self.assertEqual(periodo.get_attribute("aria-pressed"), "true")
            self.assertTrue(self.navegador.execute_script("return document.documentElement.scrollWidth <= window.innerWidth"))
            self.captura("v08-inicio-movil")
        finally:
            self.navegador.execute_cdp_cmd("Emulation.clearDeviceMetricsOverride", {})


class Resultado(unittest.TextTestResult):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.casos = []
        self.versiones = {}

    def startTest(self, prueba):
        super().startTest(prueba)
        self.inicio = perf_counter()

    def guardar(self, prueba, estado, detalle=None):
        self.casos.append({"caso": prueba.id(), "estado": estado,
                           "tiempo_s": round(perf_counter() - self.inicio, 3), "detalle": detalle})
        if isinstance(prueba, PliegoWeb) and prueba.navegador:
            datos = prueba.navegador.capabilities
            self.versiones = {"chrome": datos.get("browserVersion"),
                              "chromedriver": datos.get("chrome", {}).get("chromedriverVersion"),
                              "selenium": selenium.__version__}
            if estado != "aprobado":
                try:
                    prueba.captura("fallo-" + prueba._testMethodName)
                except Exception as error:
                    self.casos[-1]["captura_error"] = str(error)

    def addSuccess(self, test):
        super().addSuccess(test)
        self.guardar(test, "aprobado")

    def addFailure(self, test, err):
        super().addFailure(test, err)
        self.guardar(test, "fallo", self.failures[-1][1])

    def addError(self, test, err):
        super().addError(test, err)
        self.guardar(test, "error", self.errors[-1][1])


if __name__ == "__main__":
    DESTINO.mkdir(parents=True, exist_ok=True)
    suite = unittest.defaultTestLoader.loadTestsFromTestCase(PliegoWeb)
    salida = unittest.TextTestRunner(verbosity=2, resultclass=Resultado).run(suite)
    (DESTINO / "resultados.json").write_text(json.dumps({
        "inicio_evidencia": datetime.now().astimezone().isoformat(),
        "version": "1.0.0", "revision": REVISION, "base": BASE,
        "versiones": salida.versiones, "casos": salida.casos,
    }, ensure_ascii=False, indent=2), encoding="utf-8")
    raise SystemExit(0 if salida.wasSuccessful() else 1)
