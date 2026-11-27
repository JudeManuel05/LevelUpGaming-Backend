package cl.duoc.levelup.service;

import cl.duoc.levelup.model.Producto;
import cl.duoc.levelup.repository.RepositorioProductos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/** Lógica de negocio del catálogo: el controlador nunca habla directo con Mongo. */
@Service
public class ProductosService {
    private final RepositorioProductos repositorio;

    public ProductosService(RepositorioProductos repositorio) {
        this.repositorio = repositorio;
    }

    public List<Producto> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Optional<Producto> buscar(int id) {
        return repositorio.buscarPorId(id);
    }

    public Producto crear(Producto datos) {
        // El nuevo id es el mayor existente + 1 (misma regla que tenía el panel Admin).
        int siguienteId = repositorio.findTopByOrderByIdDesc().map(p -> p.getId() + 1).orElse(1);
        datos.set_id(null);
        datos.setId(siguienteId);
        if (datos.getImagen() == null) {
            datos.setImagen("");
        }
        return repositorio.save(datos);
    }

    public Optional<Producto> actualizar(int id, Producto datos) {
        return repositorio.buscarPorId(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setCategoria(datos.getCategoria());
            existente.setMarca(datos.getMarca());
            existente.setPrecio(datos.getPrecio());
            existente.setStock(datos.getStock());
            if (datos.getImagen() != null) {
                existente.setImagen(datos.getImagen());
            }
            return repositorio.save(existente);
        });
    }

    public boolean eliminar(int id) {
        Optional<Producto> producto = repositorio.buscarPorId(id);
        producto.ifPresent(repositorio::delete);
        return producto.isPresent();
    }

    /** Reglas de negocio mínimas. Devuelve el mensaje de error o null si es válido. */
    public String validar(Producto datos) {
        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (datos.getMarca() == null || datos.getMarca().isBlank()) {
            return "La marca es obligatoria.";
        }
        if (datos.getCategoria() == null || datos.getCategoria().isBlank()) {
            return "La categoría es obligatoria.";
        }
        if (datos.getPrecio() < 1) {
            return "El precio debe ser mayor a 0.";
        }
        if (datos.getStock() < 0) {
            return "El stock no puede ser negativo.";
        }
        return null;
    }
}
