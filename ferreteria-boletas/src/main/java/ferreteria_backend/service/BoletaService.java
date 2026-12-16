package ferreteria_backend.service;

import ferreteria_backend.dto.CompraRequest;
import ferreteria_backend.dto.ItemCompraRequest;
import ferreteria_backend.dto.ProductoDto;
import ferreteria_backend.exception.RecursoNoEncontradoException;
import ferreteria_backend.model.Boleta;
import ferreteria_backend.model.DetalleBoleta;
import ferreteria_backend.repository.BoletaRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class BoletaService {
  @Autowired
  private BoletaRepository boletaRepository;

  @Value("${app.services.productos.url:http://localhost:8083/api/v1/productos}")
  private String productosUrl;

  private final RestTemplate restTemplate = new RestTemplate();

  public List<Boleta> listarTodas() {
    return boletaRepository.findAll();
  }

  public Boleta buscar(Long id) {
    return boletaRepository.findById(id).orElseThrow(() ->
      new RecursoNoEncontradoException("Boleta/Orden no encontrada: " + id));
  }

  public List<Boleta> listarPorCliente(String correo) {
    return boletaRepository.findByClienteCorreoIgnoreCase(correo);
  }

  @Transactional
  public Boleta generarCompra(String clienteCorreo, CompraRequest request) {
    Boleta boleta = new Boleta();
    boleta.setClienteCorreo(clienteCorreo);
    boleta.setFecha(LocalDateTime.now());

    HttpHeaders headers = obtenerHeadersConToken();
    HttpEntity<Void> getEntity = new HttpEntity<>(headers);

    int totalGeneral = 0;

    for (ItemCompraRequest item : request.items()) {
      ProductoDto producto;
      try {
        producto = restTemplate.exchange(
          productosUrl + "/" + item.productoId(),
          HttpMethod.GET,
          getEntity,
          ProductoDto.class
        ).getBody();
      } catch (HttpClientErrorException.NotFound e) {
        throw new RecursoNoEncontradoException("Producto no encontrado: " + item.productoId());
      }

      if (producto == null) {
        throw new RecursoNoEncontradoException("Producto no encontrado: " + item.productoId());
      }

      if (producto.getStock() < item.cantidad()) {
        throw new IllegalArgumentException("Stock insuficiente para: " + producto.getNombre());
      }

      // Descontar stock en ferreteria-productos vía HTTP
      producto.setStock(producto.getStock() - item.cantidad());
      HttpEntity<ProductoDto> putEntity = new HttpEntity<>(producto, headers);
      restTemplate.exchange(
        productosUrl + "/" + item.productoId(),
        HttpMethod.PUT,
        putEntity,
        ProductoDto.class
      );

      int subtotal = producto.getPrecio() * item.cantidad();
      totalGeneral += subtotal;

      DetalleBoleta detalle = new DetalleBoleta();
      detalle.setBoleta(boleta);
      detalle.setProductoId(producto.getId());
      detalle.setProductoNombre(producto.getNombre());
      detalle.setCantidad(item.cantidad());
      detalle.setPrecioUnitario(producto.getPrecio());
      detalle.setSubtotal(subtotal);

      boleta.getDetalles().add(detalle);
    }

    boleta.setTotal(totalGeneral);
    return boletaRepository.save(boleta);
  }

  private HttpHeaders obtenerHeadersConToken() {
    HttpHeaders headers = new HttpHeaders();
    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attrs != null) {
      HttpServletRequest req = attrs.getRequest();
      String authHeader = req.getHeader("Authorization");
      if (authHeader != null && !authHeader.isBlank()) {
        headers.set("Authorization", authHeader);
      }
    }
    return headers;
  }
}