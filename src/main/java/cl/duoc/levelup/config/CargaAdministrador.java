package cl.duoc.levelup.config;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.RepositorioUsuarios;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea la cuenta del administrador único al arrancar, solo si todavía no existe ningún ADMIN.
 * El registro público siempre asigna el rol CLIENTE y ningún endpoint crea administradores,
 * así que solo esta persona puede gestionar el inventario y los usuarios.
 */
@Component
public class CargaAdministrador implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargaAdministrador.class);

    private final RepositorioUsuarios repositorio;
    private final PasswordEncoder encriptador;
    private final String nombre;
    private final String correo;
    private final String clave;

    public CargaAdministrador(RepositorioUsuarios repositorio, PasswordEncoder encriptador,
                              @Value("${app.admin.nombre}") String nombre,
                              @Value("${app.admin.correo}") String correo,
                              @Value("${app.admin.clave}") String clave) {
        this.repositorio = repositorio;
        this.encriptador = encriptador;
        this.nombre = nombre;
        this.correo = correo.trim().toLowerCase();
        this.clave = clave;
    }

    @Override
    public void run(String... args) {
        if (repositorio.existsByRol("ADMIN")) {
            log.info("La cuenta de administrador ya existe.");
            return;
        }
        if (repositorio.existsByCorreo(correo)) {
            log.warn("No se creó el administrador: el correo {} ya pertenece a un cliente.", correo);
            return;
        }
        Usuario admin = new Usuario();
        admin.setNombre(nombre);
        admin.setCorreo(correo);
        admin.setRut("11111111-1");
        admin.setTelefono("900000000");
        admin.setClave(encriptador.encode(clave));
        admin.setRol("ADMIN");
        admin.setFechaRegistro(Instant.now());
        repositorio.save(admin);
        log.info("Se creó la cuenta de administrador {}.", correo);
    }
}
