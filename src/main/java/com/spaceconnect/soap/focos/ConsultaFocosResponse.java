package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "ConsultaFocosResponse", namespace = "http://spaceconnect.com/soap/focos")
@XmlType(name = "ConsultaFocosResponse", namespace = "http://spaceconnect.com/soap/focos")
public class ConsultaFocosResponse {

    @XmlElement(name = "focos")
    private List<FocoType> focos = new ArrayList<>();

    private int    total;
    private String status;

    public List<FocoType> getFocos()          { return focos; }
    public void           setFocos(List<FocoType> v) { this.focos = v; }

    public int    getTotal()                  { return total; }
    public void   setTotal(int v)             { this.total = v; }

    public String getStatus()                 { return status; }
    public void   setStatus(String v)         { this.status = v; }
}
