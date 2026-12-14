package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Usuario;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Acceso a la colección "usuarios". Spring Data crea las consultas a partir del nombre
 * del método: existsByCorreo busca un documento con ese correo.
 */
public interface RepositorioUsuarios extends MongoRepository<Usuario, String> {

    boolean existsByCorreo(String correo);

    boolean existsByRut(String rut);

    // Inicio de sesión: busca la cuenta por su correo (único).
    Optional<Usuario> findByCorreo(String correo);

    // Permite comprobar si ya existe el administrador.
    boolean existsByRol(String rol);
}
