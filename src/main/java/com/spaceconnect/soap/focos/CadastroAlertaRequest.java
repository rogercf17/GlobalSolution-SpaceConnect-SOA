package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "CadastroAlertaRequest", namespace = "http://spaceconnect.com/soap/focos")
@XmlType(name = "CadastroAlertaRequest", namespace = "http://spaceconnect.com/soap/focos")
public class CadastroAlertaRequest {

    private Long   focoId;
    private String mensagem;
    private String nivel;

    public Long   getFocoId()           { return focoId; }
    public void   setFocoId(Long v)     { this.focoId = v; }

    public String getMensagem()         { return mensagem; }
    public void   setMensagem(String v) { this.mensagem = v; }

    public String getNivel()            { return nivel; }
    public void   setNivel(String v)    { this.nivel = v; }
}
