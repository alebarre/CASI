package br.com.casi.models.registro;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "registro_vulnerabilidades")
public class RegistroVulnerabilidade {

  @Id @GeneratedValue
  private UUID id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "registro_id", nullable = false)
  private Registro registro;

  @Column(nullable = false, length = 255)
  private String vulnerabilidade;

  public UUID getId() { return id; }
  public Registro getRegistro() { return registro; }
  public void setRegistro(Registro registro) { this.registro = registro; }
  public String getVulnerabilidade() { return vulnerabilidade; }
  public void setVulnerabilidade(String vulnerabilidade) { this.vulnerabilidade = vulnerabilidade; }
}
