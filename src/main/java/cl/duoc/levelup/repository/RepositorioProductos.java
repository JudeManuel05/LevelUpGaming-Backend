package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Producto;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

/**
 * Acceso a la colección "productos". MongoRepository ya trae findAll, save, delete y count.
 */
public interface RepositorioProductos extends MongoRepository<Producto, ObjectId> {

    // Busca por el campo "id" numérico (no por el _id interno de Mongo).
    @Query("{ 'id': ?0 }")
    Optional<Producto> buscarPorId(int id);

    // Devuelve el producto con el id más alto, para calcular el siguiente id.
    Optional<Producto> findTopByOrderByIdDesc();
}
