package br.com.spaceconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Entidade principal do domínio.
 * Representa um foco de incêndio detectado por satélite.
 * Herda de BaseEntity – aplica HERANÇA (OOP).
 */
@Entity
@Table(name = "foco_incendio")
public class FocoIncendio extends BaseEntity {

    @NotNull(message = "Latitude é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude mínima: -90")
    @DecimalMax(value = "90.0",  message = "Latitude máxima: 90")
    @Column(nullable = false)
    private Double latitude;

    @NotNull(message = "Longitude é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude mínima: -180")
    @DecimalMax(value = "180.0",  message = "Longitude máxima: 180")
    @Column(nullable = false)
    private Double longitude;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @NotNull(message = "Intensidade é obrigatória")
    @DecimalMin(value = "0.0",   message = "Intensidade deve ser positiva")
    @DecimalMax(value = "500.0", message = "Intensidade máxima: 500")
    @Column(nullable = false)
    private Double intensidade;

    @NotBlank(message = "Região é obrigatória")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String regiao;

    @NotBlank(message = "Fonte é obrigatória")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String fonte;

    @Column(nullable = false)
    private boolean ativo = true;

    // ─── Construtores ──────────────────────────────────────────────────────

    public FocoIncendio() {}

    public FocoIncendio(Double latitude, Double longitude, LocalDateTime dataHora,
                        Double intensidade, String regiao, String fonte) {
        this.latitude    = latitude;
        this.longitude   = longitude;
        this.dataHora    = dataHora;
        this.intensidade = intensidade;
        this.regiao      = regiao;
        this.fonte       = fonte;
        this.ativo       = true;
    }

    /**
     * Método de negócio: verifica se o foco é de alto risco.
     * POLIMORFISMO: subclasses podem sobrescrever esse comportamento.
     */
    public boolean isAltoRisco() {
        return this.intensidade != null && this.intensidade >= 80.0;
    }

    /**
     * Retorna a descrição do nível de risco.
     */
    public String getNivelRisco() {
        if (intensidade == null) return "DESCONHECIDO";
        if (intensidade >= 80)  return "ALTO";
        if (intensidade >= 50)  return "MÉDIO";
        return "BAIXO";
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────

    public Double getLatitude()              { return latitude; }
    public void setLatitude(Double l)        { this.latitude = l; }

    public Double getLongitude()             { return longitude; }
    public void setLongitude(Double l)       { this.longitude = l; }

    public LocalDateTime getDataHora()       { return dataHora; }
    public void setDataHora(LocalDateTime d) { this.dataHora = d; }

    public Double getIntensidade()           { return intensidade; }
    public void setIntensidade(Double i)     { this.intensidade = i; }

    public String getRegiao()                { return regiao; }
    public void setRegiao(String r)          { this.regiao = r; }

    public String getFonte()                 { return fonte; }
    public void setFonte(String f)           { this.fonte = f; }

    public boolean isAtivo()                 { return ativo; }
    public void setAtivo(boolean a)          { this.ativo = a; }

    @Override
    public String toString() {
        return "FocoIncendio{id=" + getId() + ", regiao='" + regiao +
               "', intensidade=" + intensidade + ", ativo=" + ativo + "}";
    }
}
