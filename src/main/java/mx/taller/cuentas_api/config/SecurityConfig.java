package mx.taller.cuentas_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    //Recibe un HttpSecurity y devuelve un SecurityFilterChain
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
        //CSRF desactivado
        .csrf(csrf -> csrf.disable())
        // Toda petición autenticada usando authorizeHttpRequests
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        // Autenticación básico usando httpBasic con la configuración withDefaults
        .httpBasic(withDefaults());
        // Construye la cadena con build() y la devuelve
        return http.build();
    }
}
