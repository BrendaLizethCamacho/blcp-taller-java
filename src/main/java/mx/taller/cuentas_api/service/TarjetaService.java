package mx.taller.cuentas_api.service;
import java.math.BigDecimal;
import java.util.List;
import mx.taller.cuentas_api.model.Tarjeta;

public interface TarjetaService {
    List<Tarjeta> listaTarjetas();

    Tarjeta buscarPorId(Long id);

    Tarjeta crear(String numero, String tipo, BigDecimal limite);

    Tarjeta actualizar(Long id, String tipo, BigDecimal limite);

    void eliminar(Long id);
} 