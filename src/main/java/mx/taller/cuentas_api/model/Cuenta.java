package mx.taller.cuentas_api.model;

import java.math.BigDecimal;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;

import lombok.Getter;

@Getter 
public class Cuenta {
    private Long id;
    private String numero;
    private String titular;
    private BigDecimal saldoInicial;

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
    }

    public void cargar(BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a cargar debe ser mayor a cero");
        }
        if (saldoInicial.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }
        saldoInicial = saldoInicial.subtract(monto);
    }

    public void abonar(BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a abonar debe ser mayor a cero");
        }
        saldoInicial = saldoInicial.add(monto);
    }
}
