package mx.taller.cuentas_api.resource;

import java.net.URI;
import java.util.List;

import org.springframework.stereotype.Component;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import mx.taller.cuentas_api.dto.TarjetaRequestDto;
import mx.taller.cuentas_api.model.Tarjeta;
import mx.taller.cuentas_api.service.TarjetaService;

@Component
@Path("/tarjetas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TarjetaResource {
    private final TarjetaService tarjetaService;

    public TarjetaResource(TarjetaService tarjetaService) {
        this.tarjetaService = tarjetaService;
    }

    @GET
    public List<Tarjeta> listar() {
        return tarjetaService.listaTarjetas();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(tarjetaService.buscarPorId(id)).build();
    }

    @POST
    public Response crear(TarjetaRequestDto tarjetaRequestDto) {
        Tarjeta creada = tarjetaService.crear(
                tarjetaRequestDto.getNumero(),
                tarjetaRequestDto.getTipo(),
                tarjetaRequestDto.getLimite());
        return Response.created(URI.create("/tarjetas/" + creada.getId()))
                .entity(creada)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, TarjetaRequestDto tarjetaRequestDto) {
        Tarjeta actualizada = tarjetaService.actualizar(
                id,
                tarjetaRequestDto.getTipo(),
                tarjetaRequestDto.getLimite());
        return Response.ok(actualizada).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        tarjetaService.eliminar(id);
        return Response.noContent().build();
    }
}
