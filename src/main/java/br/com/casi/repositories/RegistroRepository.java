package br.com.casi.repositories;

import br.com.casi.models.registro.Registro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import java.time.LocalDate;
import java.util.UUID;

public interface RegistroRepository extends JpaRepository<Registro, UUID> {



  // ✅ Sem filtros de data/tipo/status (só individuoId opcional)
  @Query("""
    select r from Registro r
    where (:individuoId is null or r.individuo.id = :individuoId)
  """)
  Page<Registro> searchBase(@Param("individuoId") UUID individuoId, Pageable pageable);

  @Query("""
    select r from Registro r
    where (:individuoId is null or r.individuo.id = :individuoId)
      and r.dataRegistro >= :from
      and r.dataRegistro <= :to
  """)
  Page<Registro> searchPeriodo(@Param("individuoId") UUID individuoId,
                               @Param("from") LocalDate from,
                               @Param("to") LocalDate to,
                               Pageable pageable);

  @Query("""
    select r from Registro r
    where (:individuoId is null or r.individuo.id = :individuoId)
      and r.dataRegistro >= :from
      and r.dataRegistro <= :to
      and (:tipo is null or r.tipo = :tipo)
      and (:status is null or r.status = :status)
  """)
  Page<Registro> searchPeriodoComTipoStatus(@Param("individuoId") UUID individuoId,
                                            @Param("from") LocalDate from,
                                            @Param("to") LocalDate to,
                                            @Param("tipo") String tipo,
                                            @Param("status") String status,
                                            Pageable pageable);

  // ====== Relatório Geral (agregações) ======

  @Query("""
    select count(r) from Registro r
    where r.dataRegistro >= :from and r.dataRegistro <= :to
  """)
  long countRegistrosNoPeriodo(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select count(distinct r.individuo.id) from Registro r
    where r.dataRegistro >= :from and r.dataRegistro <= :to
  """)
  long countIndividuosUnicosNoPeriodo(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select r.tipo, count(r)
    from Registro r
    where r.dataRegistro >= :from and r.dataRegistro <= :to
    group by r.tipo
    order by count(r) desc
  """)
  List<Object[]> countPorTipo(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select r.status, count(r)
    from Registro r
    where r.dataRegistro >= :from and r.dataRegistro <= :to
    group by r.status
    order by count(r) desc
  """)
  List<Object[]> countPorStatus(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select v.vulnerabilidade, count(v)
    from Registro r
    join r.vulnerabilidades v
    where r.dataRegistro >= :from and r.dataRegistro <= :to
    group by v.vulnerabilidade
    order by count(v) desc
  """)
  List<Object[]> countPorVulnerabilidade(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select i.provincia, count(r)
    from Registro r
    join r.individuo i
    where r.dataRegistro >= :from and r.dataRegistro <= :to
    group by i.provincia
    order by count(r) desc
  """)
  List<Object[]> countPorProvincia(@Param("from") LocalDate from, @Param("to") LocalDate to);

  @Query("""
    select i.municipio, count(r)
    from Registro r
    join r.individuo i
    where r.dataRegistro >= :from and r.dataRegistro <= :to
    group by i.municipio
    order by count(r) desc
  """)
  List<Object[]> countPorMunicipio(@Param("from") LocalDate from, @Param("to") LocalDate to);

  // Série mensal (PostgreSQL)
  @Query(value = """
      select to_char(r.data_registro, 'YYYY-MM') as ym, count(*) as total
      from registros r
      where r.data_registro >= :from and r.data_registro <= :to
      group by ym
      order by ym
      """, nativeQuery = true)
  List<Object[]> serieMensal(@Param("from") LocalDate from, @Param("to") LocalDate to);

  List<Registro> findByIndividuoIdAndDataRegistroBetweenOrderByDataRegistroAsc(UUID individuoId, LocalDate from, LocalDate to);

}