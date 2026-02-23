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
  Page<Registro> searchBase(
          @Param("individuoId") UUID individuoId,
          Pageable pageable
  );

  // ✅ Com período (from/to), evitando null ambiguity com "is null or ..."
  @Query("""
    select r from Registro r
    where (:individuoId is null or r.individuo.id = :individuoId)
      and r.dataRegistro >= :from
      and r.dataRegistro <= :to
  """)
  Page<Registro> searchPeriodo(
          @Param("individuoId") UUID individuoId,
          @Param("from") LocalDate from,
          @Param("to") LocalDate to,
          Pageable pageable
  );

  // ✅ Com período + tipo/status
  @Query("""
    select r from Registro r
    where (:individuoId is null or r.individuo.id = :individuoId)
      and r.dataRegistro >= :from
      and r.dataRegistro <= :to
      and (:tipo is null or r.tipo = :tipo)
      and (:status is null or r.status = :status)
  """)
  Page<Registro> searchPeriodoComTipoStatus(
          @Param("individuoId") UUID individuoId,
          @Param("from") LocalDate from,
          @Param("to") LocalDate to,
          @Param("tipo") String tipo,
          @Param("status") String status,
          Pageable pageable
  );


  List<Registro> findByIndividuoIdAndDataRegistroBetweenOrderByDataRegistroAsc(UUID individuoId, LocalDate from, LocalDate to);

}