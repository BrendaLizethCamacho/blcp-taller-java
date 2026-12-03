package mx.taller.cuentas_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import mx.taller.cuentas_api.service.NumeroCuentaService;

@Slf4j 
@Component
public class InicioRunner implements CommandLineRunner {
    
    private final NumeroCuentaService numeroCuentaService;

    public InicioRunner(NumeroCuentaService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Aplicación iniciada correctamente.");
        log.info("Siguiente número de cuenta: {}", numeroCuentaService.siguiente());
    }
}
