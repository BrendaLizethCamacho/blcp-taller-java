package mx.taller.cuentas_api.exception;

public class TarjetaNoEncontradaException extends RecursoNoEncontradoException{
    public TarjetaNoEncontradaException(Long id) {
        super("Tarjeta no encontrada con id: " + id);
    }
}
