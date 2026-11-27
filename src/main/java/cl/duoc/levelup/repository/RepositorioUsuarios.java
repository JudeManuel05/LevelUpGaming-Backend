package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Acceso a la colección "usuarios". Spring Data crea las consultas a partir del nombre
 * del método: existsByCorreo busca un documento con ese correo.
 */
public interface RepositorioUsuarios extends MongoRepository<Usuario, String> {

    boolean existsByCorreo(String correo);

    boolean existsByRut(String rut);
}
