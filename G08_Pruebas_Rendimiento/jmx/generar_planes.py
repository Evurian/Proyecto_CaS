"""Genera planes HTTP nativos de JMeter para Pliego."""
from pathlib import Path
from xml.etree import ElementTree as E

PERFILES = {
    "smoke": [(2, 2, 0, 20)],
    "carga": [(10, 30, 0, 300)],
    "estres": [(10, 1, 0, 540), (15, 1, 180, 360), (25, 1, 360, 180)],
    "pico": [(10, 1, 0, 300), (40, 1, 60, 120)],
    "estabilidad": [(10, 30, 0, 900)],
    "ers": [(10, 30, 0, 600)],
}


def propiedad(item, tipo, nombre, valor):
    E.SubElement(item, tipo, name=nombre).text = str(valor)


def componente(arbol, tipo, gui, nombre):
    item = E.SubElement(arbol, tipo, guiclass=gui, testclass=tipo, testname=nombre, enabled="true")
    return item, E.SubElement(arbol, "hashTree")


def peticion(arbol, nombre, ruta, cuerpo=None, mime="application/json", pausa=False):
    item, sub = componente(arbol, "HTTPSamplerProxy", "HttpTestSampleGui", nombre)
    partes = dict(domain="${__P(host,127.0.0.1)}", port="${__P(port,18080)}", protocol="http",
                  path=ruta, method="GET" if cuerpo is None else "POST", connect_timeout=5000, response_timeout=10000)
    for clave, valor in partes.items():
        propiedad(item, "stringProp", "HTTPSampler." + clave, valor)
    propiedad(item, "boolProp", "HTTPSampler.use_keepalive", "true")
    propiedad(item, "boolProp", "HTTPSampler.postBodyRaw", "true" if cuerpo else "false")
    argumentos = E.SubElement(item, "elementProp", name="HTTPsampler.Arguments", elementType="Arguments")
    lista = E.SubElement(argumentos, "collectionProp", name="Arguments.arguments")
    if cuerpo:
        argumento = E.SubElement(lista, "elementProp", name="", elementType="HTTPArgument")
        propiedad(argumento, "boolProp", "HTTPArgument.always_encode", "false")
        propiedad(argumento, "stringProp", "Argument.value", cuerpo)
        propiedad(argumento, "stringProp", "Argument.metadata", "=")
        cabecera, _ = componente(sub, "HeaderManager", "HeaderPanel", "Cabeceras HTTP")
        headers = E.SubElement(cabecera, "collectionProp", name="HeaderManager.headers")
        for clave, valor in (("Content-Type", mime), ("X-CSRF-TOKEN", "${csrf}")):
            entrada = E.SubElement(headers, "elementProp", name="", elementType="Header")
            propiedad(entrada, "stringProp", "Header.name", clave)
            propiedad(entrada, "stringProp", "Header.value", valor)
    if pausa:
        temporizador, _ = componente(sub, "ConstantTimer", "ConstantTimerGui", "Pausa del operador")
        propiedad(temporizador, "stringProp", "ConstantTimer.delay", "${__P(pausa,1000)}")
    return sub


def asercion(arbol, condicion, mensaje):
    item, _ = componente(arbol, "JSR223Assertion", "TestBeanGUI", "Validar respuesta")
    propiedad(item, "stringProp", "scriptLanguage", "groovy")
    propiedad(item, "stringProp", "cacheKey", "true")
    propiedad(item, "stringProp", "script", condicion + "\nAssertionResult.setFailureMessage('" + mensaje + "')")


def csrf(arbol, nombre):
    asercion(peticion(arbol, nombre, "/api/auth/csrf"), """
def token = new groovy.json.JsonSlurper().parseText(prev.responseDataAsString).token
AssertionResult.setFailure(prev.responseCode != '200' || !token)
if (token) vars.put('csrf', token)
""", "CSRF debe retornar un token")


