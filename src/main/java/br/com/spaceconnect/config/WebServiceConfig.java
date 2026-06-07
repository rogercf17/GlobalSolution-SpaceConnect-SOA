package br.com.spaceconnect.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

/**
 * Configuração do Web Service SOAP.
 * Expõe o WSDL automaticamente em: http://localhost:8080/ws/focos.wsdl
 */
@EnableWs
@Configuration
public class WebServiceConfig extends WsConfigurerAdapter {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext ctx) {

        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(ctx);
        servlet.setTransformWsdlLocations(true);

        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    /**
     * Define o WSDL a partir do XSD.
     * WSDL disponível em: http://localhost:8080/ws/focos.wsdl
     */
    @Bean(name = "focos")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema focosSchema) {
        DefaultWsdl11Definition wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName("FocosPort");
        wsdl.setLocationUri("/ws");
        wsdl.setTargetNamespace("http://spaceconnect.com/soap/focos");
        wsdl.setSchema(focosSchema);
        return wsdl;
    }

    @Bean
    public XsdSchema focosSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/focos.xsd"));
    }
}
