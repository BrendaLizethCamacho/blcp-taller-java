package mx.taller.cuentas_api.service.impl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import mx.taller.cuentas_api.repository.TarjetaRepository;
import mx.taller.cuentas_api.model.Tarjeta;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
public class TarjetaServiceImplTest {
    @Mock 
    private TarjetaRepository tarjetaRepository;

    @InjectMocks
    private TarjetaServiceImpl tarjetaServiceImpl;

    @Test
    public void testCrearTarjeta() {
        Tarjeta tarjeta = new Tarjeta("4000123412341234", "CREDITO", new BigDecimal("1000"));
        when(tarjetaRepository.save(any(Tarjeta.class))).thenAnswer(invocation -> {
            Tarjeta t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        Tarjeta resultado = tarjetaServiceImpl.crearTarjeta(tarjeta);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("4000123412341234", resultado.getNumero());
        assertEquals("CREDITO", resultado.getTipo());
        assertEquals(new BigDecimal("1000"), resultado.getLimite());
    }

}
    