def grupo(arbol, usuarios, rampa, demora, duracion, rol="vendedor"):
    thread, sub = componente(arbol, "ThreadGroup", "ThreadGroupGui", f"{usuarios} usuarios desde {demora}s")
    for clave, valor in dict(on_sample_error="continue", num_threads=usuarios, ramp_time=rampa,
                             delay=demora, duration=duracion).items():
        propiedad(thread, "stringProp", "ThreadGroup." + clave, valor)
    propiedad(thread, "boolProp", "ThreadGroup.scheduler", "true")
    loop = E.SubElement(thread, "elementProp", name="ThreadGroup.main_controller",
                        elementType="LoopController", guiclass="LoopControlPanel", testclass="LoopController")
    propiedad(loop, "stringProp", "LoopController.loops", "-1")
    cookie, _ = componente(sub, "CookieManager", "CookiePanel", "Sesión HTTP por usuario virtual")
    propiedad(cookie, "boolProp", "CookieManager.clearEachIteration", "false")
    E.SubElement(cookie, "collectionProp", name="CookieManager.cookies")
    _, una_vez = componente(sub, "OnceOnlyController", "OnceOnlyControllerGui", "Autenticación")
    csrf(una_vez, "Preparar sesión")
    clave = "PliegoDemoAdmin2026" if rol == "administrador" else "PliegoDemoVenta2026"
    formulario = "username=${__P(usuario," + rol + ")}&password=${__P(clave," + clave + ")}"
    login = peticion(una_vez, "Iniciar sesión", "/api/auth/login", formulario,
                     "application/x-www-form-urlencoded")
    asercion(login, "AssertionResult.setFailure(prev.responseCode != '204')", "Debe iniciar sesión")
    csrf(una_vez, "Renovar CSRF")
    catalogo = peticion(sub, "RF-04 Consultar catálogo", "/api/catalogo?q=cien&limite=12", pausa=True)
    asercion(catalogo, """
def body = new groovy.json.JsonSlurper().parseText(prev.responseDataAsString)
AssertionResult.setFailure(prev.responseCode != '200' || !body.items?.any { it.codigo == 'LIB-001' && it.stockVendible > 0 })
""", "Se espera el primer libro con disponibilidad")
    pedido = peticion(sub, "RF-05 Registrar pedido", "/api/pedidos",
                      '{"items":[{"productoId":1,"cantidad":1},{"productoId":9,"cantidad":2},{"productoId":11,"cantidad":1}]}',
                      pausa=True)
    asercion(pedido, """
def body = new groovy.json.JsonSlurper().parseText(prev.responseDataAsString)
AssertionResult.setFailure(prev.responseCode != '201' || body.estado != 'REGISTRADO' || body.total != 94.00 || body.items?.size() != 3)
""", "Se esperan tres líneas por S/ 94 en estado registrado")


def concurrencia():
    raiz = E.Element("jmeterTestPlan", version="1.2", properties="5.0", jmeter="5.6.3")
    _, grupos = componente(E.SubElement(raiz, "hashTree"), "TestPlan", "TestPlanGui", "RNF-08 · Reserva concurrente")
    grupo(grupos, 10, 1, 0, 60, rol="administrador")
    thread, ops = grupos[0], grupos[1]
    thread.find("./stringProp[@name='ThreadGroup.on_sample_error']").text = "stopthread"
    thread.find(".//stringProp[@name='LoopController.loops']").text = "1"
    for item in list(ops)[4:]:
        ops.remove(item)
    preparar = peticion(ops, "RNF-08 Registrar solicitud", "/api/pedidos",
                        '{"items":[{"productoId":${__P(producto,0)},"cantidad":7}]}')
    asercion(preparar, """
def body = new groovy.json.JsonSlurper().parseText(prev.responseDataAsString)
AssertionResult.setFailure(prev.responseCode != '201' || !body.id)
if (body.id) vars.put('pedido', body.id.toString())
""", "Las diez solicitudes deben quedar registradas")
    confirmar = peticion(ops, "RNF-08 Confirmación concurrente", "/api/admin/pedidos/${pedido}/confirmar", "{}")
    barrera, _ = componente(confirmar, "SyncTimer", "TestBeanGUI", "Sincronizar las diez confirmaciones")
    propiedad(barrera, "intProp", "groupSize", 10)
    propiedad(barrera, "longProp", "timeoutInMs", 20000)
    asercion(confirmar, """
def body = new groovy.json.JsonSlurper().parseText(prev.responseDataAsString)
def valido = (prev.responseCode == '200' && body.estado == 'CONFIRMADO') ||
             (prev.responseCode == '409' && body.codigo == 'STOCK_INSUFICIENTE')
prev.setSuccessful(valido)
AssertionResult.setFailure(!valido)
""", "Se admite confirmación o conflicto de stock según el resultado de la carrera")
    E.indent(raiz)
    E.ElementTree(raiz).write(Path(__file__).with_name("concurrencia.jmx"), encoding="UTF-8", xml_declaration=True)


if __name__ == "__main__":
    for nombre, perfil in PERFILES.items():
        raiz = E.Element("jmeterTestPlan", version="1.2", properties="5.0", jmeter="5.6.3")
        _, grupos = componente(E.SubElement(raiz, "hashTree"), "TestPlan", "TestPlanGui", "Pliego · " + nombre)
        for escalon in perfil:
            grupo(grupos, *escalon)
        E.indent(raiz)
        E.ElementTree(raiz).write(Path(__file__).with_name(nombre + ".jmx"), encoding="UTF-8", xml_declaration=True)
    concurrencia()
