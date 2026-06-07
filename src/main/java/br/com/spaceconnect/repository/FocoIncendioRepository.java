package br.com.spaceconnect.repository;

import br.com.spaceconnect.model.FocoIncendio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FocoIncendioRepository extends JpaRepository<FocoIncendio, Long> {

    // Busca por região (case-insensitive)
    List<FocoIncendio> findByRegiaoIgnoreCase(String regiao);

    // Apenas focos ativos
    List<FocoIncendio> findByAtivo(boolean ativo);

    // Ativos por região
    List<FocoIncendio> findByRegiaoIgnoreCaseAndAtivo(String regiao, boolean ativo);

    // Focos de alto risco (intensidade >= 80)
    List<FocoIncendio> findByIntensidadeGreaterThanEqual(Double intensidade);

    // Por período
    List<FocoIncendio> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    // Contagem por região
    @Query("SELECT f.regiao, COUNT(f) FROM FocoIncendio f WHERE f.ativo = true GROUP BY f.regiao ORDER BY COUNT(f) DESC")
    List<Object[]> countAtivosPorRegiao();

    // Focos próximos a uma coordenada (raio simples)
    @Query("""
        SELECT f FROM FocoIncendio f
        WHERE ABS(f.latitude - :lat) <= :delta
          AND ABS(f.longitude - :lng) <= :delta
          AND f.ativo = true
    """)
    List<FocoIncendio> findProximos(@Param("lat") Double lat,
                                    @Param("lng") Double lng,
                                    @Param("delta") Double delta);
}
