package mx.taller.cuentas_api.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;


public class CuentaTest {
    private Cuenta cuenta;

    @BeforeEach 
    public void setUp() {
        cuenta = new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00"));
    }

    private void assertSaldo(BigDecimal expected) {
        assertEquals(0, cuenta.getSaldoInicial().compareTo(expected));
    }

    @Test 
    @DisplayName("Ciclo 1: Una cuenta nueva nace activa y guarda número, titular y saldo inicial")
    public void crearCuenta() {
        assertAll(
            () -> assertEquals("10000000", cuenta.getNumero()),
            () -> assertEquals("Brenda Camacho", cuenta.getTitular()),
            () -> assertEquals(0, cuenta.getSaldoInicial().compareTo(new BigDecimal("100.00"))),
            () -> assertNull(cuenta.getId())
        );
    }

    @Test 
    @DisplayName("Ciclo 2: Titular vacío o nulo")
    public void titularVacioONulo() {
        assertAll(
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("10000000", "  ", new BigDecimal("100.00"))),
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("10000000", null, new BigDecimal("100.00")))
        );
    }

    @Test 
    @DisplayName("Ciclo 3: Saldo inicial negativo")
    public void saldoInicialNegativo() {
        assertThrows(MontoInvalidoException.class, () -> new Cuenta("10000000", "Brenda Camacho", new BigDecimal("-100.00")));
    }

    @Test 
    @DisplayName("Ciclo 4: Abonar 50 a la cuenta")
    public void abonar() {
        if (cuenta.getEstatus() == EstatusCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("No se pueden realizar abonos a una cuenta bloqueada");
        }
        cuenta.abonar(new BigDecimal("50.00"));
        assertSaldo(new BigDecimal("150.00"));
    }

    @Test 
    @DisplayName("Ciclo 5: Abonar cero o negativo. MontoInvalidoException, y el saldo no cambia")
    public void abonarCeroONegativo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(new BigDecimal("-50.00")))
        );
        assertSaldo(new BigDecimal("100.00"));
    }

    @Test 
    @DisplayName("Ciclo 6: Cargar (30.00) deja el saldo en 70.00")
    public void cargar() {
        cuenta.cargar(new BigDecimal("30.00"));
        assertSaldo(new BigDecimal("70.00"));
    }

    @Test 
    @DisplayName("Ciclo 7: Cargar de cero o negativo. MontoInvalidoException, y el saldo no cambia")
    public void cargarCeroONegativo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(new BigDecimal("-30.00")))
        );
        assertSaldo(new BigDecimal("100.00"));
    }
    @Test 
    @DisplayName("Ciclo 8 R3: Saldo insuficiente")
    public void cargarMasQueElSaldoInsuficiente() {
        assertThrows(SaldoInsuficienteException.class, () -> cuenta.cargar(new BigDecimal("100.01")));
        assertSaldo(new BigDecimal("100.00"));
    }

    @Test 
    @DisplayName("Ciclo 9: Toda cuenta nueva nace ACTIVA")
    public void cuentaNuevaActiva() {
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 10: bloquear() deja la cuenta BLOQUEADA")
    public void bloquear() {
        cuenta.bloquear();
        assertEquals(EstatusCuenta.BLOQUEADA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 11: desbloquear() la devuelve a ACTIVA")
    public void desbloquear() {
        cuenta.bloquear();
        cuenta.desbloquear();
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 12: Una cuenta bloqueada no acepta abonos. CuentaBloqueadaException, y el saldo no cambia")
    public void abonarCuentaBloqueada() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.abonar(new BigDecimal("100.00")));
        assertSaldo(new BigDecimal("100.00"));
    }

    @Test 
    @DisplayName("Ciclo 13: Una cuenta bloqueada no acepta cargos. CuentaBloqueadaEsception, y el saldo no cambia")
    public void cargarCuentaBloqueada() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.cargar(new BigDecimal("100.00")));
        assertSaldo(new BigDecimal("100.00"));
    }
}
