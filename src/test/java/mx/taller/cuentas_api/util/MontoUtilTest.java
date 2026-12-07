package mx.taller.cuentas_api.util;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;

public class MontoUtilTest {

	@Test
	public void montoPositivoNoLanzaExcepcion() {
		assertDoesNotThrow(() -> MontoUtil.validarPositivo(new BigDecimal("100.00")));
	}

	@Test
	public void montoCeroNegativoONuloLanzaExcepcion() {
		assertAll(
			() -> assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(BigDecimal.ZERO)),
			() -> assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(new BigDecimal("-100.00"))),
			() -> assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(null))
		);
	}

	@Test
	public void montoInvalidoEsDatoInvalido() {
		assertTrue(new MontoInvalidoException("Monto invalido") instanceof DatoInvalidoException);
	}
}
