package com.libreria.config;

import com.libreria.dto.ApiModel.IngresoNuevo;
import com.libreria.dto.ApiModel.LineaNueva;
import com.libreria.dto.ApiModel.PedidoNuevo;
import com.libreria.model.EstadoPedido;
import com.libreria.model.Pedido;
import com.libreria.model.Producto;
import com.libreria.model.Rol;
import com.libreria.model.Usuario;
import com.libreria.repository.PedidoRepository;
import com.libreria.repository.ProductoRepository;
import com.libreria.repository.UsuarioRepository;
import com.libreria.service.InventarioService;
import com.libreria.service.PedidoService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DatosDemo implements ApplicationRunner {
    private static final String LOTE_AMPLIADO = "catalogo-pedidos-ingresos-v2";
    private static final List<ArticuloDemo> ARTICULOS = List.of(
            new ArticuloDemo("Cartulina blanca A3", "Papelería", "2.40"),
            new ArticuloDemo("Block cuadriculado A5", "Papelería", "7.80"),
            new ArticuloDemo("Separadores de colores A4", "Organización", "5.60"),
            new ArticuloDemo("Archivador de palanca A4", "Organización", "14.90"),
            new ArticuloDemo("Folder manila oficio", "Organización", "1.60"),
            new ArticuloDemo("Libreta de bolsillo punteada", "Papelería", "8.90"),
            new ArticuloDemo("Marcador permanente negro", "Escritura", "4.70"),
            new ArticuloDemo("Marcador borrable azul", "Escritura", "5.20"),
            new ArticuloDemo("Portaminas 0.7 mm", "Escritura", "6.80"),
            new ArticuloDemo("Minas HB 0.7 mm", "Escritura", "2.90"),
            new ArticuloDemo("Goma blanca escolar", "Escolar", "1.80"),
            new ArticuloDemo("Tajador metálico doble", "Escolar", "3.20"),
            new ArticuloDemo("Compás escolar", "Escolar", "9.80"),
            new ArticuloDemo("Escuadras de 45 y 60 grados", "Escolar", "7.40"),
            new ArticuloDemo("Tijera escolar de punta redonda", "Escolar", "5.50"),
            new ArticuloDemo("Pegamento en barra 21 g", "Manualidades", "4.60"),
            new ArticuloDemo("Cinta de papel 24 mm", "Manualidades", "6.30"),
            new ArticuloDemo("Tempera escolar de seis colores", "Manualidades", "13.50"),
            new ArticuloDemo("Set de pinceles escolares", "Manualidades", "9.90"),
            new ArticuloDemo("Papel kraft para envolver", "Papelería", "3.50"),
            new ArticuloDemo("Etiquetas adhesivas blancas", "Organización", "4.20"),
            new ArticuloDemo("Grapadora compacta", "Oficina", "18.90"),
            new ArticuloDemo("Grapas 26/6, caja", "Oficina", "3.40"),
            new ArticuloDemo("Clips metálicos, caja", "Oficina", "3.80"));

    private record ArticuloDemo(String titulo, String categoria, String precio) {}

    private final UsuarioRepository usuarios;
    private final ProductoRepository catalogo;
    private final PedidoRepository registros;
    private final PedidoService pedidos;
    private final InventarioService inventario;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;
    private final Clock reloj;
    private final String claveAdmin;
    private final String claveVendedor;

    public DatosDemo(UsuarioRepository usuarios, ProductoRepository catalogo, PedidoRepository registros,
                     PedidoService pedidos, InventarioService inventario, PasswordEncoder encoder, JdbcTemplate jdbc, Clock reloj,
                     @Value("${PLIEGO_DEMO_ADMIN:PliegoDemoAdmin2026}") String claveAdmin,
                     @Value("${PLIEGO_DEMO_VENDEDOR:PliegoDemoVenta2026}") String claveVendedor) {
        this.usuarios = usuarios;
        this.catalogo = catalogo;
        this.registros = registros;
        this.pedidos = pedidos;
        this.inventario = inventario;
        this.encoder = encoder;
        this.jdbc = jdbc;
        this.reloj = reloj;
        this.claveAdmin = claveAdmin;
        this.claveVendedor = claveVendedor;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        cuenta("administrador", claveAdmin, "Clara Medina", Rol.ADMINISTRADOR);
        cuenta("vendedor", claveVendedor, "Mateo Quiroz", Rol.VENDEDOR);
        if (catalogo.count() == 0) cargarBase();
        ampliarDemo();
    }

    private void cargarBase() {
        var productos = List.of(
                libro("LIB-001", "Cien años de soledad", "Gabriel García Márquez", "Debolsillo", "Literatura", "65.00", 28, 5),
                libro("LIB-002", "La ciudad y los perros", "Mario Vargas Llosa", "Alfaguara", "Literatura", "56.00", 15, 4),
                libro("LIB-003", "Tradiciones peruanas", "Ricardo Palma", "Peisa", "Literatura", "42.00", 18, 4),
                libro("LIB-004", "El principito", "Antoine de Saint-Exupéry", "Salamandra", "Infantil", "34.90", 20, 5),
                libro("LIB-005", "Paco Yunque", "César Vallejo", "Peisa", "Infantil", "26.00", 5, 5),
                libro("LIB-006", "Los ríos profundos", "José María Arguedas", "Horizonte", "Literatura", "45.00", 9, 3),
                libro("LIB-007", "El caballero Carmelo", "Abraham Valdelomar", "Peisa", "Infantil", "23.50", 14, 3),
                libro("LIB-008", "Atlas escolar del Perú", null, "Océano", "Escolar", "37.90", 3, 4),
                libro("PAP-001", "Cuaderno cuadriculado A4", null, null, "Papelería", "12.50", 62, 12),
                libro("PAP-002", "Cuaderno rayado A5", null, null, "Papelería", "9.90", 46, 8),
                libro("PAP-003", "Bolígrafo de gel negro", null, null, "Escritura", "4.00", 72, 15),
                libro("PAP-004", "Lápiz grafito HB", null, null, "Escritura", "1.80", 95, 20),
                libro("PAP-005", "Resaltador amarillo", null, null, "Escritura", "5.20", 8, 10),
                libro("PAP-006", "Papel bond A4, 500 hojas", null, null, "Papelería", "26.90", 17, 5),
                libro("PAP-007", "Regla transparente 30 cm", null, null, "Escolar", "3.50", 5, 5),
                libro("PAP-008", "Notas adhesivas 76 × 76", null, null, "Papelería", "6.90", 27, 8)
        );
        Map<String, Long> ids = catalogo.saveAll(productos).stream()
                .collect(Collectors.toMap(Producto::getCodigo, Producto::getId));
        inventario.reponer(new IngresoNuevo(ids.get("PAP-001"), "Distribuidora del Sur", 12, new BigDecimal("7.20")), "administrador");
        inventario.reponer(new IngresoNuevo(ids.get("LIB-004"), "Editorial Viento Sur", 8, new BigDecimal("21.10")), "administrador");
        if (registros.count() > 0) return;
        pedido(ids, "LIB-001", "PAP-003", EstadoPedido.ENTREGADO);
        pedido(ids, "LIB-004", "PAP-001", EstadoPedido.CONFIRMADO);
        pedido(ids, "LIB-006", "PAP-002", EstadoPedido.REGISTRADO);
        pedido(ids, "LIB-003", "PAP-003", EstadoPedido.REGISTRADO);
        pedido(ids, "LIB-002", "PAP-004", EstadoPedido.RECHAZADO);
        pedido(ids, "LIB-007", "PAP-008", EstadoPedido.ANULADO);
    }

    private void cuenta(String username, String clave, String nombre, Rol rol) {
        if (usuarios.findByUsername(username).isEmpty()) usuarios.save(new Usuario(username, encoder.encode(clave), nombre, rol));
    }

    private void pedido(Map<String, Long> ids, String libro, String util, EstadoPedido destino) {
        long id = pedidos.registrar(new PedidoNuevo(List.of(new LineaNueva(ids.get(libro), 1),
                new LineaNueva(ids.get(util), 2))), "vendedor").id();
        avanzarPedido(id, destino);
    }

    private void ampliarDemo() {
        if (jdbc.queryForObject("select count(*) from demo_lote where codigo = ?", Long.class, LOTE_AMPLIADO) > 0) return;
        jdbc.update("insert into demo_lote (codigo) values (?)", LOTE_AMPLIADO);
        var proveedores = List.of("Papeles del Misti (demo)", "Suministros Cayma (demo)",
                "Distribuciones Colca (demo)", "Útiles del Sur (demo)");
        var destinos = List.of(EstadoPedido.ENTREGADO, EstadoPedido.CONFIRMADO, EstadoPedido.REGISTRADO,
                EstadoPedido.RECHAZADO, EstadoPedido.ANULADO, EstadoPedido.ENTREGADO);
        var productos = new ArrayList<Producto>();
        for (int i = 0; i < ARTICULOS.size(); i++) {
            var articulo = ARTICULOS.get(i);
            var precio = new BigDecimal(articulo.precio());
            var producto = catalogo.save(new Producto(String.format(Locale.ROOT, "DEMO-%02d", i + 1),
                    articulo.titulo(), null, null, articulo.categoria(), precio, 18 + i % 7, 4 + i % 4));
            productos.add(producto);
            inventario.reponer(new IngresoNuevo(producto.getId(), proveedores.get(i % proveedores.size()),
                    8 + i % 12, precio.multiply(new BigDecimal("0.60")).setScale(2, RoundingMode.HALF_UP)),
                    "administrador");
        }
        var vendedor = usuarios.findByUsername("vendedor").orElseThrow();
        var administrador = usuarios.findByUsername("administrador").orElseThrow();
        var referencia = LocalDateTime.now(reloj);
        for (int i = 0; i < productos.size(); i++) {
            // Los registros de la demo abarcan varias fechas para poder usar los filtros de Inicio.
            var pedido = new Pedido(i % 4 == 0 ? administrador : vendedor, referencia.minusDays(i + 1L));
            pedido.agregar(productos.get(i), 1 + i % 3);
            pedido.agregar(productos.get((i + 5) % productos.size()), 1 + i % 2);
            avanzarPedido(registros.save(pedido).getId(), destinos.get(i % destinos.size()));
        }
    }

    private void avanzarPedido(long id, EstadoPedido destino) {
        if (destino == EstadoPedido.REGISTRADO) return;
        if (destino == EstadoPedido.ENTREGADO) pedidos.cambiar(id, EstadoPedido.CONFIRMADO, null, "administrador");
        pedidos.cambiar(id, destino, destino == EstadoPedido.RECHAZADO ? "El cliente canceló antes de confirmar." : null, "administrador");
    }

    private static Producto libro(String codigo, String titulo, String autor, String editorial, String categoria,
                                  String precio, int fisico, int minimo) {
        return new Producto(codigo, titulo, autor, editorial, categoria, new BigDecimal(precio), fisico, minimo);
    }
}
