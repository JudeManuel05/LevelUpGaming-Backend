package cl.duoc.levelup.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento de la colección "usuarios" en MongoDB.
 * Se crea desde el formulario "Crea tu cuenta" de la tienda.
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "usuarios")
public class Usuario {
    // Mongo genera el _id (ObjectId) y Spring lo entrega como texto en el campo "id".
    @Id
    @Schema(description = "Identificador generado por MongoDB", example = "674a1c2f9b1e8a3d5c7f0a12",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Nombre completo (mínimo 3 caracteres)", example = "Juan Pérez")
    private String nombre;

    @Schema(description = "RUT sin puntos y con guion", example = "12345678-9")
    private String rut;

    @Schema(description = "Teléfono de 9 números", example = "912345678")
    private String telefono;

    @Schema(description = "Correo electrónico (único)", example = "juan@gmail.com")
    private String correo;

    // WRITE_ONLY: se recibe al registrarse, pero nunca se devuelve en las respuestas.
    // En Mongo se guarda el hash BCrypt, no la contraseña original.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "Contraseña (mínimo 6 caracteres). Se guarda encriptada con BCrypt",
            example = "secreto1", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String clave;

    @Schema(description = "Rol del usuario", example = "CLIENTE", accessMode = Schema.AccessMode.READ_ONLY)
    private String rol;

    @Schema(description = "Fecha y hora del registro", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant fechaRegistro;
}
