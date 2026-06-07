package br.com.spaceconnect.controller;

import br.com.spaceconnect.model.Alerta;
import br.com.spaceconnect.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alertas")
@Tag(name = "Alertas", description = "Gerenciamento de alertas de risco de incêndio")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos os alertas")
    public ResponseEntity<List<Alerta>> listarTodos(
            @RequestParam(required = false) String nivel) {

        if (nivel != null && !nivel.isBlank()) {
            return ResponseEntity.ok(service.listarPorNivel(nivel));
        }
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/foco/{focoId}")
    @Operation(summary = "Lista alertas de um foco específico")
    public ResponseEntity<List<Alerta>> listarPorFoco(@PathVariable Long focoId) {
        return ResponseEntity.ok(service.listarPorFoco(focoId));
    }

    @PostMapping
    @Operation(summary = "Cria um novo alerta para um foco",
               description = "Recebe focoId, mensagem e nivel (BAIXO/MÉDIO/ALTO/CRÍTICO)")
    public ResponseEntity<Alerta> criar(@RequestBody Map<String, String> payload) {
        Long   focoId   = Long.parseLong(payload.get("focoId"));
        String mensagem = payload.get("mensagem");
        String nivel    = payload.get("nivel");

        Alerta alerta = service.criarAlerta(focoId, mensagem, nivel);
        return ResponseEntity.status(HttpStatus.CREATED).body(alerta);
    }
}
