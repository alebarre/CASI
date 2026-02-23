package br.com.casi.repositories;

import br.com.casi.models.localidade.LocalidadeAporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LocalidadeRepository extends JpaRepository<LocalidadeAporte, UUID> {

  @Query("select distinct l.provincia from LocalidadeAporte l where l.provincia is not null order by l.provincia")
  List<String> provincias();

  @Query("select distinct l.municipio from LocalidadeAporte l where l.provincia = :provincia and l.municipio is not null order by l.municipio")
  List<String> municipios(@Param("provincia") String provincia);

  @Query("select distinct l.comuna from LocalidadeAporte l where l.provincia = :provincia and l.municipio = :municipio and l.comuna is not null order by l.comuna")
  List<String> comunas(@Param("provincia") String provincia, @Param("municipio") String municipio);

  @Query("select distinct l.aldeia from LocalidadeAporte l where l.provincia = :provincia and l.municipio = :municipio and (:comuna is null or l.comuna = :comuna) and l.aldeia is not null order by l.aldeia")
  List<String> aldeias(@Param("provincia") String provincia, @Param("municipio") String municipio, @Param("comuna") String comuna);
}