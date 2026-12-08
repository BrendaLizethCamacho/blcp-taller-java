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
    void setUp() {
        cuenta = new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00"));
    }

    private void assertSaldo(String esperado) {
        assertEquals(0, new BigDecimal(esperado).compareTo(cuenta.getSaldoInicial()),
        "Saldo esperado " + esperado + " y llegó " + cuenta.getSaldoInicial());
    }

    @Test 
    @DisplayName("Ciclo 1: Una cuenta nueva nace activa y guarda número, titular y saldo inicial, sin id")
    void crearCuenta() {
        assertAll(
            () -> assertEquals("10000000", cuenta.getNumero()),
            () -> assertEquals("Brenda Camacho", cuenta.getTitular()),
            () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldoInicial())),
            () -> assertNull(cuenta.getId())
        );
    }

    @Test 
    @DisplayName("Ciclo 2: Titular vacío o nulo")
    void titularVacioONulo() {
        assertAll(
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("10000001", "  ", BigDecimal.ZERO)),
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("10000001", null, BigDecimal.ZERO))
        );
    }

    @Test 
    @DisplayName("Ciclo 3: Saldo inicial negativo")
    void saldoInicialNegativo() {
        assertThrows(MontoInvalidoException.class, () -> new Cuenta("10000001", "Brenda Camacho", new BigDecimal("-0.01")));
    }

    @Test 
    @DisplayName("Ciclo 4: Abonar suma el monto al saldo")
    void abonar() {
        cuenta.abonar(new BigDecimal("50.00"));
        assertSaldo("150.00");
    }

    @Test 
    @DisplayName("Ciclo 5: Abonar cero o negativo es inválido, y el saldo no cambia")
    void abonarCeroONegativo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(new BigDecimal("-0.01")))
        );
        assertSaldo("100.00");
    }

    @Test 
    @DisplayName("Ciclo 6: Cargar resta el monto del saldo")
    void cargar() {
        cuenta.cargar(new BigDecimal("30.00"));
        assertSaldo("70.00");
    }

    @Test 
    @DisplayName("Ciclo 7: Cargar cero o negativo es inválido, y el saldo no cambia")
    void cargarCeroONegativo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(new BigDecimal("-0.01")))
        );
        assertSaldo("100.00");
    }
    @Test 
    @DisplayName("Ciclo 8 R3: Saldo insuficiente")
    void cargarMasQueElSaldoInsuficiente() {
        assertThrows(SaldoInsuficienteException.class, () -> cuenta.cargar(new BigDecimal("100.01")));
        assertSaldo("100.00");
    }

    @Test 
    @DisplayName("Ciclo 9: Toda cuenta nueva nace ACTIVA")
    void cuentaNuevaActiva() {
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 10: bloquear deja la cuenta BLOQUEADA")
    void bloquear() {
        cuenta.bloquear();
        assertEquals(EstatusCuenta.BLOQUEADA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 11: desbloquear deja la cuenta ACTIVA")
    void desbloquear() {
        cuenta.bloquear();
        cuenta.desbloquear();
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test 
    @DisplayName("Ciclo 12: Una cuenta bloqueada no acepta abonos.")
    void abonarCuentaBloqueada() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.abonar(new BigDecimal("100.00")));
        assertSaldo("100.00");
    }

    @Test 
    @DisplayName("Ciclo 13: Una cuenta bloqueada no acepta cargos.")
    void cargarCuentaBloqueada() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.cargar(new BigDecimal("100.00")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 14: actualizarTitular cambia el titular")
    void actualizarTitular() {
        cuenta.actualizarTitular("Andrés Barajas");
        assertEquals("Andrés Barajas", cuenta.getTitular());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): actualizarTitular con titular vacío o nulo")
    void actualizarTitularInvalido() {
        String titularOriginal = cuenta.getTitular();
        assertAll(
            () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular("  ")),
            () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(null))
        );
        assertEquals(titularOriginal, cuenta.getTitular());
    }

}
