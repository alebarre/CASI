package br.com.casi.models.individuo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "individuos")
public class Individuo {

  @Id
  @GeneratedValue
  private UUID id;

  @Column(name = "cod_sigas", nullable = false, unique = true, length = 50)
  private String codSigas;

  @Column(nullable = false)
  private String nome;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Sexo sexo;

  @Column(name = "data_nascimento", nullable = false)
  private LocalDate dataNascimento;

  @Column(nullable = false)
  private String nacao = "Angola";

  private String provincia;

  @Column(nullable = false)
  private String municipio;

  private String comuna;
  private String aldeia;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @PrePersist
  void prePersist() {
    if (createdAt == null) createdAt = OffsetDateTime.now();
    if (updatedAt == null) updatedAt = OffsetDateTime.now();
    if (nacao == null || nacao.isBlank()) nacao = "Angola";
  }

  @PreUpdate
  void preUpdate() {
    updatedAt = OffsetDateTime.now();
    if (nacao == null || nacao.isBlank()) nacao = "Angola";
  }

  public UUID getId() { return id; }
  public String getCodSigas() { return codSigas; }
  public void setCodSigas(String codSigas) { this.codSigas = codSigas; }
  public String getNome() { return nome; }
  public void setNome(String nome) { this.nome = nome; }
  public Sexo getSexo() { return sexo; }
  public void setSexo(Sexo sexo) { this.sexo = sexo; }
  public LocalDate getDataNascimento() { return dataNascimento; }
  public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
  public String getNacao() { return nacao; }
  public void setNacao(String nacao) { this.nacao = nacao; }
  public String getProvincia() { return provincia; }
  public void setProvincia(String provincia) { this.provincia = provincia; }
  public String getMunicipio() { return municipio; }
  public void setMunicipio(String municipio) { this.municipio = municipio; }
  public String getComuna() { return comuna; }
  public void setComuna(String comuna) { this.comuna = comuna; }
  public String getAldeia() { return aldeia; }
  public void setAldeia(String aldeia) { this.aldeia = aldeia; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
