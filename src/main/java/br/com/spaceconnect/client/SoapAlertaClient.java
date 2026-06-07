package br.com.spaceconnect.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;

/**
 * Cliente SOAP interno.
 *
 * Demonstra a INTEGRAÇÃO entre a API REST e o Web Service SOAP
 * conforme exigido pelo enunciado:
 *   "Comunicação entre a API REST e o Web Service SOAP"
 *
 * Usado pelo AlertaController ao criar alertas de alto risco:
 * o endpoint REST persiste o alerta localmente e TAMBÉM
 * notifica o serviço SOAP para processamento centralizado.
 */
@Component
public class SoapAlertaClient {

    private static final Logger log = LoggerFactory.getLogger(SoapAlertaClient.class);

    private static final String NAMESPACE  = "http://spaceconnect.com/soap/focos";
    private static final String WSDL_PATH  = "/ws/focos.wsdl";

    @Value("${soap.service.url}")
    private String soapUrl;

    private final WebServiceTemplate wsTemplate;

    public SoapAlertaClient(WebServiceTemplate wsTemplate) {
        this.wsTemplate = wsTemplate;
    }

    /**
     * Envia uma solicitação de cadastro de alerta via SOAP.
     * Chamado pela camada REST quando o foco é de alto risco.
     *
     * Monta o envelope SOAP manualmente via String XML para
     * simplicidade (evita dependência de classes geradas).
     */
    public String cadastrarAlertaViaSoap(Long focoId, String mensagem, String nivel) {
        String xmlRequest = buildCadastroAlertaXml(focoId, mensagem, nivel);
        log.info("Enviando alerta via SOAP para focoId={}, nivel={}", focoId, nivel);

        try {
            // Usa WebServiceTemplate para envio do envelope SOAP
            Object resultado = wsTemplate.marshalSendAndReceive(
                    soapUrl,
                    xmlRequest
            );
            log.info("Resposta SOAP recebida: {}", resultado);
            return "Alerta enviado via SOAP com sucesso";
        } catch (Exception e) {
            // Falha no SOAP não deve derrubar o fluxo REST
            log.warn("Falha ao enviar SOAP (continuando): {}", e.getMessage());
            return "SOAP indisponível: " + e.getMessage();
        }
    }

    /**
     * Constrói o XML do envelope SOAP de CadastroAlerta.
     * Pode ser testado diretamente no SoapUI.
     */
    public String buildCadastroAlertaXml(Long focoId, String mensagem, String nivel) {
        return """
            <soapenv:Envelope
                xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                xmlns:tns="http://spaceconnect.com/soap/focos">
                <soapenv:Header/>
                <soapenv:Body>
                    <tns:CadastroAlertaRequest>
                        <tns:focoId>%d</tns:focoId>
                        <tns:mensagem>%s</tns:mensagem>
                        <tns:nivel>%s</tns:nivel>
                    </tns:CadastroAlertaRequest>
                </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(focoId, mensagem, nivel);
    }

    /**
     * Constrói o XML do envelope SOAP de ConsultaFocos.
     * Pode ser testado diretamente no SoapUI.
     */
    public String buildConsultaFocosXml(String regiao, boolean apenasAtivos) {
        return """
            <soapenv:Envelope
                xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                xmlns:tns="http://spaceconnect.com/soap/focos">
                <soapenv:Header/>
                <soapenv:Body>
                    <tns:ConsultaFocosRequest>
                        <tns:regiao>%s</tns:regiao>
                        <tns:apenasAtivos>%b</tns:apenasAtivos>
                    </tns:ConsultaFocosRequest>
                </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(regiao != null ? regiao : "", apenasAtivos);
    }
}
