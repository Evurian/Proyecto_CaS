package com.libreria.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libreria.dto.ApiModel.ErrorVista;
import com.libreria.repository.UsuarioRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

@Configuration
public class Seguridad {
    private static final org.slf4j.Logger AUDITORIA = LoggerFactory.getLogger("pliego.accesos");

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService cuentas(UsuarioRepository usuarios) {
        return username -> usuarios.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername()).password(u.getPasswordHash())
                        .roles(u.getRol().name()).disabled(!u.isActivo()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta inexistente"));
    }

    @Bean
    SecurityFilterChain cadena(HttpSecurity http, ObjectMapper json) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/auth/csrf", "/api/estado").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/inicio").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR")
                    .requestMatchers("/api/auth/**", "/api/catalogo/**", "/api/pedidos").authenticated()
                    .anyRequest().denyAll())
            .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
            .requestCache(cache -> cache.disable())
            .formLogin(login -> login.loginProcessingUrl("/api/auth/login")
                    .successHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT))
                    .failureHandler((req, res, error) -> responder(json, res, 401, "CREDENCIALES",
                            "El usuario o la contraseña no son correctos.")))
            .logout(logout -> logout.logoutUrl("/api/auth/logout").deleteCookies("PLIEGO_SESSION")
                    .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT)))
            .exceptionHandling(config -> config
                    .authenticationEntryPoint((req, res, error) -> {
                        auditar(req, 401);
                        responder(json, res, 401, "SESION", "Inicia sesión para continuar.");
                    })
                    .accessDeniedHandler((req, res, error) -> {
                        auditar(req, 403);
                        responder(json, res, 403, "DENEGADO", "Acceso denegado. Si venció la sesión, ingresa de nuevo.");
                    }));
        return http.build();
    }

    private static void auditar(HttpServletRequest request, int estado) {
        if (!request.getServletPath().startsWith("/api/admin/")) return;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var usuario = auth == null ? "anonimo" : auth.getName();
        AUDITORIA.warn("Acceso denegado estado={} metodo={} ruta={} cuenta={}", estado, request.getMethod(),
                request.getServletPath().replaceAll("[\\p{Cntrl}]", ""), usuario);
    }

    private static void responder(ObjectMapper json, HttpServletResponse response, int estado, String codigo,
                                  String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(response.getOutputStream(), new ErrorVista(codigo, mensaje, Map.of()));
    }
}
