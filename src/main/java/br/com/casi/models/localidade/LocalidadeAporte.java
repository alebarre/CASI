package br.com.casi.models.localidade;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "localidades_aportes")
public class LocalidadeAporte {

  @Id @GeneratedValue
  private UUID id;

  @Column(nullable = false, length = 150)
  private String provincia;

  @Column(nullable = false, length = 150)
  private String municipio;

  @Column(length = 150)
  private String comuna;

  @Column(length = 150)
  private String aldeia;

  public UUID getId() { return id; }
  public String getProvincia() { return provincia; }
  public void setProvincia(String provincia) { this.provincia = provincia; }
  public String getMunicipio() { return municipio; }
  public void setMunicipio(String municipio) { this.municipio = municipio; }
  public String getComuna() { return comuna; }
  public void setComuna(String comuna) { this.comuna = comuna; }
  public String getAldeia() { return aldeia; }
  public void setAldeia(String aldeia) { this.aldeia = aldeia; }
}
