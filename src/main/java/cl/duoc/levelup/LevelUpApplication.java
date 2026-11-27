package cl.duoc.levelup;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "API de LevelUP Gaming",
        description = "API REST de la tienda gamer LevelUP Gaming. Los productos se guardan en MongoDB Atlas.",
        version = "1.0"))
public class LevelUpApplication {
    public static void main(String[] args) {
        // Spring inicia el servidor HTTP (puerto 8081) y detecta los componentes del paquete.
        SpringApplication.run(LevelUpApplication.class, args);
    }
}
