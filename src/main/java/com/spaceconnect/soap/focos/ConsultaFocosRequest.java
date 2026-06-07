package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "ConsultaFocosRequest", namespace = "http://spaceconnect.com/soap/focos")
@XmlType(name = "ConsultaFocosRequest", namespace = "http://spaceconnect.com/soap/focos")
public class ConsultaFocosRequest {

    private String  regiao;
    private boolean apenasAtivos = true;

    public String  getRegiao()              { return regiao; }
    public void    setRegiao(String v)      { this.regiao = v; }

    public boolean isApenasAtivos()         { return apenasAtivos; }
    public void    setApenasAtivos(boolean v) { this.apenasAtivos = v; }
}
