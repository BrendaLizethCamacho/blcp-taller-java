package mx.taller.cuentas_api.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.NumeroCuentaService;

/**
 * Material base del módulo 6: esqueleto vacío. Aquí van las anotaciones de
 * Mockito, los dobles de prueba y cada prueba, una a la vez y antes de su código.
 */
@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {
    @Mock 
    private CuentaRepository cuentaRepository;

    @Mock 
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks 
    private CuentaServiceImpl cuentaService;

    private static Cuenta cuentaGuardada(Long id, String saldo){
        Cuenta cuenta = new Cuenta("10000000", "Brenda Camacho", new BigDecimal(saldo));
        cuenta.setId(id);
        return cuenta;
    }

    @Test 
    @DisplayName ("P1: abrir pide el número, crea la cuenta y la guarda")
    void abrirYGuardarCuentaTest() {
        //Arrange
        when(numeroCuentaService.siguiente()).thenReturn("10000000");
        when(cuentaRepository.save(any(Cuenta.class)))
        .thenAnswer((invocation) -> {
            Cuenta c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        //Act
        Cuenta cuenta = cuentaService.abrir("Brenda Camacho", new BigDecimal("100.00"));

        //Assert
        assertAll(
            () -> assertEquals(1L, cuenta.getId()),
            () -> assertEquals("10000000", cuenta.getNumero()),
            () -> assertEquals("Brenda Camacho", cuenta.getTitular())
        );

        verify(numeroCuentaService, times(1)).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2: consultar devuelve la cuenta que encuentra el repositorio")
    void consultarCuentaTest() {
        //Arrange
        Cuenta cuenta = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(java.util.Optional.of(cuenta));

        //Act
        Cuenta resultado = cuentaService.consultar(1L);

        //Assert
        assertSame(cuenta, resultado);
    }

    @Test
    @DisplayName("P3 (R5): Consultar una cuenta inexistente lanza CuentaNoEncontradaException")
    void consultarCuentaNoEncontradaTest() {
        //Arrange
        when(cuentaRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        //Act & Assert
        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.consultar(99L));
    }

    @Test
    @DisplayName("P4: Listar devuelve todas las cuentas del repositorio")
    void listarCuentasTest() {
        //Arrange
        Cuenta cuenta1 = cuentaGuardada(1L, "100.00");
        Cuenta cuenta2 = cuentaGuardada(2L, "0.00");
        when(cuentaRepository.findAll()).thenReturn(List.of(cuenta1, cuenta2));

        //Act
        List<Cuenta> resultado = cuentaService.listar();

        //Assert
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("P5 (R5): actualizarTitular de una cuenta inexistente lanza CuentaNoEncontradaException y no guarda nada")
    void actualizarTitularCuentaInexistenteTest() {
        //Arrange
        when(cuentaRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        //Act & Assert
        assertThrows(CuentaNoEncontradaException.class, 
            () -> cuentaService.actualizarTitular(99L, "Andrés Barajas"));
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6: actualizarTitular cambia el titular de la cuenta y la guarda")
    void actualizarTitularCuentaExistenteTest() {
        //Arrange
        Cuenta cuenta = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(java.util.Optional.of(cuenta));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);

        //Act
        Cuenta resultado = cuentaService.actualizarTitular(1L, "Andrés Barajas");

        //Assert
        assertEquals("Andrés Barajas", resultado.getTitular());
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    @DisplayName("P7 (R5): cerrar una cuenta inexistente lanza CuentaNoEncontradaException y no borra nada")
    void cerrarCuentaInexistenteTest() {
        //Arrange
        when(cuentaRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        //Act & Assert
        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.cerrar(99L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8: cerrar una cuenta con saldo 0.00 la borra")
    void cerrarCuentaConSaldoCeroTest() {
        //Arrange
        Cuenta cuenta = cuentaGuardada(1L, "0.00");
        when(cuentaRepository.findById(1L)).thenReturn(java.util.Optional.of(cuenta));

        //Act
        cuentaService.cerrar(1L);

        //Assert
        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6): cerrar una cuenta con saldo positivo lanza CuentaConSaldoException y deleteById nunca se invoca")
    void cerrarCuentaConSaldoPositivoTest() {
        //Arrange
        Cuenta cuenta = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(java.util.Optional.of(cuenta));

        //Act & Assert
        assertThrows(CuentaConSaldoException.class, () -> cuentaService.cerrar(1L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10: Si el repositorio falla al borrar, la excepción llega a quien llamó")
    void cerrarCuentaRepositorioFallaTest() {
        //Arrange
        Cuenta cuenta = cuentaGuardada(1L, "0.00");
        when(cuentaRepository.findById(1L)).thenReturn(java.util.Optional.of(cuenta));
        doThrow(new IllegalStateException("Falla al borrar")).when(cuentaRepository).deleteById(1L);

        //Act & Assert
        assertThrows(IllegalStateException.class, () -> cuentaService.cerrar(1L));
    }
}
