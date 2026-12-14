package cl.duoc.levelup.service;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.RepositorioUsuarios;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Reglas de negocio de los usuarios: validación, duplicados y encriptación de la clave. */
@Service
public class UsuariosService {
    // Las mismas reglas que valida el formulario de la tienda (Evaluación 1).
    private static final String PATRON_RUT = "[0-9]{7,8}-[0-9kK]";
    private static final String PATRON_TELEFONO = "[0-9]{9}";
    private static final String PATRON_CORREO = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";

    private final RepositorioUsuarios repositorio;
    // BCrypt (bean de ConfiguracionSeguridad): genera un hash distinto cada vez y no se
    // puede revertir a la clave original. El mismo encoder verifica la clave en el login.
    private final PasswordEncoder encriptador;

    public UsuariosService(RepositorioUsuarios repositorio, PasswordEncoder encriptador) {
        this.repositorio = repositorio;
        this.encriptador = encriptador;
    }

    public List<Usuario> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "fechaRegistro"));
    }

    /** Devuelve el mensaje de error o null si los datos son válidos. */
    public String validar(Usuario datos) {
        if (datos.getNombre() == null || datos.getNombre().trim().length() < 3) {
            return "El nombre debe tener al menos 3 letras.";
        }
        if (datos.getRut() == null || !datos.getRut().matches(PATRON_RUT)) {
            return "El RUT debe ir sin puntos y con guion. Ej: 12345678-9";
        }
        if (datos.getTelefono() == null || !datos.getTelefono().matches(PATRON_TELEFONO)) {
            return "El teléfono debe tener 9 números. Ej: 912345678";
        }
        if (datos.getCorreo() == null || !datos.getCorreo().matches(PATRON_CORREO)) {
            return "El correo debe tener @ y un punto. Ej: juan@gmail.com";
        }
        if (datos.getClave() == null || datos.getClave().length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        return null;
    }

    /** Devuelve un mensaje si el correo o el RUT ya están registrados; si no, null. */
    public String buscarDuplicado(Usuario datos) {
        if (repositorio.existsByCorreo(datos.getCorreo().trim().toLowerCase())) {
            return "Ya existe una cuenta con ese correo.";
        }
        if (repositorio.existsByRut(datos.getRut().toUpperCase())) {
            return "Ya existe una cuenta con ese RUT.";
        }
        return null;
    }

    public Usuario registrar(Usuario datos) {
        datos.setId(null);
        datos.setNombre(datos.getNombre().trim());
        datos.setCorreo(datos.getCorreo().trim().toLowerCase());
        datos.setRut(datos.getRut().toUpperCase());
        // Nunca se guarda la contraseña original: solo su hash BCrypt.
        datos.setClave(encriptador.encode(datos.getClave()));
        datos.setRol("CLIENTE");
        datos.setFechaRegistro(Instant.now());
        return repositorio.save(datos);
    }

    public Optional<Usuario> buscar(String id) {
        return repositorio.findById(id);
    }

    public boolean eliminar(String id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }
}
