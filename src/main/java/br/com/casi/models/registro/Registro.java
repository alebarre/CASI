package br.com.casi.models.registro;

import br.com.casi.models.individuo.Individuo;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "registros")
public class Registro {

  @Id
  @GeneratedValue
  private UUID id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "individuo_id", nullable = false)
  private Individuo individuo;

  @Column(name = "data_registro", nullable = false)
  private LocalDate dataRegistro;

  @Column(nullable = false, length = 120)
  private String tipo;

  @Column(nullable = false, length = 120)
  private String status;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private OrigemRegistro origem = OrigemRegistro.UNKNOWN;

  @Column(name = "responsavel_nome")
  private String responsavelNome;

  @Enumerated(EnumType.STRING)
  @Column(name = "responsavel_tipo", length = 20)
  private TipoResponsavel responsavelTipo;

  @Column(columnDefinition = "text")
  private String texto;

  @OneToMany(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("ordem asc")
  private List<RegistroSituacao> situacoes = new ArrayList<>();

  @OneToMany(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("ordem asc")
  private List<RegistroAcao> acoes = new ArrayList<>();

  @OneToMany(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RegistroVulnerabilidade> vulnerabilidades = new ArrayList<>();

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @PrePersist
  void prePersist() {
    if (createdAt == null) createdAt = OffsetDateTime.now();
    if (updatedAt == null) updatedAt = OffsetDateTime.now();
    if (origem == null) origem = OrigemRegistro.UNKNOWN;
  }

  @PreUpdate
  void preUpdate() { updatedAt = OffsetDateTime.now(); }

  public void addSituacao(RegistroSituacao s) { s.setRegistro(this); situacoes.add(s); }
  public void addAcao(RegistroAcao a) { a.setRegistro(this); acoes.add(a); }
  public void addVulnerabilidade(RegistroVulnerabilidade v) { v.setRegistro(this); vulnerabilidades.add(v); }

  public UUID getId() { return id; }
  public Individuo getIndividuo() { return individuo; }
  public void setIndividuo(Individuo individuo) { this.individuo = individuo; }
  public LocalDate getDataRegistro() { return dataRegistro; }
  public void setDataRegistro(LocalDate dataRegistro) { this.dataRegistro = dataRegistro; }
  public String getTipo() { return tipo; }
  public void setTipo(String tipo) { this.tipo = tipo; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public OrigemRegistro getOrigem() { return origem; }
  public void setOrigem(OrigemRegistro origem) { this.origem = origem; }
  public String getResponsavelNome() { return responsavelNome; }
  public void setResponsavelNome(String responsavelNome) { this.responsavelNome = responsavelNome; }
  public TipoResponsavel getResponsavelTipo() { return responsavelTipo; }
  public void setResponsavelTipo(TipoResponsavel responsavelTipo) { this.responsavelTipo = responsavelTipo; }
  public String getTexto() { return texto; }
  public void setTexto(String texto) { this.texto = texto; }
  public List<RegistroSituacao> getSituacoes() { return situacoes; }
  public List<RegistroAcao> getAcoes() { return acoes; }
  public List<RegistroVulnerabilidade> getVulnerabilidades() { return vulnerabilidades; }
}
