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

    public Cuenta(String numero, String nombre, BigDecimal monto) {
        if (nombre == null || nombre.equals("  ")) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
        if (monto.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.numero = numero;
        this.titular = nombre;
        this.saldoInicial = monto;
        this.estatus = EstatusCuenta.ACTIVA;
    }

    public void cargar(BigDecimal monto) {
        if (estatus == EstatusCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("No se pueden realizar cargos a una cuenta bloqueada");
        }
        MontoUtil.validarPositivo(monto);
        if (saldoInicial.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }
        saldoInicial = saldoInicial.subtract(monto);
    }

    public void abonar(BigDecimal monto) {
        if (estatus == EstatusCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("No se pueden realizar abonos a una cuenta bloqueada");
        }
        MontoUtil.validarPositivo(monto);
        saldoInicial = saldoInicial.add(monto);
    }

    public void bloquear() {
        this.estatus = EstatusCuenta.BLOQUEADA;
    }

    public void desbloquear() {
        this.estatus = EstatusCuenta.ACTIVA;
    }
}
