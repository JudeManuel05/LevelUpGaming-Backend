package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Usuario;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RepositorioUsuarios extends MongoRepository<Usuario, String> {
    boolean existsByCorreo(String correo);

    boolean existsByRut(String rut);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByRol(String rol);
}
