package es.gob.sage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Recursos públicos
                .requestMatchers(
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/fonts/**",
                    "/**/*.png",
                    "/**/*.ico"
                ).permitAll()

                // Solo ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // ADMIN y CONSULTOR — rutas de escritura
                .requestMatchers(
                    "/wizard/**",
                    "/nueva-autorizacion/**",
                    "/mantenimiento/modelos/editar",
                    "/mantenimiento/modelos/borrar",
                    "/mantenimiento/permisos/editar",
                    "/mantenimiento/permisos/borrar",
                    "/mantenimiento/vias/editar",
                    "/mantenimiento/vias/borrar",
                    "/mantenimiento/autorizaciones/editar",
                    "/mantenimiento/autorizaciones/borrar"
                ).hasAnyRole("ADMIN", "CONSULTOR")

                // Todo lo demás requiere estar autenticado
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}