package cl.duoc.levelup.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Documento de la colección "productos" en MongoDB.
 * Cada campo se guarda en Mongo y se devuelve como JSON en la API.
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "productos")
public class Producto {
    // _id es el identificador interno que Mongo crea automáticamente (ObjectId).
    // @JsonIgnore lo oculta en la respuesta: el frontend usa el campo "id" numérico.
    @Id
    @JsonIgnore
    private ObjectId _id;

    @Schema(description = "Identificador del producto", example = "1")
    @Field("id")
    private int id;

    @Schema(description = "Nombre que se muestra en la tienda", example = "Mouse Gamer Logitech G502")
    private String nombre;

    @Schema(description = "Categoría del catálogo", example = "Periféricos")
    private String categoria;

    @Schema(description = "Marca del producto", example = "Logitech")
    private String marca;

    @Schema(description = "Precio entero en pesos chilenos (CLP)", example = "29990")
    private int precio;

    @Schema(description = "Unidades disponibles. 3 o menos es stock crítico", example = "15")
    private int stock;

    @Schema(description = "Ruta o URL de la imagen", example = "/productos/mouse.svg")
    private String imagen;
}
