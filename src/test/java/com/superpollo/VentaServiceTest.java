package com.superpollo;

import com.superpollo.servicio.VentaService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VentaServiceTest {

    private final VentaService servicio =
            new VentaService();

    @Test
    void rechazarReservaInvalida() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        0, 1, 1,
                        new BigDecimal("100.00")));
    }

    @Test
    void rechazarCajaInvalida() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        1, 0, 1,
                        new BigDecimal("100.00")));
    }

    @Test
    void rechazarUsuarioInvalido() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        1, 1, -1,
                        new BigDecimal("100.00")));
    }

    @Test
    void rechazarEfectivoNulo() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        1, 1, 1, null));
    }

    @Test
    void rechazarEfectivoEnCero() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        1, 1, 1, BigDecimal.ZERO));
    }

    @Test
    void rechazarEfectivoNegativo() {

        assertThrows(IllegalArgumentException.class,
                () -> servicio.confirmarVenta(
                        1, 1, 1,
                        new BigDecimal("-100.00")));
    }
}