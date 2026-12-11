package mx.taller.cuentas_api.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class TarjetaRequestDto {
    private String numero;
    private String tipo;
    private BigDecimal limite;
}
