package br.com.casi.repositories;

import br.com.casi.models.individuo.Individuo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface IndividuoRepository extends JpaRepository<Individuo, UUID> {

  Optional<Individuo> findByCodSigasIgnoreCase(String codSigas);
  boolean existsByCodSigasIgnoreCase(String codSigas);

  // ✅ Quando NÃO há search (não coloca ILIKE nem parâmetro no SQL)
  @Query("""
    select i from Individuo i
    where (:provincia is null or i.provincia = :provincia)
      and (:municipio is null or i.municipio = :municipio)
      and (:comuna is null or i.comuna = :comuna)
      and (:aldeia is null or i.aldeia = :aldeia)
  """)
  Page<Individuo> searchSemTexto(
          @Param("provincia") String provincia,
          @Param("municipio") String municipio,
          @Param("comuna") String comuna,
          @Param("aldeia") String aldeia,
          Pageable pageable
  );

  // ✅ Quando há search (parâmetro sempre String, sem OR com null)
  @Query("""
    select i from Individuo i
    where (i.nome ilike concat('%', :search, '%') or i.codSigas ilike concat('%', :search, '%'))
      and (:provincia is null or i.provincia = :provincia)
      and (:municipio is null or i.municipio = :municipio)
      and (:comuna is null or i.comuna = :comuna)
      and (:aldeia is null or i.aldeia = :aldeia)
  """)
  Page<Individuo> searchComTexto(
          @Param("search") String search,
          @Param("provincia") String provincia,
          @Param("municipio") String municipio,
          @Param("comuna") String comuna,
          @Param("aldeia") String aldeia,
          Pageable pageable
  );
}