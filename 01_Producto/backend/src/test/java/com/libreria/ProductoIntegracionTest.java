package com.libreria;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.EstadoPedido;
import com.libreria.model.Pedido;
import com.libreria.model.Rol;
import com.libreria.model.Usuario;
import com.libreria.repository.ProductoRepository;
import com.libreria.repository.PedidoRepository;
import com.libreria.repository.UsuarioRepository;
import com.libreria.service.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:integracion;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000")
@AutoConfigureMockMvc
class ProductoIntegracionTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired ProductoRepository catalogo;
    @Autowired PedidoRepository pedidosGuardados;
    @Autowired ProductoService productos;
    @Autowired PedidoService pedidos;
    @Autowired ReporteService reportes;
    @Autowired PasswordEncoder encoder;
    @Autowired InicioService inicio;
    @Autowired Clock reloj;

    @BeforeEach void prepararUsuarios() {
        if (usuarios.findByUsername("operador").isPresent()) return;
        usuarios.save(new Usuario("operador", encoder.encode("prueba-venta"), "Vendedor", Rol.VENDEDOR));
        usuarios.save(new Usuario("gestor", encoder.encode("prueba-admin"), "Administrador", Rol.ADMINISTRADOR));
    }

    @Test void pi01ProtegeRutasYProcesaLogin() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).param("username", "operador").param("password", "prueba-venta"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/login").with(csrf()).param("username", "operador").param("password", "incorrecta"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/pedidos").with(user("operador").roles("VENDEDOR")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.codigo").value("DENEGADO"));
        mvc.perform(get("/api/admin/pedidos").with(user("gestor").roles("ADMINISTRADOR")))
                .andExpect(status().isOk());
        var hash = usuarios.findByUsername("operador").orElseThrow().getPasswordHash();
        assertThat(hash).startsWith("$2a$").doesNotContain("prueba-venta");
    }

    @Test void pi02ProtegeCsrfValidaDatosYAdmiteLosDosRoles() throws Exception {
        long id = producto(10, 3);
        var contenido = """
                {"items":[{"productoId":%d,"cantidad":1}]}
                """.formatted(id);
        mvc.perform(post("/api/pedidos").with(user("operador").roles("VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(contenido)).andExpect(status().isForbidden());
        mvc.perform(post("/api/pedidos").with(user("operador").roles("VENDEDOR")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/pedidos").with(user("gestor").roles("ADMINISTRADOR")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(contenido))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.registradoPor").value("Administrador"));
        mvc.perform(post("/api/pedidos").with(user("operador").roles("VENDEDOR")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(contenido))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.registradoPor").value("Vendedor"));
    }

    @Test void pi03DosConfirmacionesCompitenSinInvadirReserva() throws Exception {
        long producto = producto(10, 3);
        long uno = registrar(new LineaNueva(producto, 7)).id();
        long dos = registrar(new LineaNueva(producto, 7)).id();
        var inicio = new CountDownLatch(1);
        var hilos = Executors.newFixedThreadPool(2);
        try {
            var a = hilos.submit(() -> confirmar(inicio, uno));
            var b = hilos.submit(() -> confirmar(inicio, dos));
            inicio.countDown();
            assertThat(List.of(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder("CONFIRMADO", "STOCK_INSUFICIENTE");
            assertThat(fisico(producto)).isEqualTo(3);
            assertThat(List.of(pedidos.consultar(uno).estado(), pedidos.consultar(dos).estado()))
                    .containsExactlyInAnyOrder(EstadoPedido.CONFIRMADO, EstadoPedido.REGISTRADO);
        } finally {
            hilos.shutdownNow();
        }
    }

    @Test void pi04RollbackCompletoAlFallarSegundaLinea() {
        long primero = producto(10, 3);
        long segundo = producto(10, 3);
        var pedido = registrar(new LineaNueva(primero, 2), new LineaNueva(segundo, 7));
        var rival = registrar(new LineaNueva(segundo, 7));
        pedidos.cambiar(rival.id(), EstadoPedido.CONFIRMADO, null, "gestor");
        assertThatThrownBy(() -> pedidos.cambiar(pedido.id(), EstadoPedido.CONFIRMADO, null, "gestor"))
                .isInstanceOf(ReglaNegocio.class);
        assertThat(fisico(primero)).isEqualTo(10);
        assertThat(fisico(segundo)).isEqualTo(3);
        assertThat(pedidos.consultar(pedido.id()).estado()).isEqualTo(EstadoPedido.REGISTRADO);
    }

    @Test void pi05RestituyeUnaVezYEntregaSinMovimientoAdicional() {
        long producto = producto(10, 3);
        long pedido = registrar(new LineaNueva(producto, 2)).id();
        pedidos.cambiar(pedido, EstadoPedido.CONFIRMADO, null, "gestor");
        assertThat(pedidos.consultar(pedido).fechaConfirmacion()).isNotNull();
        assertThatThrownBy(() -> pedidos.cambiar(pedido, EstadoPedido.CONFIRMADO, null, "gestor")).isInstanceOf(ReglaNegocio.class);
        assertThat(fisico(producto)).isEqualTo(8);
        pedidos.cambiar(pedido, EstadoPedido.ANULADO, null, "gestor");
        assertThatThrownBy(() -> pedidos.cambiar(pedido, EstadoPedido.ANULADO, null, "gestor")).isInstanceOf(ReglaNegocio.class);
        assertThat(fisico(producto)).isEqualTo(10);
        long otro = registrar(new LineaNueva(producto, 2)).id();
        pedidos.cambiar(otro, EstadoPedido.CONFIRMADO, null, "gestor");
        pedidos.cambiar(otro, EstadoPedido.ENTREGADO, null, "gestor");
        assertThat(fisico(producto)).isEqualTo(8);
    }

    @Test void pi06ConsultaConImporteHistoricoYFiltraProducto() {
        long p = producto(10, 3);
        long q = producto(10, 3);
        long id = registrar(new LineaNueva(p, 2), new LineaNueva(q, 1)).id();
        pedidos.cambiar(id, EstadoPedido.CONFIRMADO, null, "gestor");
        var original = catalogo.findById(p).orElseThrow();
        productos.editar(p, new EditarProducto(original.getCodigo(), "Nombre editado", null, null,
                "Escolar", BigDecimal.ONE, 3));
        var fecha = pedidos.consultar(id).fechaRegistro().toLocalDate();
        var reporte = reportes.generar(fecha, fecha, p, EstadoPedido.CONFIRMADO);
        assertThat(reporte.totalVendido()).isEqualByComparingTo("20.00");
        assertThat(reporte.unidadesVendidas()).isEqualTo(2);
        assertThat(reporte.pedidosDeVenta()).isEqualTo(1);
        assertThat(reportes.generar(fecha.minusDays(1), fecha.minusDays(1), p, null).totalVendido()).isZero();
        assertThatThrownBy(() -> reportes.generar(fecha, fecha.minusDays(1), p, null)).isInstanceOf(ReglaNegocio.class);
    }

    @Test void pi07BajaLogicaConservaPedidoPendiente() {
        long p = producto(10, 3);
        var pedido = registrar(new LineaNueva(p, 2));
        productos.darDeBaja(p);
        assertThatThrownBy(() -> registrar(new LineaNueva(p, 1))).isInstanceOf(ReglaNegocio.class);
        pedidos.cambiar(pedido.id(), EstadoPedido.CONFIRMADO, null, "gestor");
        assertThat(pedidos.consultar(pedido.id()).items()).hasSize(1);
    }

    @Test void pi08InicioRespetaLaCuentaYElPeriodo() throws Exception {
        var vendedor = usuarios.save(new Usuario("inicio.vendedor", encoder.encode("prueba-inicio"), "Vendedor Inicio", Rol.VENDEDOR));
        long p = producto(10, 3);
        var propio = pedidos.registrar(new PedidoNuevo(List.of(new LineaNueva(p, 2))), vendedor.getUsername());
        registrar(new LineaNueva(p, 1));
        pedidosGuardados.save(new Pedido(vendedor, LocalDateTime.now(reloj).minusDays(10)));

        mvc.perform(get("/api/inicio")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/inicio").param("dias", "31").with(user(vendedor.getUsername()).roles("VENDEDOR")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/inicio").with(user(vendedor.getUsername()).roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actividad.length()").value(7))
                .andExpect(jsonPath("$.porEstado.REGISTRADO").value(1))
                .andExpect(jsonPath("$.recientes.length()").value(1))
                .andExpect(jsonPath("$.recientes[0].id").value(propio.id().intValue()))
                .andExpect(jsonPath("$.administracion").doesNotExist());
        mvc.perform(get("/api/inicio").param("dias", "14").with(user(vendedor.getUsername()).roles("VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actividad.length()").value(14))
                .andExpect(jsonPath("$.porEstado.REGISTRADO").value(2));
    }

    @Test void pi09InicioAdminCuadraConReportesYDetectaStockMinimo() throws Exception {
        long p = producto(5, 3);
        var propio = registrar(new LineaNueva(p, 2));
        pedidos.cambiar(propio.id(), EstadoPedido.CONFIRMADO, null, "gestor");
        var fecha = propio.fechaRegistro().toLocalDate();
        var dashboard = inicio.resumir(1, "gestor", true);
        var reporte = reportes.generar(fecha, fecha, null, null);
        assertThat(dashboard.actividad()).hasSize(1);
        assertThat(dashboard.porEstado()).isEqualTo(reporte.porEstado());
        assertThat(dashboard.administracion().totalVendido()).isEqualByComparingTo(reporte.totalVendido());
        assertThat(dashboard.administracion().totalAlertas()).isEqualTo(reporte.bajoMinimo().size());
        mvc.perform(get("/api/inicio").with(user("gestor").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.administracion.totalAlertas").isNumber());
    }

    private long producto(int stock, int minimo) {
        return productos.crear(new NuevoProducto(UUID.randomUUID().toString().substring(0, 19), "Libro de prueba",
                null, null, "Escolar", BigDecimal.TEN, stock, minimo)).id();
    }

    private int fisico(long id) {
        return catalogo.findById(id).orElseThrow().getStockFisico();
    }

    private PedidoVista registrar(LineaNueva... renglones) {
        return pedidos.registrar(new PedidoNuevo(List.of(renglones)), "operador");
    }

    private String confirmar(CountDownLatch barrera, long id) throws InterruptedException {
        barrera.await();
        try {
            return pedidos.cambiar(id, EstadoPedido.CONFIRMADO, null, "gestor").estado().name();
        } catch (ReglaNegocio error) {
            return error.codigo();
        }
    }
}
