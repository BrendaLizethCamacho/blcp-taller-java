package mx.taller.cuentas_api.service.impl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import mx.taller.cuentas_api.repository.TarjetaRepository;
import mx.taller.cuentas_api.model.Tarjeta;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.TarjetaNoEncontradaException;
import java.math.BigDecimal;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TarjetaServiceImplTest {
    @Mock
    private TarjetaRepository tarjetaRepository;

    @InjectMocks
    private TarjetaServiceImpl tarjetaServiceImpl;

    @Test
    void crearTarjetaCorrectamente() {
        String numero = "1234567890123456";
        String tipo = "CREDITO";
        BigDecimal limite = new BigDecimal("100.00");

        when(tarjetaRepository.save(any(Tarjeta.class))).thenAnswer(invocation -> {
            Tarjeta tarjeta = invocation.getArgument(0);
            tarjeta.setId(1L);
            return tarjeta;
        });

        Tarjeta resultado = tarjetaServiceImpl.crear(numero, tipo, limite);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(tarjetaRepository).save(any(Tarjeta.class));
    }

    @Test
    void crearConLimiteCero() {
        assertThrows(DatoInvalidoException.class,
                () -> tarjetaServiceImpl.crear("1234567890123456", "CREDITO", BigDecimal.ZERO));

        verify(tarjetaRepository, never()).save(any());
    }

    @Test
    void buscarPorIdCorrecto() {
        Tarjeta tarjeta = new Tarjeta("1234567890123456", "CREDITO", new BigDecimal("100.00"));
        tarjeta.setId(1L);
        when(tarjetaRepository.findById(1L)).thenReturn(Optional.of(tarjeta));

        Tarjeta resultado = tarjetaServiceImpl.buscarPorId(1L);

        assertSame(tarjeta, resultado);
        verify(tarjetaRepository).findById(1L);
    }

    @Test
    void buscarPorIdNoEncontrado() {
        when(tarjetaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TarjetaNoEncontradaException.class,
                () -> tarjetaServiceImpl.buscarPorId(99L));

        verify(tarjetaRepository).findById(99L);
    }

}
