package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.EstadoPedido;
import com.libreria.repository.DetalleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {
    private final DetalleRepository detalles;
    private final InventarioService inventario;

    public ReporteService(DetalleRepository detalles, InventarioService inventario) {
        this.detalles = detalles;
        this.inventario = inventario;
    }

    @Transactional(readOnly = true)
    public Reporte generar(LocalDate desde, LocalDate hasta, Long producto, EstadoPedido estado) {
        if (hasta.isBefore(desde) || hasta.equals(LocalDate.MAX)) {
            throw ReglaNegocio.invalida("RANGO_FECHAS", "La fecha final debe ser igual o posterior a la inicial.");
        }
        var conteo = new EnumMap<EstadoPedido, Long>(EstadoPedido.class);
        var productos = new HashMap<Long, VentaProducto>();
        var procesados = new HashSet<Long>();
        var vendidos = new HashSet<Long>();
        long unidades = 0;
        var importe = BigDecimal.ZERO;
        for (var linea : detalles.lineasReporte(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), producto, estado)) {
            var pedido = linea.getPedido();
            if (procesados.add(pedido.getId())) conteo.merge(pedido.getEstado(), 1L, Long::sum);
            if (pedido.getEstado() != EstadoPedido.CONFIRMADO && pedido.getEstado() != EstadoPedido.ENTREGADO) continue;
            vendidos.add(pedido.getId());
            unidades += linea.getCantidad();
            importe = importe.add(linea.getSubtotal());
            var p = linea.getProducto();
            var venta = new VentaProducto(p.getId(), p.getCodigo(), p.getTitulo(), linea.getCantidad(), linea.getSubtotal());
            productos.merge(p.getId(), venta, (a, b) -> new VentaProducto(a.productoId(), a.codigo(), a.titulo(),
                    a.unidades() + b.unidades(), a.importe().add(b.importe())));
        }
        var porProducto = productos.values().stream().sorted(Comparator.comparing(VentaProducto::importe).reversed()
                .thenComparing(VentaProducto::productoId)).toList();
        return new Reporte(importe, unidades, vendidos.size(), conteo, porProducto, inventario.bajoMinimo());
    }
}
