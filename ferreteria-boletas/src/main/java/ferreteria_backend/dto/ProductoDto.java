package ferreteria_backend.dto;

public class ProductoDto {
  private Long id;
  private String codigo;
  private String nombre;
  private String descripcion;
  private String imagen;
  private Integer precio;
  private Integer stock;
  private Long categoriaId;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getCodigo() { return codigo; }
  public void setCodigo(String codigo) { this.codigo = codigo; }

  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }

  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

  public String getImagen() { return imagen; }
  public void setImagen(String imagen) { this.imagen = imagen; }

  public Integer getPrecio() { return precio; }
  public void setPrecio(Integer precio) { this.precio = precio; }

  public Integer getStock() { return stock; }
  public void setStock(Integer stock) { this.stock = stock; }

  public Long getCategoriaId() { return categoriaId; }
  public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
}