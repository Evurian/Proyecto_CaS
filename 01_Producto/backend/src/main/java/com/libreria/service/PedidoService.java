package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.EstadoPedido;
import com.libreria.model.Pedido;
import com.libreria.repository.PedidoRepository;
import com.libreria.repository.ProductoRepository;
import com.libreria.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.libreria.model.Producto;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    private final ProductoRepository catalogo;
    private final ProductoService productos;
    private final UsuarioRepository usuarios;
    private final InventarioService inventario;
    private final Clock reloj;

    public PedidoService(PedidoRepository pedidos, ProductoRepository catalogo, ProductoService productos,
                         UsuarioRepository usuarios, InventarioService inventario, Clock reloj) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.productos = productos;
        this.usuarios = usuarios;
        this.inventario = inventario;
        this.reloj = reloj;
    }

    @Transactional
    public PedidoVista registrar(PedidoNuevo solicitud, String operador) {
        if (solicitud.items().isEmpty()) {
            throw ReglaNegocio.invalida("PEDIDO_VACIO", "Agrega al menos un producto.");
        }
        var cantidades = new TreeMap<Long, Integer>();
        for (var linea : solicitud.items()) {
            if (linea.cantidad() <= 0) throw ReglaNegocio.invalida("CANTIDAD", "La cantidad debe ser positiva.");
            try {
                cantidades.merge(linea.productoId(), linea.cantidad(), Math::addExact);
            } catch (ArithmeticException error) {
                throw ReglaNegocio.invalida("CANTIDAD", "La cantidad supera el máximo admitido.");
            }
        }
        var usuario = usuarios.findByUsername(operador).orElseThrow();
        var pedido = new Pedido(usuario, LocalDateTime.now(reloj));
        var seleccionados = catalogo.findAllById(cantidades.keySet()).stream()
                .collect(Collectors.toMap(Producto::getId, Function.identity()));
        for (var entrada : cantidades.entrySet()) {
            var producto = seleccionados.get(entrada.getKey());
            if (producto == null) throw ReglaNegocio.ausente("El producto no existe.");
            if (!producto.isActivo()) {
                throw ReglaNegocio.conflicto("PRODUCTO_INACTIVO", producto.getTitulo() + " ya no está activo.");
            }
            inventario.validarDisponibilidad(producto, entrada.getValue());
            pedido.agregar(producto, entrada.getValue());
        }
        return vista(pedidos.save(pedido));
    }

    @Transactional
    public PedidoVista cambiar(long id, EstadoPedido destino, String motivo, String operador) {
        var pedido = pedidos.bloquear(id).orElseThrow(() -> ReglaNegocio.ausente("El pedido no existe."));
        var origen = pedido.getEstado();
        if (!transicionValida(origen, destino)) {
            throw ReglaNegocio.conflicto("ESTADO_PEDIDO", "La acción no está disponible para el estado actual.");
        }
        if (destino == EstadoPedido.RECHAZADO && (motivo == null || motivo.isBlank())) {
            throw ReglaNegocio.invalida("MOTIVO_RECHAZO", "Indica el motivo del rechazo.");
        }
        var administrador = usuarios.findByUsername(operador).orElseThrow();
        if (destino == EstadoPedido.CONFIRMADO || (origen == EstadoPedido.CONFIRMADO && destino == EstadoPedido.ANULADO)) {
            var cantidades = new TreeMap<Long, Integer>();
            for (var item : pedido.getDetalles()) cantidades.put(item.getProducto().getId(), item.getCantidad());
            for (var entrada : cantidades.entrySet()) {
                var producto = productos.bloquear(entrada.getKey());
                if (destino == EstadoPedido.CONFIRMADO) {
                    inventario.validarDisponibilidad(producto, entrada.getValue());
                    producto.descontar(entrada.getValue());
                } else {
                    inventario.incrementar(producto, entrada.getValue());
                }
            }
        }
        pedido.transicion(destino, administrador, LocalDateTime.now(reloj), motivo == null ? null : motivo.strip());
        return vista(pedido);
    }

    static boolean transicionValida(EstadoPedido origen, EstadoPedido destino) {
        return switch (origen) {
            case REGISTRADO -> destino == EstadoPedido.CONFIRMADO || destino == EstadoPedido.RECHAZADO || destino == EstadoPedido.ANULADO;
            case CONFIRMADO -> destino == EstadoPedido.ENTREGADO || destino == EstadoPedido.ANULADO;
            case ENTREGADO, RECHAZADO, ANULADO -> false;
        };
    }

    @Transactional(readOnly = true)
    public PedidoVista consultar(long id) {
        return vista(pedidos.conDetalle(id).orElseThrow(() -> ReglaNegocio.ausente("El pedido no existe.")));
    }

    @Transactional(readOnly = true)
    public Bandeja bandeja(EstadoPedido estado, int pagina, int limite) {
        var page = PageRequest.of(pagina, limite, Sort.by(Sort.Direction.DESC, "id"));
        var resultados = estado == null ? pedidos.findAll(page) : pedidos.findByEstado(estado, page);
        var porEstado = new EnumMap<EstadoPedido, Long>(EstadoPedido.class);
        for (var conteo : pedidos.contarEstados()) porEstado.put(conteo.getEstado(), conteo.getCantidad());
        return new Bandeja(Pagina.desde(resultados.map(PedidoService::fila)), porEstado);
    }

    static PedidoFila fila(Pedido pedido) {
        return new PedidoFila(pedido.getId(), pedido.getFechaRegistro(), pedido.getEstado(),
                pedido.getRegistradoPor().getNombreCompleto(), pedido.getTotal());
    }

    private static PedidoVista vista(Pedido pedido) {
        var items = pedido.getDetalles().stream().map(detalle -> new LineaVista(detalle.getProducto().getId(),
                detalle.getProducto().getCodigo(), detalle.getProducto().getTitulo(), detalle.getCantidad(),
                detalle.getPrecioUnitario(), detalle.getSubtotal())).toList();
        return new PedidoVista(pedido.getId(), pedido.getFechaRegistro(), pedido.getFechaConfirmacion(),
                pedido.getFechaActualizacion(), pedido.getEstado(), pedido.getRegistradoPor().getNombreCompleto(),
                pedido.getAdministrador() == null ? null : pedido.getAdministrador().getNombreCompleto(),
                pedido.getMotivoRechazo(), pedido.getTotal(), items);
    }
}
