package com.libreria.service;

import com.libreria.dto.ApiModel.IngresoNuevo;
import com.libreria.model.IngresoMercaderia;
import com.libreria.model.Rol;
import com.libreria.model.Usuario;
import com.libreria.repository.IngresoRepository;
import com.libreria.repository.ProductoRepository;
import com.libreria.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {
    @Mock ProductoService productos;
    @Mock ProductoRepository catalogo;
    @Mock IngresoRepository ingresos;
    @Mock UsuarioRepository usuarios;
    InventarioService servicio;

    @BeforeEach void config() {
        servicio = new InventarioService(productos, catalogo, ingresos, usuarios,
                Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneId.of("America/Lima")));
    }

    @Test void pu08AceptaLimiteVendible() {
        assertThatCode(() -> servicio.validarDisponibilidad(ProductoServiceTest.producto(10, 3), 7))
                .doesNotThrowAnyException();
    }

    @Test void pu09BloqueaReservaAunqueAlcanceElFisico() {
        assertThatThrownBy(() -> servicio.validarDisponibilidad(ProductoServiceTest.producto(10, 3), 8))
                .isInstanceOf(ReglaNegocio.class).extracting("codigo").isEqualTo("STOCK_INSUFICIENTE");
    }

    @Test void pu10BloqueaCantidadNoPositiva() {
        assertThatThrownBy(() -> servicio.validarDisponibilidad(ProductoServiceTest.producto(10, 3), 0))
                .isInstanceOf(ReglaNegocio.class).extracting("codigo").isEqualTo("CANTIDAD");
    }

    @Test void pu11ReponerActualizaInventarioYGuardaCosto() {
        var p = ProductoServiceTest.producto(10, 3);
        when(productos.bloquear(1L)).thenReturn(p);
        when(usuarios.findByUsername("admin")).thenReturn(Optional.of(new Usuario("admin", "hash", "Operador", Rol.ADMINISTRADOR)));
        when(ingresos.save(any(IngresoMercaderia.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        var ingreso = servicio.reponer(new IngresoNuevo(1L, " Distribuidora ", 12, new BigDecimal("5.25")), "admin");
        assertThat(ingreso.costoTotal()).isEqualByComparingTo("63.00");
        assertThat(ingreso.proveedor()).isEqualTo("Distribuidora");
        assertThat(p.getStockFisico()).isEqualTo(22);
        assertThat(ingreso.fecha().toString()).isEqualTo("2026-12-01T10:00");
    }

    @Test void pu12ReponerRechazaCostoCero() {
        assertThatThrownBy(() -> servicio.reponer(new IngresoNuevo(1L, "Proveedor", 1, BigDecimal.ZERO), "admin"))
                .isInstanceOf(ReglaNegocio.class);
        verifyNoInteractions(productos, ingresos);
    }

    @Test void pu13ReponerRechazaProductoInactivo() {
        var p = ProductoServiceTest.producto(10, 3);
        p.darDeBaja();
        when(productos.bloquear(1L)).thenReturn(p);
        assertThatThrownBy(() -> servicio.reponer(new IngresoNuevo(1L, "Proveedor", 1, BigDecimal.ONE), "admin"))
                .isInstanceOf(ReglaNegocio.class).extracting("codigo").isEqualTo("PRODUCTO_INACTIVO");
        assertThat(p.getStockFisico()).isEqualTo(10);
        verifyNoInteractions(ingresos);
    }

    @Test void pu14AlertaIncluyeIgualdad() {
        when(catalogo.bajoMinimo()).thenReturn(List.of(ProductoServiceTest.producto(3, 3)));
        assertThat(servicio.bajoMinimo()).singleElement().extracting("stockVendible").isEqualTo(0);
    }

    @Test void pu15IncrementoDetectaDesbordamiento() {
        var p = ProductoServiceTest.producto(Integer.MAX_VALUE, 3);
        assertThatThrownBy(() -> servicio.incrementar(p, 1)).isInstanceOf(ReglaNegocio.class)
                .extracting("codigo").isEqualTo("STOCK_MAXIMO");
    }
}
