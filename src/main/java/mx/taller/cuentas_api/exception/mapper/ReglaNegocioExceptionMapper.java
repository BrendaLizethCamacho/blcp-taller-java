package mx.taller.cuentas_api.exception.mapper;

import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import mx.taller.cuentas_api.dto.ErrorDto;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.ReglaNegocioException;

@Provider
public class ReglaNegocioExceptionMapper implements ExceptionMapper<ReglaNegocioException> {

    @Override
    public Response toResponse(ReglaNegocioException exception) {
    /** Un dato inválido es 400; cualquier otra regla de negocio violada es 409. */
        Response.Status status = exception instanceof DatoInvalidoException 
        ? Response.Status.BAD_REQUEST 
        : Response.Status.CONFLICT;
        
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(ErrorDto.codigoDe(exception), exception.getMessage()))
                .build();

    }
}
