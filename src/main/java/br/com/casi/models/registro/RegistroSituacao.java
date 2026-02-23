package br.com.casi.models.registro;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "registro_situacoes")
public class RegistroSituacao {

  @Id @GeneratedValue
  private UUID id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "registro_id", nullable = false)
  private Registro registro;

  @Column(nullable = false)
  private int ordem;

  @Column(nullable = false, length = 255)
  private String descricao;

  @Column(length = 120)
  private String area;

  public UUID getId() { return id; }
  public Registro getRegistro() { return registro; }
  public void setRegistro(Registro registro) { this.registro = registro; }
  public int getOrdem() { return ordem; }
  public void setOrdem(int ordem) { this.ordem = ordem; }
  public String getDescricao() { return descricao; }
  public void setDescricao(String descricao) { this.descricao = descricao; }
  public String getArea() { return area; }
  public void setArea(String area) { this.area = area; }
}
