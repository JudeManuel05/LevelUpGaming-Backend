package cl.duoc.levelup.controller;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.RepositorioUsuarios;
import cl.duoc.levelup.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticación con JWT.
 *
 * POST /api/auth/login     correo + contraseña → token JWT (público)
 * POST /api/auth/refresh   token vigente → token nuevo con más tiempo (renovación)
 * GET  /api/auth/me        datos del usuario dueño del token (verificación)
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión, renovación y verificación del token JWT")
public class AuthController {
    private final AuthenticationManager autenticador;
    private final RepositorioUsuarios usuarios;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager autenticador, RepositorioUsuarios usuarios, JwtService jwtService) {
        this.autenticador = autenticador;
        this.usuarios = usuarios;
        this.jwtService = jwtService;
    }

    @Schema(description = "Credenciales de inicio de sesión")
    public record SolicitudLogin(
            @Schema(example = "juan@gmail.com") String correo,
            @Schema(example = "secreto1") String clave) {
    }

    @Schema(description = "Token emitido y datos del usuario (sin contraseña)")
    public record RespuestaLogin(
            @Schema(description = "JWT firmado (HS256)") String token,
            @Schema(example = "Bearer") String tipo,
            @Schema(description = "Vencimiento en milisegundos desde 1970") long expiraEn,
            Usuario usuario) {
    }

    @Operation(summary = "Iniciar sesión",
            description = "Compara la contraseña con el hash BCrypt guardado y, si coincide, entrega un JWT con el correo, el rol y el vencimiento.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada")
    @ApiResponse(responseCode = "400", description = "Faltan el correo o la contraseña")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody SolicitudLogin datos) {
        if (datos == null || vacio(datos.correo()) || vacio(datos.clave())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ingresa tu correo y tu contraseña."));
        }
        String correo = datos.correo().trim().toLowerCase();
        try {
            // Spring Security busca el usuario y compara la clave con BCrypt.
            autenticador.authenticate(new UsernamePasswordAuthenticationToken(correo, datos.clave()));
        } catch (AuthenticationException e) {
            // Mismo mensaje si el correo no existe o la clave es incorrecta: no revela qué falló.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Correo o contraseña incorrectos."));
        }
        Usuario usuario = usuarios.findByCorreo(correo).orElseThrow();
        return ResponseEntity.ok(respuesta(usuario));
    }

    @Operation(summary = "Renovar el token",
            description = "Con un token vigente entrega uno nuevo con el plazo completo. El frontend lo llama antes de que el token venza.")
    @ApiResponse(responseCode = "200", description = "Token renovado")
    @ApiResponse(responseCode = "401", description = "Sin token, o token vencido o inválido")
    @PostMapping("/refresh")
    public ResponseEntity<?> renovar(Authentication autenticacion) {
        return usuarios.findByCorreo(autenticacion.getName())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(respuesta(u)))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "La cuenta ya no existe.")));
    }

    @Operation(summary = "Usuario de la sesión",
            description = "Verifica el token y devuelve los datos actuales del usuario. El frontend lo usa al recargar la página.")
    @ApiResponse(responseCode = "200", description = "Token válido")
    @ApiResponse(responseCode = "401", description = "Sin token, o token vencido o inválido")
    @GetMapping("/me")
    public ResponseEntity<?> yo(Authentication autenticacion) {
        return usuarios.findByCorreo(autenticacion.getName())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "La cuenta ya no existe.")));
    }

    private RespuestaLogin respuesta(Usuario usuario) {
        JwtService.TokenGenerado token = jwtService.generar(usuario);
        return new RespuestaLogin(token.token(), "Bearer", token.expiraEn(), usuario);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
