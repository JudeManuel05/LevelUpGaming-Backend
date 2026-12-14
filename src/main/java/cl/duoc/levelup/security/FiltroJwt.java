package cl.duoc.levelup.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Se ejecuta antes de cada petición. Si trae el header "Authorization: Bearer <token>"
 * y el token es válido, deja al usuario autenticado con su rol (ROLE_ADMIN o ROLE_CLIENTE).
 * Si no trae token o es inválido, la petición sigue sin usuario y Spring Security decide:
 * las rutas públicas responden normal y las protegidas responden 401.
 */
public class FiltroJwt extends OncePerRequestFilter {
    /** Atributo con el motivo del rechazo, para mostrarlo en la respuesta 401. */
    public static final String ATRIBUTO_ERROR = "levelup.errorJwt";

    private final JwtService jwtService;

    public FiltroJwt(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        String cabecera = peticion.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            try {
                Claims datos = jwtService.validar(cabecera.substring(7));
                String rol = datos.get("rol", String.class);
                // Spring Security usa el prefijo ROLE_ para hasRole("ADMIN").
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        datos.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            } catch (ExpiredJwtException e) {
                peticion.setAttribute(ATRIBUTO_ERROR, "La sesión expiró. Vuelve a iniciar sesión.");
            } catch (JwtException | IllegalArgumentException e) {
                peticion.setAttribute(ATRIBUTO_ERROR, "Token inválido.");
            }
        }
        cadena.doFilter(peticion, respuesta);
    }
}
