package mx.taller.cuentas_api.resource;
import org.springframework.stereotype.Component;
import java.net.URI;
import mx.taller.cuentas_api.service.CuentaService;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.dto.CuentaRequestDto;
import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

//Función: Responde a lo que pide el usuario mediante endpoints REST para la gestión de cuentas
//Front-end

@Component
@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuentaResource {
    //Recibe la interfaz CuentaService por constructor
    private final CuentaService cuentaService;

    //Inyección de la interfaz CuentaService por el constructor
    public CuentaResource(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    //Método listar() con @GET
    @GET
    public List<Cuenta> listar() {
        return cuentaService.listar();
    }

    @GET
    @Path("/{id}")
    public Response consultar(@PathParam("id") Long id) {
        return Response.ok(cuentaService.consultar(id)).build();
    }

    @POST
    //Recibe CuentaRequestDto y llama al servicio con su titular y su saldo inicial
    public Response abrir(CuentaRequestDto cuentaRequestDto) {
        Cuenta cuenta = cuentaService.abrir(cuentaRequestDto.getTitular(), cuentaRequestDto.getSaldoInicial());
        //Responde 201 con Response.created(...)
        // La URI se arma con URI.create
        // La cuenta va como entity
        URI uri = URI.create("/cuentas/" + cuenta.getId());
        return Response.created(uri).entity(cuenta).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizarTitular(@PathParam("id") Long id, CuentaRequestDto cuentaRequestDto) {
        Cuenta cuenta = cuentaService.actualizarTitular(id, cuentaRequestDto.getTitular());
        return Response.ok(cuenta).build();
    }

    @DELETE
    @Path("/{id}")
    public Response cerrar(@PathParam("id") Long id) {
        cuentaService.cerrar(id);
        return Response.noContent().build();
    }
}
