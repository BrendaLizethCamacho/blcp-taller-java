package mx.taller.cuentas_api.resource;

import java.math.BigDecimal;

import mx.taller.cuentas_api.dto.CuentaRequestDto;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import mx.taller.cuentas_api.service.CuentaService;

@ExtendWith(MockitoExtension.class)
public class CuentaResourceTest {
    @Mock
    private CuentaService cuentaService;

    @InjectMocks
    private CuentaResource cuentaResource;

    @Test
    @DisplayName("Consultar responde 200 OK con la cuenta que devuelve el servicio")
    public void testConsultarCuenta() {
        // Arrange
        Cuenta cuenta = new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00"));
        cuenta.setId(4L);
        when(cuentaService.consultar(4L)).thenReturn(cuenta);
        // Act
        Response resultado = cuentaResource.consultar(4L);

        // Assert
        // Aquí se verificaría que la respuesta sea la esperada
        assertEquals(200, resultado.getStatus());
        assertSame(cuenta, resultado.getEntity());
    }

    @Test
    @DisplayName("Consultar una cuenta inexistente deja pasar la excepción")
    public void testConsultarCuentaInexistente() {
        // Arrange
        when(cuentaService.consultar(999L)).thenThrow(CuentaNoEncontradaException.class);
        // Act & Assert
        assertThrows(CuentaNoEncontradaException.class,
                () -> cuentaResource.consultar(999L));
    }

    @Test
    @DisplayName("Abrir una cuenta regresa 201 y la locación es /cuenta/21")
    void testAbrirCuenta() {
        // Arrange
        CuentaRequestDto dto = new CuentaRequestDto();
        dto.setTitular("Brenda Camacho");
        dto.setSaldoInicial(new BigDecimal("100.00"));
        Cuenta cuentaGuardada = new Cuenta("10000000", "Brenda Camacho", BigDecimal.TEN);
        cuentaGuardada.setId(21L);
        when(cuentaService.abrir(anyString(), any())).thenReturn(cuentaGuardada);

        // Act
        Response resultado = cuentaResource.abrir(dto);

        // Assert
        assertEquals(201, resultado.getStatus());
        assertEquals("/cuentas/21", resultado.getLocation().getPath());
        verify(cuentaService).abrir(anyString(), any());
    }

    @Test
    @DisplayName("Cerrar cuenta verificada sin saldo")
    void testCerrarCuentaSinSaldo() {
        // Arrange
        Long cuentaId = 21L;
        doNothing().when(cuentaService).cerrar(cuentaId);

        // Act
        Response resultado = cuentaResource.cerrar(cuentaId);

        // Assert
        assertEquals(204, resultado.getStatus());
        verify(cuentaService).cerrar(cuentaId);
    }
}
