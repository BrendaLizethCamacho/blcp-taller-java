package mx.taller.cuentas_api.resource;

import org.springframework.stereotype.Component;
import mx.taller.cuentas_api.service.CuentaService;
import mx.taller.cuentas_api.model.Cuenta;
import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Component
@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuentaResource {
    //Recibe la interfaz CuentaService por constructor
    private final CuentaService cuentaService;

    public CuentaResource(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    //Método listar() con @GET
    @GET
    public List<Cuenta> listar() {
        return cuentaService.listar();
    }
}
