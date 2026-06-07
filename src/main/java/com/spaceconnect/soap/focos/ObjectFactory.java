package com.spaceconnect.soap.focos;

import jakarta.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class ObjectFactory {

    public ConsultaFocosRequest  createConsultaFocosRequest()  { return new ConsultaFocosRequest(); }
    public ConsultaFocosResponse createConsultaFocosResponse() { return new ConsultaFocosResponse(); }
    public CadastroAlertaRequest  createCadastroAlertaRequest()  { return new CadastroAlertaRequest(); }
    public CadastroAlertaResponse createCadastroAlertaResponse() { return new CadastroAlertaResponse(); }
    public FocoType   createFocoType()   { return new FocoType(); }
    public AlertaType createAlertaType() { return new AlertaType(); }
}
