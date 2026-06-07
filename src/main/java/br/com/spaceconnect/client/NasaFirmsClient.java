package br.com.spaceconnect.client;

import br.com.spaceconnect.model.FocoIncendio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente REST para a NASA FIRMS API.
 *
 * Documentação oficial: https://firms.modaps.eosdis.nasa.gov/api/
 *
 * A API retorna CSV com colunas:
 *   latitude,longitude,bright_ti4,scan,track,acq_date,acq_time,
 *   satellite,instrument,confidence,version,bright_ti5,frp,daynight
 *
 * Obtenha sua chave gratuita em: https://firms.modaps.eosdis.nasa.gov/api/
 * Coloque em application.properties: nasa.firms.api.key=SUA_CHAVE
 */
@Component
public class NasaFirmsClient {

    private static final Logger log = LoggerFactory.getLogger(NasaFirmsClient.class);

    // Bounding box do Brasil
    private static final String BBOX_BRASIL = "-73.99,-33.75,-28.85,5.27";

    @Value("${nasa.firms.api.key}")
    private String apiKey;

    @Value("${nasa.firms.api.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public NasaFirmsClient() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Busca focos de incêndio dos últimos 1 dia na área do Brasil.
     * Satélite VIIRS (NOAA-20) – resolução 375m.
     *
     * Endpoint: GET /api/area/csv/{api_key}/VIIRS_NOAA20_NRT/{bbox}/1
     */
    public List<FocoIncendio> buscarFocos(String regiao) {
        String url = String.format("%s/%s/VIIRS_NOAA20_NRT/%s/1",
                baseUrl, apiKey, BBOX_BRASIL);

        log.info("Chamando NASA FIRMS API: {}", url.replace(apiKey, "***"));

        try {
            String csv = restTemplate.getForObject(url, String.class);
            return parsearCsv(csv, regiao);
        } catch (Exception e) {
            log.error("Erro ao chamar NASA FIRMS API: {}", e.getMessage());
            // Em ambiente de dev sem chave válida, retorna dados mock
            return gerarDadosMock(regiao);
        }
    }

    /**
     * Parseia o CSV retornado pela NASA FIRMS API.
     * Formato das colunas: latitude,longitude,bright_ti4,scan,track,
     *   acq_date,acq_time,satellite,instrument,confidence,version,
     *   bright_ti5,frp,daynight
     */
    private List<FocoIncendio> parsearCsv(String csv, String regiaoDefault) {
        List<FocoIncendio> focos = new ArrayList<>();

        if (csv == null || csv.isBlank()) return focos;

        String[] linhas = csv.split("\n");

        // Pula o cabeçalho (primeira linha)
        for (int i = 1; i < linhas.length; i++) {
            String linha = linhas[i].trim();
            if (linha.isEmpty()) continue;

            try {
                String[] campos = linha.split(",");
                if (campos.length < 13) continue;

                double lat         = Double.parseDouble(campos[0].trim());
                double lon         = Double.parseDouble(campos[1].trim());
                double intensidade = Double.parseDouble(campos[2].trim()); // bright_ti4
                String dataStr     = campos[5].trim(); // acq_date (YYYY-MM-DD)
                String horaStr     = campos[6].trim(); // acq_time (HHMM)
                double frp         = Double.parseDouble(campos[12].trim()); // Fire Radiative Power

                // Converte hora "HHMM" para LocalDateTime
                LocalDateTime dataHora = parseDataHora(dataStr, horaStr);

                FocoIncendio foco = new FocoIncendio(
                        lat, lon, dataHora,
                        frp,           // FRP (Fire Radiative Power) como intensidade
                        regiaoDefault,
                        "NASA FIRMS VIIRS"
                );

                focos.add(foco);

            } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                log.warn("Linha ignorada por erro de parse: {}", linha);
            }
        }

        log.info("CSV parseado: {} focos encontrados", focos.size());
        return focos;
    }

    private LocalDateTime parseDataHora(String data, String hora) {
        try {
            // hora vem como "HHMM" ex: "0945"
            String horaFormatada = hora.length() == 3
                    ? "0" + hora.charAt(0) + ":" + hora.substring(1)
                    : hora.substring(0, 2) + ":" + hora.substring(2);
            String dt = data + " " + horaFormatada;
            return LocalDateTime.parse(dt,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    /**
     * Dados mock usados quando a API key não está configurada ou
     * o ambiente não tem acesso à internet.
     * Simula focos reais do Brasil.
     */
    public List<FocoIncendio> gerarDadosMock(String regiao) {
        log.warn("Usando dados MOCK (NASA FIRMS API indisponível)");
        List<FocoIncendio> mock = new ArrayList<>();

        Object[][] dados = {
            { -9.8521, -48.1234, 95.3, "Tocantins"     },
            { -3.4653, -62.2159, 78.1, "Amazonas"      },
            {-12.5797, -55.0988, 88.7, "Mato Grosso"   },
            {-15.7801, -47.9292, 42.5, "Goiás"         },
            { -2.5297, -44.2167, 61.0, "Maranhão"      },
            {-10.9472, -37.0731, 55.2, "Sergipe"       },
            {-16.6864, -49.2643, 70.8, "Goiás"         },
            { -4.3679, -40.3589, 48.3, "Ceará"         }
        };

        for (Object[] d : dados) {
            FocoIncendio foco = new FocoIncendio(
                    (Double) d[0],
                    (Double) d[1],
                    LocalDateTime.now().minusHours((int)(Math.random() * 24)),
                    (Double) d[2],
                    (String) d[3],
                    "NASA FIRMS (MOCK)"
            );
            mock.add(foco);
        }

        return mock;
    }
}
