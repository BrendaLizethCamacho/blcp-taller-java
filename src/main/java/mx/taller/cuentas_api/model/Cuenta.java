package mx.taller.cuentas_api.model;

import java.math.BigDecimal;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.util.MontoUtil;

import lombok.Getter;

@Getter 
public class Cuenta {
    private Long id;
    private String numero;
    private String titular;
    private BigDecimal saldoInicial;
    private EstatusCuenta estatus;

    public Cuenta(String numero, String titular, BigDecimal saldoInicial) {
       validarTitular(titular);
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.numero = numero;
        this.titular = titular;
        this.saldoInicial = saldoInicial;
        this.estatus = EstatusCuenta.ACTIVA;
    }

    /** Lo asigna la capa de persistencia al guardar (el repositorio, desde el módulo 6); vale null hasta entonces. */
    public void setId(Long id) {
        this.id = id;
    }

    public void cargar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        if (saldoInicial.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para cargar " + monto);
        }
        saldoInicial = saldoInicial.subtract(monto);
    }

    public void abonar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        saldoInicial = saldoInicial.add(monto);
    }

    public void bloquear() {
        this.estatus = EstatusCuenta.BLOQUEADA;
    }

    public void desbloquear() {
        this.estatus = EstatusCuenta.ACTIVA;
    }

    private void validarActiva() {
        if (estatus == EstatusCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("La cuenta " + numero + " está bloqueada");
        }
    }

    private static  void validarTitular(String titular) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
    }

    public void actualizarTitular(String titular) {
        validarTitular(titular);
        this.titular = titular;
    }
}
