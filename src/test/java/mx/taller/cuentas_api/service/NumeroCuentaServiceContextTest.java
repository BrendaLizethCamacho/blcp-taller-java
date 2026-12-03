package mx.taller.cuentas_api.service;

import mx.taller.cuentas_api.service.impl.NumeroCuentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class NumeroCuentaServiceContextTest {

    private final NumeroCuentaService numeroCuentaService;

    @Autowired
    NumeroCuentaServiceContextTest(NumeroCuentaService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }

    @Test
    void NumeroCuentaServiceExisteYEsDeLaImplementacionEsperada() {
        assertNotNull(numeroCuentaService);
        assertInstanceOf(NumeroCuentaServiceImpl.class, numeroCuentaService);
    }

    @Test
    void elBeanDevuelveUnNumeroDeDiezDigitos() {
        String numeroCuenta = numeroCuentaService.siguiente();

        assertNotNull(numeroCuenta);
        assertEquals(10, numeroCuenta.length());
    }
}
