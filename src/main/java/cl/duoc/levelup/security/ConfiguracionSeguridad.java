package cl.duoc.levelup.security;

import cl.duoc.levelup.repository.RepositorioUsuarios;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Reglas de acceso de la API.
 *
 * Público:        ver productos, registrarse, iniciar sesión y Swagger.
 * Con sesión:     /api/auth/me y /api/auth/refresh (cualquier rol).
 * Solo ADMIN:     crear, editar y eliminar productos; ver y eliminar usuarios.
 *
 * La API es "stateless": no guarda sesiones en el servidor. Cada petición se autentica
 * con el token JWT que envía el frontend.
 */
@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                // CSRF protege formularios con cookies de sesión; con JWT en el header no aplica.
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers("/api/productos", "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        // Sin token, token vencido o inválido → 401 Unauthorized.
                        .authenticationEntryPoint((peticion, respuesta, ex) -> responder(respuesta, 401,
                                mensaje(peticion, "Debes iniciar sesión para usar esta función.")))
                        // Token válido pero sin el rol necesario → 403 Forbidden.
                        .accessDeniedHandler((peticion, respuesta, ex) -> responder(respuesta, 403,
                                "No tienes permisos para esta acción. Se requiere el rol ADMIN.")))
                // El filtro JWT se ejecuta antes del filtro estándar de usuario y contraseña.
                .addFilterBefore(new FiltroJwt(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** BCrypt: hash con sal para guardar y comparar contraseñas. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Le indica a Spring Security cómo buscar un usuario por su correo en MongoDB. */
    @Bean
    public UserDetailsService userDetailsService(RepositorioUsuarios repositorio) {
        return correo -> repositorio.findByCorreo(correo.trim().toLowerCase())
                .map(u -> User.withUsername(u.getCorreo()).password(u.getClave()).roles(u.getRol()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    /** Compara correo y contraseña (con BCrypt) usando el UserDetailsService de arriba. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }

    private static String mensaje(HttpServletRequest peticion, String porDefecto) {
        Object motivo = peticion.getAttribute(FiltroJwt.ATRIBUTO_ERROR);
        return motivo != null ? motivo.toString() : porDefecto;
    }

    private static void responder(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write("{\"error\":\"" + mensaje.replace("\"", "'") + "\"}");
    }
}
