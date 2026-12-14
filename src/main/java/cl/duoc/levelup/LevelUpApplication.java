package cl.duoc.levelup;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "API de LevelUP Gaming",
        description = "API REST de la tienda gamer LevelUP Gaming. Los productos se guardan en MongoDB Atlas. "
                + "Para las rutas protegidas: POST /api/auth/login, copia el token y presiona Authorize.",
        version = "1.0"),
        security = @SecurityRequirement(name = "bearerAuth"))
// Agrega el botón "Authorize" en Swagger para enviar el header Authorization: Bearer <token>.
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class LevelUpApplication {
    public static void main(String[] args) {
        // Spring inicia el servidor HTTP (puerto 8081) y detecta los componentes del paquete.
        SpringApplication.run(LevelUpApplication.class, args);
    }
}
