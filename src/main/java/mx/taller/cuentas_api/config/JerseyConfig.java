package mx.taller.cuentas_api.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import mx.taller.cuentas_api.resource.CuentaResource;
import mx.taller.cuentas_api.resource.TarjetaResource;
import mx.taller.cuentas_api.exception.mapper.ReglaNegocioExceptionMapper;
import mx.taller.cuentas_api.exception.mapper.RecursoNoEncontradoExceptionMapper;

@Configuration
public class JerseyConfig {
    @Bean
    // Devuelve un ResourceConfig con register(CuentaResource.class)
    public ResourceConfig resourceConfig() {
        ResourceConfig config = new ResourceConfig();
        config.register(CuentaResource.class);
        config.register(RecursoNoEncontradoExceptionMapper.class);
        config.register(ReglaNegocioExceptionMapper.class);   
        config.register(TarjetaResource.class);     
        return config;
    }
}
