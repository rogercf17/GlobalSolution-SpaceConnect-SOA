package br.com.spaceconnect.repository;

import br.com.spaceconnect.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByNivel(String nivel);

    List<Alerta> findByFocoId(Long focoId);

    List<Alerta> findByNotificado(boolean notificado);
}
