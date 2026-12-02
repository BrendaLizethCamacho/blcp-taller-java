package mx.taller.cuentas_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component
public class InicioRunner implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        log.info("Aplicación iniciada correctamente.");
    }
}
