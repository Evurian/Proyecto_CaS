package com.libreria.service;

import com.libreria.dto.ApiModel.ActividadDia;
import com.libreria.dto.ApiModel.AdministracionInicio;
import com.libreria.dto.ApiModel.AlertaInicio;
import com.libreria.dto.ApiModel.ResumenInicio;
import com.libreria.model.EstadoPedido;
import com.libreria.repository.PedidoRepository;
import com.libreria.repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InicioService {
    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final Clock reloj;

    public InicioService(PedidoRepository pedidos, ProductoRepository productos, Clock reloj) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public ResumenInicio resumir(int dias, String operador, boolean administrador) {
        var hasta = LocalDate.now(reloj).plusDays(1);
        var desde = hasta.minusDays(dias);
        var propietario = administrador ? null : operador;
        var actividad = new LinkedHashMap<LocalDate, Map<EstadoPedido, Long>>();
        desde.datesUntil(hasta).forEach(fecha -> actividad.put(fecha, new EnumMap<>(EstadoPedido.class)));
        var porEstado = new EnumMap<EstadoPedido, Long>(EstadoPedido.class);
        var totalVendido = BigDecimal.ZERO;

        for (var fila : pedidos.resumirActividad(desde.atStartOfDay(), hasta.atStartOfDay(), propietario)) {
            var estado = fila.getEstado();
            actividad.get(fila.getFecha()).put(estado, fila.getCantidad());
            porEstado.merge(estado, fila.getCantidad(), Long::sum);
            if (administrador && (estado == EstadoPedido.CONFIRMADO || estado == EstadoPedido.ENTREGADO)) {
                totalVendido = totalVendido.add(fila.getImporte());
            }
        }

        var recientes = pedidos.recientes(desde.atStartOfDay(), hasta.atStartOfDay(), propietario, PageRequest.of(0, 5))
                .stream().map(PedidoService::fila).toList();
        var serie = actividad.entrySet().stream().map(dia -> new ActividadDia(dia.getKey(), dia.getValue())).toList();
        AdministracionInicio administracion = null;
        if (administrador) {
            var alertas = productos.primerasAlertas(PageRequest.of(0, 4)).stream()
                    .map(p -> new AlertaInicio(p.getCodigo(), p.getTitulo(), p.getStockFisico(), p.getStockMinimo())).toList();
            administracion = new AdministracionInicio(totalVendido, productos.contarAlertas(), alertas);
        }
        return new ResumenInicio(serie, porEstado, recientes, administracion);
    }
}
