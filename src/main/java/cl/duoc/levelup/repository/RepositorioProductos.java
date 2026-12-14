package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Producto;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface RepositorioProductos extends MongoRepository<Producto, ObjectId> {
    @Query("{ 'id': ?0 }")
    Optional<Producto> buscarPorId(int id);

    Optional<Producto> findTopByOrderByIdDesc();
}
