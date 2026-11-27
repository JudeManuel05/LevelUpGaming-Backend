package cl.duoc.levelup.controller;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.service.UsuariosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de usuarios (colección "usuarios" en MongoDB).
 *
 * GET    /api/usuarios        lista los usuarios registrados (sin contraseñas)
 * POST   /api/usuarios        registra un usuario desde el formulario de la tienda
 * DELETE /api/usuarios/{id}   elimina un usuario (panel Admin)
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Cuentas creadas en el formulario de registro")
public class UsuariosController {
    private final UsuariosService servicio;

    public UsuariosController(UsuariosService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar los usuarios",
            description = "Devuelve los usuarios del más reciente al más antiguo. La contraseña nunca se incluye.")
    @GetMapping
    public List<Usuario> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Registrar un usuario",
            description = "Valida los datos, revisa que el correo y el RUT no existan y guarda la contraseña encriptada.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo o el RUT ya están registrados")
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Usuario datos) {
        String error = servicio.validar(datos);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }
        String duplicado = servicio.buscarDuplicado(datos);
        if (duplicado != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", duplicado));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(datos));
    }

    @Operation(summary = "Eliminar un usuario")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        return servicio.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
