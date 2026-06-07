package br.com.spaceconnect.soap;

import br.com.spaceconnect.model.Alerta;
import br.com.spaceconnect.model.FocoIncendio;
import br.com.spaceconnect.service.AlertaService;
import br.com.spaceconnect.service.FocoIncendioService;
import com.spaceconnect.soap.focos.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Web Service SOAP com duas operações:
 *  1. ConsultaFocos  – consulta por região e status
 *  2. CadastroAlerta – registra alerta de risco
 */
@Endpoint
public class FocoIncendioEndpoint {

    private static final String NAMESPACE = "http://spaceconnect.com/soap/focos";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final FocoIncendioService focoService;
    private final AlertaService       alertaService;

    public FocoIncendioEndpoint(FocoIncendioService focoService,
                                AlertaService alertaService) {
        this.focoService   = focoService;
        this.alertaService = alertaService;
    }

    // ─── OPERAÇÃO 1: ConsultaFocos ─────────────────────────────────────────
    @PayloadRoot(namespace = NAMESPACE, localPart = "ConsultaFocosRequest")
    @ResponsePayload
    public ConsultaFocosResponse consultaFocos(
            @RequestPayload ConsultaFocosRequest request) {

        List<FocoIncendio> focos;

        boolean apenasAtivos = request.isApenasAtivos();
        String  regiao       = request.getRegiao();

        if (regiao != null && !regiao.isBlank()) {
            focos = focoService.listarPorRegiao(regiao);
            if (apenasAtivos) {
                focos = focos.stream().filter(FocoIncendio::isAtivo).toList();
            }
        } else if (apenasAtivos) {
            focos = focoService.listarAtivos();
        } else {
            focos = focoService.listarTodos();
        }

        ConsultaFocosResponse response = new ConsultaFocosResponse();
        response.setTotal(focos.size());
        response.setStatus("OK");

        for (FocoIncendio f : focos) {
            FocoType ft = new FocoType();
            ft.setId(f.getId() != null ? f.getId() : 0L);
            ft.setLatitude(f.getLatitude());
            ft.setLongitude(f.getLongitude());
            ft.setDataHora(f.getDataHora() != null
                    ? f.getDataHora().format(FMT) : "");
            ft.setIntensidade(f.getIntensidade());
            ft.setRegiao(f.getRegiao());
            ft.setFonte(f.getFonte());
            ft.setAtivo(f.isAtivo());
            response.getFocos().add(ft);
        }

        return response;
    }

    // ─── OPERAÇÃO 2: CadastroAlerta ────────────────────────────────────────
    @PayloadRoot(namespace = NAMESPACE, localPart = "CadastroAlertaRequest")
    @ResponsePayload
    public CadastroAlertaResponse cadastroAlerta(
            @RequestPayload CadastroAlertaRequest request) {

        CadastroAlertaResponse response = new CadastroAlertaResponse();

        try {
            Alerta alerta = alertaService.criarAlerta(
                    request.getFocoId(),
                    request.getMensagem(),
                    request.getNivel()
            );

            AlertaType at = new AlertaType();
            at.setId(alerta.getId() != null ? alerta.getId() : 0L);
            at.setFocoId(alerta.getFoco().getId());
            at.setMensagem(alerta.getMensagem());
            at.setNivel(alerta.getNivel());
            at.setDataAlerta(alerta.getDataAlerta() != null
                    ? alerta.getDataAlerta().format(FMT)
                    : LocalDateTime.now().format(FMT));

            response.setAlerta(at);
            response.setStatus("SUCESSO");
            response.setMensagem("Alerta cadastrado com sucesso via SOAP");

        } catch (Exception e) {
            response.setStatus("ERRO");
            response.setMensagem("Erro ao cadastrar alerta: " + e.getMessage());
        }

        return response;
    }
}
