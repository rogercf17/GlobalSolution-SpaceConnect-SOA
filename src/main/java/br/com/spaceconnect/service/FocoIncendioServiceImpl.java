package br.com.spaceconnect.service;

import br.com.spaceconnect.client.NasaFirmsClient;
import br.com.spaceconnect.exception.FocoNotFoundException;
import br.com.spaceconnect.model.FocoIncendio;
import br.com.spaceconnect.repository.FocoIncendioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementação concreta do serviço.
 * Aplica POLIMORFISMO – implements FocoIncendioService.
 */
@Service
@Transactional
public class FocoIncendioServiceImpl implements FocoIncendioService {

    private static final Logger log = LoggerFactory.getLogger(FocoIncendioServiceImpl.class);

    private final FocoIncendioRepository repository;
    private final NasaFirmsClient        nasaClient;

    public FocoIncendioServiceImpl(FocoIncendioRepository repository,
                                   NasaFirmsClient nasaClient) {
        this.repository = repository;
        this.nasaClient = nasaClient;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FocoIncendio> listarTodos() {
        log.debug("Listando todos os focos");
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FocoIncendio> listarAtivos() {
        return repository.findByAtivo(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FocoIncendio> listarPorRegiao(String regiao) {
        return repository.findByRegiaoIgnoreCase(regiao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FocoIncendio> listarAltoRisco() {
        return repository.findByIntensidadeGreaterThanEqual(80.0);
    }

    @Override
    @Transactional(readOnly = true)
    public FocoIncendio buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new FocoNotFoundException(id));
    }

    @Override
    public FocoIncendio salvar(FocoIncendio foco) {
        if (foco.getDataHora() == null) {
            foco.setDataHora(LocalDateTime.now());
        }
        FocoIncendio salvo = repository.save(foco);
        log.info("Foco salvo: id={}, regiao={}, intensidade={}",
                salvo.getId(), salvo.getRegiao(), salvo.getIntensidade());
        return salvo;
    }

    @Override
    public FocoIncendio atualizar(Long id, FocoIncendio dadosNovos) {
        FocoIncendio existente = buscarPorId(id);

        existente.setLatitude(dadosNovos.getLatitude());
        existente.setLongitude(dadosNovos.getLongitude());
        existente.setDataHora(dadosNovos.getDataHora());
        existente.setIntensidade(dadosNovos.getIntensidade());
        existente.setRegiao(dadosNovos.getRegiao());
        existente.setFonte(dadosNovos.getFonte());
        existente.setAtivo(dadosNovos.isAtivo());

        return repository.save(existente);
    }

    @Override
    public void deletar(Long id) {
        FocoIncendio foco = buscarPorId(id);
        repository.delete(foco);
        log.info("Foco deletado: id={}", id);
    }

    @Override
    public int sincronizarNasa(String regiao) {
        log.info("Iniciando sincronização NASA FIRMS para região: {}", regiao);
        List<FocoIncendio> focos = nasaClient.buscarFocos(regiao);

        int salvos = 0;
        for (FocoIncendio foco : focos) {
            foco.setFonte("NASA FIRMS");
            repository.save(foco);
            salvos++;
        }

        log.info("Sincronização concluída: {} focos importados", salvos);
        return salvos;
    }
}
