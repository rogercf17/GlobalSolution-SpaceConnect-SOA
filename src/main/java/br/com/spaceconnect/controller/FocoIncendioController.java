package br.com.spaceconnect.controller;

import br.com.spaceconnect.model.FocoIncendio;
import br.com.spaceconnect.service.FocoIncendioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST principal.
 * Expõe o CRUD completo de FocoIncendio + endpoint de integração NASA.
 */
@RestController
@RequestMapping("/api/focos")
@Tag(name = "Focos de Incêndio", description = "Gerenciamento de focos detectados por satélite")
public class FocoIncendioController {

    private final FocoIncendioService service;

    public FocoIncendioController(FocoIncendioService service) {
        this.service = service;
    }

    // ─── GET /api/focos ────────────────────────────────────────────────────
    @GetMapping
    @Operation(summary = "Lista todos os focos",
               description = "Retorna todos os focos de incêndio cadastrados no sistema")
    public ResponseEntity<List<FocoIncendio>> listarTodos(
            @Parameter(description = "Filtrar apenas focos ativos")
            @RequestParam(required = false) Boolean ativo,
            @Parameter(description = "Filtrar por região")
            @RequestParam(required = false) String regiao) {

        List<FocoIncendio> focos;

        if (regiao != null && !regiao.isBlank()) {
            focos = service.listarPorRegiao(regiao);
        } else if (Boolean.TRUE.equals(ativo)) {
            focos = service.listarAtivos();
        } else {
            focos = service.listarTodos();
        }

        return ResponseEntity.ok(focos);
    }

    // ─── GET /api/focos/{id} ───────────────────────────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Busca foco por ID")
    public ResponseEntity<FocoIncendio> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // ─── GET /api/focos/alto-risco ─────────────────────────────────────────
    @GetMapping("/alto-risco")
    @Operation(summary = "Lista focos de alto risco (intensidade >= 80)")
    public ResponseEntity<List<FocoIncendio>> listarAltoRisco() {
        return ResponseEntity.ok(service.listarAltoRisco());
    }

    // ─── POST /api/focos ───────────────────────────────────────────────────
    @PostMapping
    @Operation(summary = "Cadastra um novo foco de incêndio")
    public ResponseEntity<FocoIncendio> cadastrar(@Valid @RequestBody FocoIncendio foco) {
        FocoIncendio salvo = service.salvar(foco);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // ─── PUT /api/focos/{id} ───────────────────────────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um foco existente")
    public ResponseEntity<FocoIncendio> atualizar(@PathVariable Long id,
                                                   @Valid @RequestBody FocoIncendio foco) {
        return ResponseEntity.ok(service.atualizar(id, foco));
    }

    // ─── DELETE /api/focos/{id} ────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um foco pelo ID")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.ok(Map.of(
                "mensagem", "Foco id=" + id + " removido com sucesso"
        ));
    }

    // ─── POST /api/focos/nasa-sync ─────────────────────────────────────────
    @PostMapping("/nasa-sync")
    @Operation(summary = "Sincroniza dados da NASA FIRMS API",
               description = "Busca focos reais de incêndio na API da NASA e persiste no banco")
    public ResponseEntity<Map<String, Object>> sincronizarNasa(
            @Parameter(description = "Região de referência para log (ex: Brasil)")
            @RequestParam(defaultValue = "Brasil") String regiao) {

        int total = service.sincronizarNasa(regiao);
        return ResponseEntity.ok(Map.of(
                "mensagem",         "Sincronização concluída",
                "focosImportados",  total,
                "regiao",           regiao
        ));
    }
}
