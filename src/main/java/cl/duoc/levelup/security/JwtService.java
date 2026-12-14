package cl.duoc.levelup.security;

import cl.duoc.levelup.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y verifica los tokens JWT.
 *
 * Un JWT tiene tres partes separadas por puntos: header (algoritmo), payload (datos o
 * "claims": correo, rol, nombre, fechas) y firma. La firma se calcula con HMAC-SHA256 y la
 * clave secreta del servidor: si alguien cambia el rol dentro del token, la firma deja de
 * coincidir y el token se rechaza.
 */
@Service
public class JwtService {
    private final SecretKey clave;
    private final long duracionMs;

    public JwtService(@Value("${app.jwt.secreto}") String secretoBase64,
                      @Value("${app.jwt.expiracion-minutos}") long minutos) {
        // La clave debe tener al menos 256 bits para HS256.
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.duracionMs = minutos * 60_000;
    }

    /** Crea un token firmado para el usuario. */
    public TokenGenerado generar(Usuario usuario) {
        Date ahora = new Date();
        Date vence = new Date(ahora.getTime() + duracionMs);
        String token = Jwts.builder()
                .subject(usuario.getCorreo())          // quién es
                .claim("rol", usuario.getRol())        // qué puede hacer
                .claim("nombre", usuario.getNombre())
                .issuedAt(ahora)                       // cuándo se emitió (iat)
                .expiration(vence)                     // cuándo vence (exp)
                .signWith(clave, Jwts.SIG.HS256)       // firma HMAC-SHA256
                .compact();
        return new TokenGenerado(token, vence.getTime());
    }

    /**
     * Verifica la firma y la fecha de vencimiento y devuelve los datos del token.
     * Lanza JwtException (por ejemplo ExpiredJwtException) si el token no es válido.
     */
    public Claims validar(String token) throws JwtException {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    /** Token y momento de vencimiento (milisegundos desde 1970). */
    public record TokenGenerado(String token, long expiraEn) {
    }
}
