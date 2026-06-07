package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;

/**
 * Classe gerada manualmente equivalente ao que o jaxb2 geraria a partir do XSD.
 * Representa um FocoIncendio no contexto SOAP.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FocoType", namespace = "http://spaceconnect.com/soap/focos")
public class FocoType {

    private Long    id;
    private Double  latitude;
    private Double  longitude;
    private String  dataHora;
    private Double  intensidade;
    private String  regiao;
    private String  fonte;
    private boolean ativo;

    public Long    getId()           { return id; }
    public void    setId(Long id)    { this.id = id; }

    public Double  getLatitude()              { return latitude; }
    public void    setLatitude(Double v)      { this.latitude = v; }

    public Double  getLongitude()             { return longitude; }
    public void    setLongitude(Double v)     { this.longitude = v; }

    public String  getDataHora()              { return dataHora; }
    public void    setDataHora(String v)      { this.dataHora = v; }

    public Double  getIntensidade()           { return intensidade; }
    public void    setIntensidade(Double v)   { this.intensidade = v; }

    public String  getRegiao()                { return regiao; }
    public void    setRegiao(String v)        { this.regiao = v; }

    public String  getFonte()                 { return fonte; }
    public void    setFonte(String v)         { this.fonte = v; }

    public boolean isAtivo()                  { return ativo; }
    public void    setAtivo(boolean v)        { this.ativo = v; }
}
