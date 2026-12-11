package mx.taller.cuentas_api.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "Tarjetas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tarjeta {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", unique = true, precision = 16)
    private String numero;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "limite", scale = 2, precision = 10)
    private BigDecimal limite;

    public Tarjeta(Long id, String numero, String tipo, BigDecimal limite) {
        this.numero = numero;
        this.tipo = tipo;
        this.limite = limite;
    }

    // Lo asigna la capa de persistencia al guardar
    public void setId(Long id) {
        this.id = id;
    }

    // Método actualizar(String tipo, BigDecimal limite) para el PUT (sin tocar numero).
    public void actualizar(String tipo, BigDecimal limite) {
        this.tipo = tipo;
        this.limite = limite;
    }
}
