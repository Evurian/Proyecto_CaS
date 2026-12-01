package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.Producto;
import com.libreria.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock ProductoRepository productos;
    @InjectMocks ProductoService servicio;

    static Producto producto(int fisico, int minimo) {
        return new Producto("LIB-01", "Tradiciones", "Ricardo Palma", null,
                "Literatura", new BigDecimal("12.30"), fisico, minimo);
    }

    @Test void pu01CalculaVendibleSobreReserva() {
        assertThat(ProductoService.vendible(producto(10, 3))).isEqualTo(7);
    }

    @Test void pu02LimitaVendibleACeroCuandoFisicoEsMenor() {
        assertThat(ProductoService.vendible(producto(2, 3))).isZero();
    }

    @Test void pu03LimitaVendibleACeroEnIgualdad() {
        assertThat(ProductoService.vendible(producto(3, 3))).isZero();
    }

    @Test void pu04NormalizaCodigoYConservaCamposEditoriales() {
        when(productos.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        var p = servicio.crear(new NuevoProducto(" isbn-01 ", " Tradiciones ", " Ricardo Palma ",
                " Peisa ", " Literatura ", new BigDecimal("12.30"), 10, 3));
        assertThat(p.codigo()).isEqualTo("ISBN-01");
        assertThat(p.autor()).isEqualTo("Ricardo Palma");
        assertThat(p.editorial()).isEqualTo("Peisa");
        assertThat(p.stockVendible()).isEqualTo(7);
    }

    @Test void pu05RechazaCodigoDuplicado() {
        when(productos.existsByCodigo("X")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(new NuevoProducto("x", "Libro", null, null, "Lectura",
                BigDecimal.TEN, 10, 3))).isInstanceOf(ReglaNegocio.class)
                .extracting("codigo").isEqualTo("CODIGO_DUPLICADO");
        verify(productos, never()).save(any());
    }

    @Test void pu06BajaLogicaConservaStockEIdentidad() {
        var p = producto(10, 3);
        when(productos.bloquear(1L)).thenReturn(Optional.of(p));
        servicio.darDeBaja(1L);
        assertThat(p.isActivo()).isFalse();
        assertThat(p.getStockFisico()).isEqualTo(10);
        assertThat(p.getCodigo()).isEqualTo("LIB-01");
    }

    @Test void pu07EditarNoCambiaStockFisico() {
        var p = producto(10, 3);
        when(productos.bloquear(1L)).thenReturn(Optional.of(p));
        var estado = servicio.editar(1L, new EditarProducto("nuevo", "Libro", null,
                null, "Escolar", BigDecimal.TEN, 5));
        assertThat(estado.stockFisico()).isEqualTo(10);
        assertThat(estado.stockVendible()).isEqualTo(5);
    }
}
