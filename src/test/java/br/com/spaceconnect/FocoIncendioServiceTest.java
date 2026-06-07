package br.com.spaceconnect;

import br.com.spaceconnect.exception.FocoNotFoundException;
import br.com.spaceconnect.model.FocoIncendio;
import br.com.spaceconnect.repository.FocoIncendioRepository;
import br.com.spaceconnect.client.NasaFirmsClient;
import br.com.spaceconnect.service.FocoIncendioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FocoIncendioServiceTest {

    @Mock
    private FocoIncendioRepository repository;

    @Mock
    private NasaFirmsClient nasaClient;

    @InjectMocks
    private FocoIncendioServiceImpl service;

    private FocoIncendio focoValido;

    @BeforeEach
    void setUp() {
        focoValido = new FocoIncendio(
                -9.85, -48.12, LocalDateTime.now(),
                85.5, "Tocantins", "NASA FIRMS"
        );
        focoValido.setId(1L);
    }

    @Test
    void deveListarTodosOsFocos() {
        when(repository.findAll()).thenReturn(List.of(focoValido));

        List<FocoIncendio> resultado = service.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getRegiao()).isEqualTo("Tocantins");
        verify(repository, times(1)).findAll();
    }

    @Test
    void deveBuscarFocoPorId() {
        when(repository.findById(1L)).thenReturn(Optional.of(focoValido));

        FocoIncendio resultado = service.buscarPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
    }

    @Test
    void deveLancarExcecaoQuandoFocoNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(FocoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deveSalvarFoco() {
        FocoIncendio novo = new FocoIncendio(
                -3.46, -62.21, null, 72.0, "Amazonas", "Manual"
        );
        when(repository.save(any(FocoIncendio.class))).thenReturn(novo);

        FocoIncendio salvo = service.salvar(novo);

        assertThat(salvo.getRegiao()).isEqualTo("Amazonas");
        assertThat(salvo.getDataHora()).isNotNull(); // deve ter sido preenchida
        verify(repository).save(novo);
    }

    @Test
    void deveDeletarFoco() {
        when(repository.findById(1L)).thenReturn(Optional.of(focoValido));
        doNothing().when(repository).delete(focoValido);

        assertThatCode(() -> service.deletar(1L)).doesNotThrowAnyException();
        verify(repository).delete(focoValido);
    }

    @Test
    void deveIdentificarFocoAltoRisco() {
        assertThat(focoValido.isAltoRisco()).isTrue();   // intensidade 85.5

        focoValido.setIntensidade(40.0);
        assertThat(focoValido.isAltoRisco()).isFalse();  // intensidade 40
    }

    @Test
    void deveRetornarNivelRiscoCorreto() {
        focoValido.setIntensidade(95.0);
        assertThat(focoValido.getNivelRisco()).isEqualTo("ALTO");

        focoValido.setIntensidade(60.0);
        assertThat(focoValido.getNivelRisco()).isEqualTo("MÉDIO");

        focoValido.setIntensidade(30.0);
        assertThat(focoValido.getNivelRisco()).isEqualTo("BAIXO");
    }

    @Test
    void deveSincronizarComNasa() {
        List<FocoIncendio> mockFocos = List.of(focoValido);
        when(nasaClient.buscarFocos("Brasil")).thenReturn(mockFocos);
        when(repository.save(any())).thenReturn(focoValido);

        int total = service.sincronizarNasa("Brasil");

        assertThat(total).isEqualTo(1);
        verify(repository, times(1)).save(any());
    }
}
