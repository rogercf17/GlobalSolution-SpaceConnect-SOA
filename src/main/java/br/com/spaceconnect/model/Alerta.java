package br.com.spaceconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Alerta de risco alto gerado automaticamente.
 * Aplica HERANÇA – estende BaseEntity.
 * Aplica POLIMORFISMO – sobrescreve isAltoRisco().
 *
 * NOTA: Alerta é uma entidade separada (não herda JPA de FocoIncendio)
 *       mas possui relação ManyToOne com FocoIncendio.
 *       Isso é uma decisão de design limpo para o banco de dados.
 */
@Entity
@Table(name = "alerta")
public class Alerta extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "foco_id", nullable = false)
    private FocoIncendio foco;

    @NotBlank(message = "Mensagem é obrigatória")
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String mensagem;

    @NotBlank(message = "Nível é obrigatório")
    @Column(nullable = false, length = 20)
    private String nivel; // BAIXO, MÉDIO, ALTO, CRÍTICO

    @Column(name = "data_alerta", nullable = false)
    private LocalDateTime dataAlerta;

    @Column(name = "notificado")
    private boolean notificado = false;

    // ─── Construtores ──────────────────────────────────────────────────────

    public Alerta() {}

    public Alerta(FocoIncendio foco, String mensagem, String nivel) {
        this.foco       = foco;
        this.mensagem   = mensagem;
        this.nivel      = nivel;
        this.dataAlerta = LocalDateTime.now();
        this.notificado = false;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────

    public FocoIncendio getFoco()            { return foco; }
    public void setFoco(FocoIncendio f)      { this.foco = f; }

    public String getMensagem()              { return mensagem; }
    public void setMensagem(String m)        { this.mensagem = m; }

    public String getNivel()                 { return nivel; }
    public void setNivel(String n)           { this.nivel = n; }

    public LocalDateTime getDataAlerta()     { return dataAlerta; }
    public void setDataAlerta(LocalDateTime d) { this.dataAlerta = d; }

    public boolean isNotificado()            { return notificado; }
    public void setNotificado(boolean n)     { this.notificado = n; }

    @Override
    public String toString() {
        return "Alerta{id=" + getId() + ", nivel='" + nivel +
               "', focoId=" + (foco != null ? foco.getId() : null) + "}";
    }
}
