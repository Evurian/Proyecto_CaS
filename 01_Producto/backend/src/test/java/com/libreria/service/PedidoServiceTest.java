package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.EstadoPedido;
import com.libreria.model.Pedido;
import com.libreria.model.Rol;
import com.libreria.model.Usuario;
import com.libreria.repository.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock PedidoRepository pedidos;
    @Mock ProductoRepository catalogo;
    @Mock ProductoService productos;
    @Mock UsuarioRepository usuarios;
    @Mock InventarioService inventario;
    PedidoService servicio;
    final Usuario vendedor = new Usuario("venta", "hash", "Vendedor", Rol.VENDEDOR);
    final Usuario admin = new Usuario("admin", "hash", "Administración", Rol.ADMINISTRADOR);

    @BeforeEach void config() {
        servicio = new PedidoService(pedidos, catalogo, productos, usuarios, inventario, Clock.systemUTC());
    }

    @Test void pu16RegistraCalculandoImporteYAgrupaProductoRepetido() {
        var p = ProductoServiceTest.producto(10, 3);
        ReflectionTestUtils.setField(p, "id", 1L);
        when(usuarios.findByUsername("venta")).thenReturn(Optional.of(vendedor));
        when(catalogo.findAllById(Set.of(1L))).thenReturn(List.of(p));
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        var pedido = servicio.registrar(new PedidoNuevo(List.of(new LineaNueva(1L, 2), new LineaNueva(1L, 3))), "venta");
        verify(inventario).validarDisponibilidad(p, 5);
        assertThat(pedido.estado()).isEqualTo(EstadoPedido.REGISTRADO);
        assertThat(pedido.total()).isEqualByComparingTo("61.50");
        assertThat(pedido.items()).hasSize(1);
        assertThat(p.getStockFisico()).isEqualTo(10);
    }

    @Test void pu17ImpidePedidoVacio() {
        assertThatThrownBy(() -> servicio.registrar(new PedidoNuevo(List.of()), "venta"))
                .isInstanceOf(ReglaNegocio.class).extracting("codigo").isEqualTo("PEDIDO_VACIO");
        verifyNoInteractions(pedidos);
    }

    @Test void pu18RechazoGuardaMotivo() {
        var pedido = new Pedido(vendedor, LocalDateTime.now());
        when(pedidos.bloquear(4L)).thenReturn(Optional.of(pedido));
        when(usuarios.findByUsername("admin")).thenReturn(Optional.of(admin));
        var vista = servicio.cambiar(4L, EstadoPedido.RECHAZADO, " No lo retira ", "admin");
        assertThat(vista.motivoRechazo()).isEqualTo("No lo retira");
        assertThat(vista.estado()).isEqualTo(EstadoPedido.RECHAZADO);
        verifyNoInteractions(inventario);
    }

    @Test void pu19BloqueaMotivoEnBlanco() {
        when(pedidos.bloquear(4L)).thenReturn(Optional.of(new Pedido(vendedor, LocalDateTime.now())));
        assertThatThrownBy(() -> servicio.cambiar(4L, EstadoPedido.RECHAZADO, "  ", "admin"))
                .isInstanceOf(ReglaNegocio.class).extracting("codigo").isEqualTo("MOTIVO_RECHAZO");
    }

    @Test void pu20PedidoEntregadoEsTerminal() {
        assertThat(PedidoService.transicionValida(EstadoPedido.ENTREGADO, EstadoPedido.ANULADO)).isFalse();
        assertThat(PedidoService.transicionValida(EstadoPedido.ANULADO, EstadoPedido.CONFIRMADO)).isFalse();
        assertThat(PedidoService.transicionValida(EstadoPedido.RECHAZADO, EstadoPedido.REGISTRADO)).isFalse();
    }

    @Test void pu21PedidoRegistradoNoSeEntregaDirectamente() {
        assertThat(PedidoService.transicionValida(EstadoPedido.REGISTRADO, EstadoPedido.ENTREGADO)).isFalse();
        assertThat(PedidoService.transicionValida(EstadoPedido.REGISTRADO, EstadoPedido.CONFIRMADO)).isTrue();
        assertThat(PedidoService.transicionValida(EstadoPedido.CONFIRMADO, EstadoPedido.ENTREGADO)).isTrue();
    }
}
