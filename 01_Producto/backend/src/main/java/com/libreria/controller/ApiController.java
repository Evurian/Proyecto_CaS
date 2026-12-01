package com.libreria.controller;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.EstadoPedido;
import com.libreria.repository.UsuarioRepository;
import com.libreria.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final UsuarioRepository usuarios;
    private final ProductoService productos;
    private final PedidoService pedidos;
    private final InventarioService inventario;
    private final ReporteService reportes;
    private final InicioService inicio;

    public ApiController(UsuarioRepository usuarios, ProductoService productos, PedidoService pedidos,
                         InventarioService inventario, ReporteService reportes, InicioService inicio) {
        this.usuarios = usuarios;
        this.productos = productos;
        this.pedidos = pedidos;
        this.inventario = inventario;
        this.reportes = reportes;
        this.inicio = inicio;
    }

    @GetMapping("/estado")
    Map<String, String> estado() {
        return Map.of("estado", "disponible", "version", "1.0.0");
    }

    @GetMapping("/auth/csrf")
    CsrfVista csrf(CsrfToken token) {
        return new CsrfVista(token.getHeaderName(), token.getToken());
    }

    @GetMapping("/auth/sesion")
    UsuarioVista sesion(Principal principal) {
        var usuario = usuarios.findByUsername(principal.getName()).orElseThrow();
        return new UsuarioVista(usuario.getUsername(), usuario.getNombreCompleto(), usuario.getRol());
    }

    @GetMapping("/inicio")
    ResumenInicio inicio(@RequestParam(defaultValue = "7") @Min(1) @Max(30) int dias, Authentication sesion) {
        boolean administrador = sesion.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_ADMINISTRADOR"));
        return inicio.resumir(dias, sesion.getName(), administrador);
    }

    @GetMapping("/catalogo")
    Pagina<ProductoVista> catalogo(@RequestParam(defaultValue = "") @Size(max = 150) String q,
                                   @RequestParam(defaultValue = "") @Size(max = 50) String categoria,
                                   @RequestParam(defaultValue = "0") @Min(0) int pagina,
                                   @RequestParam(defaultValue = "24") @Min(1) @Max(100) int limite) {
        return productos.buscar(q, categoria, false, pagina, limite);
    }

    @GetMapping("/catalogo/categorias")
    List<String> categorias() {
        return productos.categorias();
    }

    @GetMapping("/admin/productos")
    Pagina<ProductoVista> listado(@RequestParam(defaultValue = "") @Size(max = 150) String q,
                                  @RequestParam(defaultValue = "0") @Min(0) int pagina,
                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limite) {
        return productos.buscar(q, "", true, pagina, limite);
    }

    @GetMapping("/admin/productos/opciones")
    List<OpcionProducto> opciones(@RequestParam(defaultValue = "false") boolean incluirBajas) {
        return productos.opciones(incluirBajas);
    }

    @PostMapping("/admin/productos")
    @ResponseStatus(HttpStatus.CREATED)
    ProductoVista crear(@Valid @RequestBody NuevoProducto datos) {
        return productos.crear(datos);
    }

    @PutMapping("/admin/productos/{id}")
    ProductoVista editar(@PathVariable long id, @Valid @RequestBody EditarProducto datos) {
        return productos.editar(id, datos);
    }

    @DeleteMapping("/admin/productos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void darDeBaja(@PathVariable long id) {
        productos.darDeBaja(id);
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    PedidoVista registrar(@Valid @RequestBody PedidoNuevo datos, Principal principal) {
        return pedidos.registrar(datos, principal.getName());
    }

    @GetMapping("/admin/pedidos")
    Bandeja bandeja(@RequestParam(required = false) EstadoPedido estado,
                    @RequestParam(defaultValue = "0") @Min(0) int pagina,
                    @RequestParam(defaultValue = "15") @Min(1) @Max(100) int limite) {
        return pedidos.bandeja(estado, pagina, limite);
    }

    @GetMapping("/admin/pedidos/{id}")
    PedidoVista detalle(@PathVariable long id) {
        return pedidos.consultar(id);
    }

    @PostMapping("/admin/pedidos/{id}/confirmar")
    PedidoVista confirmar(@PathVariable long id, Principal principal) {
        return pedidos.cambiar(id, EstadoPedido.CONFIRMADO, null, principal.getName());
    }

    @PostMapping("/admin/pedidos/{id}/rechazar")
    PedidoVista rechazar(@PathVariable long id, @Valid @RequestBody Rechazo datos, Principal principal) {
        return pedidos.cambiar(id, EstadoPedido.RECHAZADO, datos.motivo(), principal.getName());
    }

    @PostMapping("/admin/pedidos/{id}/entregar")
    PedidoVista entregar(@PathVariable long id, Principal principal) {
        return pedidos.cambiar(id, EstadoPedido.ENTREGADO, null, principal.getName());
    }

    @PostMapping("/admin/pedidos/{id}/anular")
    PedidoVista anular(@PathVariable long id, Principal principal) {
        return pedidos.cambiar(id, EstadoPedido.ANULADO, null, principal.getName());
    }

    @GetMapping("/admin/ingresos")
    Pagina<IngresoVista> ingresos(@RequestParam(defaultValue = "0") @Min(0) int pagina,
                                 @RequestParam(defaultValue = "12") @Min(1) @Max(100) int limite) {
        return inventario.historial(pagina, limite);
    }

    @GetMapping("/admin/inventario/alertas")
    List<ProductoVista> alertas() {
        return inventario.bajoMinimo();
    }

    @PostMapping("/admin/ingresos")
    @ResponseStatus(HttpStatus.CREATED)
    IngresoVista reponer(@Valid @RequestBody IngresoNuevo datos, Principal principal) {
        return inventario.reponer(datos, principal.getName());
    }

    @GetMapping("/admin/reportes")
    Reporte reporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                    @RequestParam(required = false) @Min(1) Long productoId,
                    @RequestParam(required = false) EstadoPedido estado) {
        return reportes.generar(desde, hasta, productoId, estado);
    }
}
