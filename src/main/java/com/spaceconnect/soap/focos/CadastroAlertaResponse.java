package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "CadastroAlertaResponse", namespace = "http://spaceconnect.com/soap/focos")
@XmlType(name = "CadastroAlertaResponse", namespace = "http://spaceconnect.com/soap/focos")
public class CadastroAlertaResponse {

    private AlertaType alerta;
    private String     status;
    private String     mensagem;

    public AlertaType getAlerta()           { return alerta; }
    public void       setAlerta(AlertaType v) { this.alerta = v; }

    public String     getStatus()           { return status; }
    public void       setStatus(String v)   { this.status = v; }

    public String     getMensagem()         { return mensagem; }
    public void       setMensagem(String v) { this.mensagem = v; }
}
