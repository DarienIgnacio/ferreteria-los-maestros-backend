package ferreteria_backend.service;

import ferreteria_backend.exception.RecursoNoEncontradoException;
import ferreteria_backend.model.Producto;
import ferreteria_backend.repository.ProductoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class ProductoService {
  @Autowired
  private ProductoRepository repository;

  @Value("${app.services.categorias.url:http://localhost:8082/api/v1/categorias}")
  private String categoriasUrl;

  private final RestTemplate restTemplate = new RestTemplate();

  public List<Producto> listar() {
    return repository.findAll();
  }

  public Producto buscar(Long id) {
    return repository.findById(id).orElseThrow(() ->
      new RecursoNoEncontradoException("Producto no encontrado: " + id));
  }

  public Producto guardar(Producto producto) {
    if (repository.existsByCodigoIgnoreCase(producto.getCodigo())) {
      throw new IllegalArgumentException("Ya existe un producto con el código: " + producto.getCodigo());
    }
    validarCategoriaExiste(producto.getCategoriaId());
    return repository.save(producto);
  }

  public Producto actualizar(Long id, Producto datos) {
    Producto actual = buscar(id);
    validarCategoriaExiste(datos.getCategoriaId());
    actual.setNombre(datos.getNombre());
    actual.setDescripcion(datos.getDescripcion());
    actual.setPrecio(datos.getPrecio());
    actual.setStock(datos.getStock());
    actual.setImagen(datos.getImagen());
    actual.setCategoriaId(datos.getCategoriaId());
    return repository.save(actual);
  }

  public void eliminar(Long id) {
    repository.delete(buscar(id));
  }

  private void validarCategoriaExiste(Long categoriaId) {
    if (categoriaId == null) {
      throw new IllegalArgumentException("La categoría es obligatoria");
    }
    try {
      restTemplate.getForObject(categoriasUrl + "/" + categoriaId, Object.class);
    } catch (HttpClientErrorException.NotFound e) {
      throw new RecursoNoEncontradoException("Categoría no encontrada: " + categoriaId);
    }
  }
}