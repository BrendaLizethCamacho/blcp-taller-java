package mx.taller.cuentas_api.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.util.MontoUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "cuentas")
public class Cuenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private Long id;

    @Column(name = "numero", unique = true)
    private String numero;

    @Column(name = "titular", length = 100)
    private String titular;

    @Column(name = "saldo_inicial", precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "estatus")
    @Enumerated(EnumType.STRING)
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
