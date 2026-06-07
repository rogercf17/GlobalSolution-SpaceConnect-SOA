package br.com.spaceconnect.service;

import br.com.spaceconnect.exception.FocoNotFoundException;
import br.com.spaceconnect.model.Alerta;
import br.com.spaceconnect.model.FocoIncendio;
import br.com.spaceconnect.repository.AlertaRepository;
import br.com.spaceconnect.repository.FocoIncendioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AlertaService {

    private final AlertaRepository       alertaRepository;
    private final FocoIncendioRepository focoRepository;

    public AlertaService(AlertaRepository alertaRepository,
                         FocoIncendioRepository focoRepository) {
        this.alertaRepository = alertaRepository;
        this.focoRepository   = focoRepository;
    }

    public Alerta criarAlerta(Long focoId, String mensagem, String nivel) {
        FocoIncendio foco = focoRepository.findById(focoId)
                .orElseThrow(() -> new FocoNotFoundException(focoId));

        Alerta alerta = new Alerta(foco, mensagem, nivel);
        alerta.setDataAlerta(LocalDateTime.now());
        return alertaRepository.save(alerta);
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarTodos() {
        return alertaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarPorFoco(Long focoId) {
        return alertaRepository.findByFocoId(focoId);
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarPorNivel(String nivel) {
        return alertaRepository.findByNivel(nivel.toUpperCase());
    }
}
