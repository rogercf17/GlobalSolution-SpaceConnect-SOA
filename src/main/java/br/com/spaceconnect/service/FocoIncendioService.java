package br.com.spaceconnect.service;

import br.com.spaceconnect.model.FocoIncendio;

import java.util.List;

/**
 * Interface de serviço – aplica ABSTRAÇÃO (OOP).
 * Define o contrato sem expor a implementação.
 */
public interface FocoIncendioService {

    List<FocoIncendio> listarTodos();

    List<FocoIncendio> listarAtivos();

    List<FocoIncendio> listarPorRegiao(String regiao);

    List<FocoIncendio> listarAltoRisco();

    FocoIncendio buscarPorId(Long id);

    FocoIncendio salvar(FocoIncendio foco);

    FocoIncendio atualizar(Long id, FocoIncendio foco);

    void deletar(Long id);

    /**
     * Sincroniza dados da NASA FIRMS API e persiste novos focos.
     * @return número de focos importados
     */
    int sincronizarNasa(String regiao);
}
