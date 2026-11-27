package cl.duoc.levelup.config;

import cl.duoc.levelup.model.Producto;
import cl.duoc.levelup.repository.RepositorioProductos;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Al arrancar, si la colección "productos" de Mongo está vacía, inserta los productos
 * de src/main/resources/data/productos.json. Si ya hay datos, no toca nada.
 * Así la primera vez que conectas a Atlas el catálogo queda cargado automáticamente.
 */
@Component
public class CargaInicialDatos implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargaInicialDatos.class);

    private final RepositorioProductos repositorio;
    private final ObjectMapper mapper;

    public CargaInicialDatos(RepositorioProductos repositorio, ObjectMapper mapper) {
        this.repositorio = repositorio;
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) throws Exception {
        long cantidad = repositorio.count();
        if (cantidad > 0) {
            log.info("MongoDB ya tiene {} productos; no se cargan datos iniciales.", cantidad);
            return;
        }
        try (InputStream json = new ClassPathResource("data/productos.json").getInputStream()) {
            List<Producto> productos = mapper.readValue(json, new TypeReference<List<Producto>>() {});
            repositorio.saveAll(productos);
            log.info("Se insertaron {} productos iniciales en MongoDB.", productos.size());
        }
    }
}
