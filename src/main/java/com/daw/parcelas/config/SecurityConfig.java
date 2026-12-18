package com.daw.parcelas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity // activa @PreAuthorize en controladores y servicios
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Autorización por URL: la primera regla que encaja gana, por eso lo general va al final
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/error").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/img/**", "/favicon.ico").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )

                // 2. Login con formulario propio (plantilla login.html)
                .formLogin(form -> form
                        .loginPage("/login")                       // GET: muestra el formulario
                        .loginProcessingUrl("/login")              // POST: lo procesa Spring Security, no un controlador
                        .defaultSuccessUrl("/", false)  // si venía de una URL protegida, vuelve a ella
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // 3. Logout: invalida la sesión y borra la cookie JSESSIONID
                .logout(logout -> logout
                        .logoutUrl("/logout")                      // solo por POST (con token CSRF)
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .permitAll()
                )

                // 4. Usuario autenticado pero sin permiso -> página propia en vez del 403 genérico
                .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));

        return http.build();
    }

    /** BCrypt: hash lento y con sal aleatoria. Nunca guardar la contraseña en claro ni con MD5/SHA. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
