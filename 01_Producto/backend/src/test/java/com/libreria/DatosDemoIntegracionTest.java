package com.libreria;

import com.libreria.config.DatosDemo;
import com.libreria.model.EstadoPedido;
import com.libreria.repository.IngresoRepository;
import com.libreria.repository.PedidoRepository;
import com.libreria.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:prueba_demo;DB_CLOSE_DELAY=-1")
@ActiveProfiles("demo")
class DatosDemoIntegracionTest {
    @Autowired DatosDemo datos;
    @Autowired ProductoRepository productos;
    @Autowired PedidoRepository pedidos;
    @Autowired IngresoRepository ingresos;

    @Test void generaUnaDemoVariadaYConservaSusDatosAlReiniciar() {
        assertThat(productos.count()).isEqualTo(40);
        assertThat(pedidos.count()).isEqualTo(30);
        assertThat(ingresos.count()).isEqualTo(26);
        assertThat(pedidos.findAll().stream().map(p -> p.getFechaRegistro().toLocalDate()).distinct().count())
                .isGreaterThan(20);
        assertThat(pedidos.contarEstados()).extracting(PedidoRepository.ConteoEstado::getEstado)
                .containsExactlyInAnyOrder(EstadoPedido.values());

        datos.run(new DefaultApplicationArguments());
        assertThat(productos.count()).isEqualTo(40);
        assertThat(pedidos.count()).isEqualTo(30);
        assertThat(ingresos.count()).isEqualTo(26);
    }
}
