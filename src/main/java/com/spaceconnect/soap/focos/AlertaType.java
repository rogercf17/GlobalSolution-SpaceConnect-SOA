package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AlertaType", namespace = "http://spaceconnect.com/soap/focos")
public class AlertaType {

    private Long   id;
    private Long   focoId;
    private String mensagem;
    private String nivel;
    private String dataAlerta;

    public Long   getId()               { return id; }
    public void   setId(Long v)         { this.id = v; }

    public Long   getFocoId()           { return focoId; }
    public void   setFocoId(Long v)     { this.focoId = v; }

    public String getMensagem()         { return mensagem; }
    public void   setMensagem(String v) { this.mensagem = v; }

    public String getNivel()            { return nivel; }
    public void   setNivel(String v)    { this.nivel = v; }

    public String getDataAlerta()       { return dataAlerta; }
    public void   setDataAlerta(String v) { this.dataAlerta = v; }
}
