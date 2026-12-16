package ferreteria_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "detalle_boletas")
public class DetalleBoleta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "boleta_id", nullable = false)
  @JsonIgnore
  private Boleta boleta;

  @Column(nullable = false)
  private Long productoId;

  @Column(nullable = false)
  private String productoNombre;

  @Column(nullable = false)
  private Integer cantidad;

  @Column(nullable = false)
  private Integer precioUnitario;

  @Column(nullable = false)
  private Integer subtotal;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Boleta getBoleta() { return boleta; }
  public void setBoleta(Boleta boleta) { this.boleta = boleta; }

  public Long getProductoId() { return productoId; }
  public void setProductoId(Long productoId) { this.productoId = productoId; }

  public String getProductoNombre() { return productoNombre; }
  public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

  public Integer getCantidad() { return cantidad; }
  public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

  public Integer getPrecioUnitario() { return precioUnitario; }
  public void setPrecioUnitario(Integer precioUnitario) { this.precioUnitario = precioUnitario; }

  public Integer getSubtotal() { return subtotal; }
  public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
}