package mx.taller.cuentas_api.model;

import java.math.BigDecimal;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.ReglaNegocioException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;

import lombok.Getter;

@Getter 
public class Cuenta {
    private Long id;
    private String numero;
    private String titular;
    private BigDecimal saldoInicial;

    public Cuenta(String numero, String nombre, BigDecimal monto) {
        if (nombre == null) {
            throw new DatoInvalidoException("El titular no puede ser nulo");
        }
        if (nombre.equals("  ")) {
            throw new ReglaNegocioException("El titular no puede estar vacio");
        }
        this.numero = numero;
        this.titular = nombre;
        this.saldoInicial = monto;
    }

    public void cargar(BigDecimal monto) {
        if (saldoInicial.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }
        saldoInicial = saldoInicial.subtract(monto);
    }
}
