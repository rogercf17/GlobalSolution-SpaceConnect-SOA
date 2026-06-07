# SpaceConnect – Fire Monitor 
### Global Solution 2026.1 – Disciplina: SOA e Web Services
**Instituição:** FIAP – Faculdade de Informática e Administração Paulista

---

## Integrantes do Grupo

| Nome | RM |
|---|---|
| Artur Alves Tenca | 555171 |
| Igor Brunelli Ralo | 555035 |
| João Pedro Signor Avelar | 558375 |
| Roger Cardoso Ferreira | 557230 |
| Victor Mattenhauer Lopes | 555753 |

**Turma:** 3ESPW 
**Professor:** Salatiel Marinho  
**Data de entrega:** 09/06/2026

---

## Descrição da Solução

O **SpaceConnect – Fire Monitor** é uma plataforma orientada a serviços (SOA) para monitoramento em tempo real de focos de incêndio no território brasileiro, utilizando dados de satélites fornecidos pela NASA. A solução integra uma API REST construída com Java e Spring Boot, um Web Service SOAP para consulta e cadastro de alertas, e consome diretamente a NASA FIRMS API (Fire Information for Resource Management System), que disponibiliza dados reais de detecção de queimadas captados por satélites de alta resolução.

A plataforma permite que agências ambientais, defesa civil e pesquisadores identifiquem focos ativos, consultem histórico por região e recebam alertas automáticos quando a intensidade do foco ultrapassa limites críticos — tudo por meio de serviços distribuídos e interoperáveis.

---

## Problema que Será Resolvido

O Brasil é um dos países mais afetados por queimadas no mundo. Segundo dados do INPE, milhões de hectares são destruídos anualmente, causando impactos severos na biodiversidade, saúde pública e economia. O principal desafio das autoridades é a **detecção precoce**: quanto mais cedo um foco é identificado, menor o dano causado.

Hoje, os dados de satélite existem e são públicos (NASA, INPE), mas estão dispersos em formatos e sistemas distintos, dificultando a integração com sistemas de alerta das prefeituras, estados e órgãos federais.

O **Fire Monitor** resolve esse problema ao:
- Centralizar a ingestão de dados da NASA via API
- Expor esses dados por REST e SOAP para consumo por qualquer sistema
- Automatizar a geração de alertas para focos de alto risco
- Permitir consultas padronizadas por região via contrato WSDL

---

## Objetivos da Aplicação

- Monitorar focos de incêndio detectados por satélites NASA em tempo real
- Disponibilizar um CRUD completo de focos via API REST
- Expor operações de consulta e cadastro de alertas via Web Service SOAP
- Integrar dados reais da NASA FIRMS API ao sistema local
- Demonstrar comunicação entre serviços distribuídos (REST ↔ SOAP)
- Persistir dados no banco H2 com Spring Data JPA
- Aplicar os quatro pilares da OOP em toda a arquitetura
- Relacionar a solução ao ODS 13 – Ação Contra a Mudança Global do Clima

---

## Arquitetura da Solução

A solução segue os princípios da **Arquitetura Orientada a Serviços (SOA)**:

| Princípio SOA | Como foi aplicado |
|---|---|
| Baixo acoplamento | API REST e SOAP são serviços independentes com interfaces bem definidas |
| Reutilização | `FocoIncendioService` é compartilhado por REST e SOAP |
| Interoperabilidade | SOAP com WSDL permite consumo por qualquer linguagem/plataforma |
| Contratos de serviço | XSD define o contrato formal das operações SOAP |
| Integração | REST consome NASA FIRMS API e se comunica com o SOAP interno |
| Separação de responsabilidades | Controller → Service → Repository bem delimitados |

### Diagrama de Arquitetura SOA

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENTE / FRONT-END                       │
└──────────────────────────────┬──────────────────────────────────┘
                               │ HTTP/JSON
                               ▼
┌──────────────────────────────────────────────────────────────────┐
│               API REST  (Spring Boot :8080)                       │
│                                                                   │
│  GET  /api/focos          ← Lista todos os focos                  │
│  GET  /api/focos/{id}     ← Busca por ID                          │
│  POST /api/focos          ← Cadastra novo foco                    │
│  PUT  /api/focos/{id}     ← Atualiza foco                         │
│  DEL  /api/focos/{id}     ← Remove foco                           │
│  POST /api/focos/nasa-sync ← Sincroniza dados da NASA             │
│                                                                   │
│  ┌─────────────────┐      ┌─────────────────────────────────┐    │
│  │  SoapAlertaClient│─────▶│  Web Service SOAP  (/ws)        │    │
│  │  (cliente SOAP)  │      │                                 │    │
│  └─────────────────┘      │  ConsultaFocos                  │    │
│                            │  CadastroAlerta                 │    │
│  ┌─────────────────┐      │  WSDL: /ws/focos.wsdl           │    │
│  │  NasaFirmsClient│       └────────────┬────────────────────┘    │
│  │  (cliente REST) │                    │                         │
│  └────────┬────────┘                    │                         │
└───────────│─────────────────────────────│─────────────────────────┘
            │ HTTP                        │ JPA
            ▼                             ▼
┌─────────────────────┐      ┌────────────────────────────────────┐
│   NASA FIRMS API    │      │   Banco de Dados H2 (em memória)   │
│  (satélite VIIRS)   │      │   tabelas: foco_incendio, alerta   │
└─────────────────────┘      └────────────────────────────────────┘
```

---

## Explicação da API REST

A API REST foi desenvolvida com **Java 17 + Spring Boot 3.2.5** e segue o padrão RESTful com respostas em JSON.

### Endpoints disponíveis

#### Focos de Incêndio – `/api/focos`

| Método | Endpoint | Descrição | Status de sucesso |
|--------|----------|-----------|-------------------|
| GET | `/api/focos` | Lista todos os focos | 200 OK |
| GET | `/api/focos?ativo=true` | Filtra apenas focos ativos | 200 OK |
| GET | `/api/focos?regiao=Amazônia` | Filtra por região | 200 OK |
| GET | `/api/focos/{id}` | Busca foco por ID | 200 OK |
| GET | `/api/focos/alto-risco` | Lista focos com intensidade ≥ 80 | 200 OK |
| POST | `/api/focos` | Cadastra novo foco | 201 Created |
| PUT | `/api/focos/{id}` | Atualiza foco existente | 200 OK |
| DELETE | `/api/focos/{id}` | Remove foco | 200 OK |
| POST | `/api/focos/nasa-sync` | Sincroniza dados da NASA FIRMS API | 200 OK |

#### Alertas – `/api/alertas`

| Método | Endpoint | Descrição | Status de sucesso |
|--------|----------|-----------|-------------------|
| GET | `/api/alertas` | Lista todos os alertas | 200 OK |
| GET | `/api/alertas?nivel=ALTO` | Filtra por nível | 200 OK |
| GET | `/api/alertas/foco/{focoId}` | Alertas de um foco específico | 200 OK |
| POST | `/api/alertas` | Cria novo alerta | 201 Created |

### Exemplo de requisição – POST `/api/focos`

```json
{
  "latitude":    -9.8521,
  "longitude":   -48.1234,
  "dataHora":    "2024-07-10T15:30:00",
  "intensidade": 92.5,
  "regiao":      "Tocantins",
  "fonte":       "Manual",
  "ativo":       true
}
```

### Exemplo de resposta – GET `/api/focos/1`

```json
{
  "id":          1,
  "latitude":    -9.8521,
  "longitude":   -48.1234,
  "dataHora":    "2024-07-10T15:30:00",
  "intensidade": 92.5,
  "regiao":      "Tocantins",
  "fonte":       "Manual",
  "ativo":       true,
  "createdAt":   "2024-07-10T15:30:01",
  "updatedAt":   "2024-07-10T15:30:01"
}
```

### Exemplo de resposta – erro 404

```json
{
  "timestamp": "2024-07-10T15:30:00",
  "status":    404,
  "error":     "Not Found",
  "mensagem":  "Foco de incêndio não encontrado com id: 99"
}
```

### Evidências – API REST

![Imagem Swagger Endpoint](./prints/Print-Swagger-Endpoints.png)

---

![Imagem Endpoint GET Focos](./prints/Print%20Endpoints%20Get%20Focos.png)

---

![Imagem dos Focos importados do Nasa Sync](./prints/Print%20Nasa%20Sync.png)

---

## Explicação do Web Service SOAP

O Web Service SOAP foi desenvolvido com **Spring Web Services** e expõe um WSDL gerado automaticamente a partir do schema XSD.

**WSDL disponível em:** `http://localhost:8080/ws/focos.wsdl`  
**Namespace:** `http://spaceconnect.com/soap/focos`  
**Endpoint:** `http://localhost:8080/ws`

### Operações disponíveis

#### Operação 1 – `ConsultaFocos`

Consulta focos de incêndio com filtro opcional por região e status.

**Request XML:**
```xml
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:tns="http://spaceconnect.com/soap/focos">
  <soapenv:Header/>
  <soapenv:Body>
    <tns:ConsultaFocosRequest>
      <tns:regiao>Tocantins</tns:regiao>
      <tns:apenasAtivos>true</tns:apenasAtivos>
    </tns:ConsultaFocosRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

**Response XML:**
```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Body>
    <ns2:ConsultaFocosResponse xmlns:ns2="http://spaceconnect.com/soap/focos">
      <ns2:focos>
        <ns2:id>1</ns2:id>
        <ns2:latitude>-9.8521</ns2:latitude>
        <ns2:longitude>-48.1234</ns2:longitude>
        <ns2:dataHora>2024-07-01T10:00:00</ns2:dataHora>
        <ns2:intensidade>85.5</ns2:intensidade>
        <ns2:regiao>Tocantins</ns2:regiao>
        <ns2:fonte>NASA FIRMS</ns2:fonte>
        <ns2:ativo>true</ns2:ativo>
      </ns2:focos>
      <ns2:total>1</ns2:total>
      <ns2:status>OK</ns2:status>
    </ns2:ConsultaFocosResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

#### Operação 2 – `CadastroAlerta`

Registra um alerta de risco associado a um foco de incêndio existente.

**Request XML:**
```xml
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:tns="http://spaceconnect.com/soap/focos">
  <soapenv:Header/>
  <soapenv:Body>
    <tns:CadastroAlertaRequest>
      <tns:focoId>1</tns:focoId>
      <tns:mensagem>Foco de alta intensidade detectado em Tocantins</tns:mensagem>
      <tns:nivel>ALTO</tns:nivel>
    </tns:CadastroAlertaRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

**Response XML:**
```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Body>
    <ns2:CadastroAlertaResponse xmlns:ns2="http://spaceconnect.com/soap/focos">
      <ns2:alerta>
        <ns2:id>1</ns2:id>
        <ns2:focoId>1</ns2:focoId>
        <ns2:mensagem>Foco de alta intensidade detectado em Tocantins</ns2:mensagem>
        <ns2:nivel>ALTO</ns2:nivel>
        <ns2:dataAlerta>2024-07-10T15:30:00</ns2:dataAlerta>
      </ns2:alerta>
      <ns2:status>SUCESSO</ns2:status>
      <ns2:mensagem>Alerta cadastrado com sucesso via SOAP</ns2:mensagem>
    </ns2:CadastroAlertaResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

### Evidências – Web Service SOAP

![Print Soap UI](./prints/Print%20Estrutura%20SoapUI.png)

---

![Imagem Request e Response Consulta Focos](./prints/Print%20Request%20ConsultaFocos.png)

---

![Imagem Request e Response Cadastro Alerta](./prints/Print%20Request%20CadastroAlerta.png)

---

## Integração entre os Serviços

A solução demonstra **dois tipos de integração**:

### 1. REST → Serviço Externo (NASA FIRMS API)

O endpoint `POST /api/focos/nasa-sync` aciona o `NasaFirmsClient`, que:
1. Realiza uma requisição HTTP GET para `https://firms.modaps.eosdis.nasa.gov/api/area/csv/{key}/VIIRS_NOAA20_NRT/{bbox}/1`
2. Recebe um CSV com dados reais de focos detectados pelo satélite VIIRS (resolução 375m)
3. Parseia cada linha do CSV extraindo latitude, longitude, intensidade (FRP) e data/hora
4. Persiste cada foco no banco H2 com fonte `"NASA FIRMS VIIRS"`

Isso demonstra a capacidade de **consumo de serviço externo REST** conforme exigido pelo enunciado.

### 2. REST → SOAP Interno

O `SoapAlertaClient` é chamado pela camada REST sempre que um alerta é criado. Ele:
1. Monta um envelope SOAP XML com os dados do alerta
2. Envia via `WebServiceTemplate` para `http://localhost:8080/ws`
3. O `FocoIncendioEndpoint` (SOAP) recebe, processa e retorna a confirmação

Isso demonstra a **comunicação entre a API REST e o Web Service SOAP** dentro da mesma solução.

### Diagrama de fluxo da integração

```
Cliente
  │
  ▼
POST /api/focos/nasa-sync
  │
  ├──► NasaFirmsClient ──► NASA FIRMS API (HTTPS)
  │         │ CSV com focos reais
  │         ▼
  │    Parse + persist no H2
  │
POST /api/alertas (focoId=1, nivel=ALTO)
  │
  ├──► AlertaService ──► H2 (persiste alerta)
  │
  └──► SoapAlertaClient ──► SOAP Endpoint (/ws)
                                  │
                                  ▼
                           CadastroAlertaResponse
```

### Evidências – Integração

![Imagem dos Focos importados do Nasa Sync](./prints/Print%20Nasa%20Sync.png)

---

## Banco de Dados

**Banco utilizado:** H2 (em memória)  
**Console:** `http://localhost:8080/h2-console`  
**JDBC URL:** `jdbc:h2:mem:spaceconnect`  
**Usuário:** `sa` | **Senha:** *(vazio)*

### Diagrama de tabelas

```
┌──────────────────────────────────┐
│          FOCO_INCENDIO           │
├──────────────────────────────────┤
│ ID           BIGINT  PK          │
│ LATITUDE     DOUBLE  NOT NULL    │
│ LONGITUDE    DOUBLE  NOT NULL    │
│ DATA_HORA    TIMESTAMP           │
│ INTENSIDADE  DOUBLE  NOT NULL    │
│ REGIAO       VARCHAR(100)        │
│ FONTE        VARCHAR(50)         │
│ ATIVO        BOOLEAN             │
│ CREATED_AT   TIMESTAMP           │
│ UPDATED_AT   TIMESTAMP           │
└──────────────────────────────────┘
           │
           │ (FK: FOCO_ID)
           ▼
┌──────────────────────────────────┐
│              ALERTA              │
├──────────────────────────────────┤
│ ID           BIGINT  PK          │
│ FOCO_ID      BIGINT  FK          │
│ MENSAGEM     VARCHAR(500)        │
│ NIVEL        VARCHAR(20)         │
│ DATA_ALERTA  TIMESTAMP           │
│ NOTIFICADO   BOOLEAN             │
│ CREATED_AT   TIMESTAMP           │
│ UPDATED_AT   TIMESTAMP           │
└──────────────────────────────────┘
```

### Evidências – Banco de Dados

![Print H2 Console rodando consulta de focos](./prints/Print%20H2Console.png)

---

![Print H2 Console rodando consulta de focos](./prints/Print%20H2Console%202.png)

---

## Programação Orientada a Objetos

### Abstração

A interface `FocoIncendioService` define o **contrato** sem expor a implementação. Qualquer classe que implemente essa interface pode ser injetada, sem que os controllers saibam qual implementação está sendo usada.

```java
public interface FocoIncendioService {
    List<FocoIncendio> listarTodos();
    FocoIncendio buscarPorId(Long id);
    FocoIncendio salvar(FocoIncendio foco);
    // ...
}
```

### Encapsulamento

Todos os campos das entidades são `private`, acessados apenas por getters e setters. A lógica de negócio (`isAltoRisco()`, `getNivelRisco()`) fica encapsulada dentro da própria entidade.

```java
@Entity
public class FocoIncendio extends BaseEntity {
    private Double intensidade; // acesso controlado

    public boolean isAltoRisco() {
        return this.intensidade != null && this.intensidade >= 80.0;
    }
}
```

### Herança

`FocoIncendio` e `Alerta` herdam de `BaseEntity`, que provê os campos de auditoria (`id`, `createdAt`, `updatedAt`) e os callbacks `@PrePersist` / `@PreUpdate`.

```java
@MappedSuperclass
public abstract class BaseEntity {
    @Id @GeneratedValue
    private Long id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // ...
}

public class FocoIncendio extends BaseEntity { ... }
public class Alerta extends BaseEntity { ... }
```

### Polimorfismo

`FocoIncendioServiceImpl` implementa `FocoIncendioService`. O `FocoIncendioController` recebe a interface pelo construtor — em tempo de execução, o Spring injeta a implementação concreta.

```java
@Service
public class FocoIncendioServiceImpl implements FocoIncendioService {
    @Override
    public List<FocoIncendio> listarTodos() { ... }
}
```

---

## Tecnologias Utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 17 | Linguagem principal |
| Spring Boot | 3.2.5 | Framework base REST |
| Spring Web Services | 3.x | Web Service SOAP |
| Spring Data JPA | 3.2.5 | Persistência / ORM |
| Hibernate | 6.x | Implementação JPA |
| H2 Database | 2.x | Banco em memória |
| SpringDoc OpenAPI | 2.5.0 | Swagger / documentação |
| JAXB (Jakarta XML Bind) | 4.0.5 | Binding XML / SOAP |
| Maven | 3.x | Gerenciador de build |
| NASA FIRMS API | — | Dados reais de satélite |
| JUnit 5 + Mockito | — | Testes automatizados |
| SoapUI | — | Testes SOAP |

---

## ✅ Testes Automatizados

O projeto inclui testes unitários com **JUnit 5 + Mockito** cobrindo:

| Teste | O que valida |
|---|---|
| `deveListarTodosOsFocos` | Service retorna lista corretamente |
| `deveBuscarFocoPorId` | Busca por ID existente |
| `deveLancarExcecaoQuandoFocoNaoEncontrado` | 404 lançado corretamente |
| `deveSalvarFoco` | Foco salvo com `dataHora` preenchida |
| `deveDeletarFoco` | Delete chama repository |
| `deveIdentificarFocoAltoRisco` | `isAltoRisco()` acima e abaixo de 80 |
| `deveRetornarNivelRiscoCorreto` | ALTO / MÉDIO / BAIXO |
| `deveSincronizarComNasa` | NASA client chamado e focos salvos |

### Evidências – Testes

![Print testes concluídos](./prints/Print%20Testes.png)

---

## ODS Relacionado

Esta solução está diretamente alinhada ao:

**ODS 13 – Ação Contra a Mudança Global do Clima**

O monitoramento automatizado de queimadas via satélite contribui para:
- Detecção precoce de incêndios, reduzindo a área destruída
- Geração de alertas para órgãos de defesa ambiental
- Base de dados histórica para análise de padrões climáticos
- Apoio a políticas públicas de combate ao desmatamento

Também toca no **ODS 15 – Vida Terrestre**, pela proteção de ecossistemas brasileiros como Amazônia, Cerrado e Pantanal.

---

## Diferenciais Implementados

- [x] Integração com serviço externo real (NASA FIRMS API)
- [x] Dados mock automáticos quando a API NASA não está disponível
- [x] Testes automatizados com JUnit 5 + Mockito
- [x] Documentação via Swagger UI (SpringDoc OpenAPI)
- [x] Tratamento global de erros com `@RestControllerAdvice`
- [x] Dados iniciais via `data.sql` para testes imediatos

---

## Como Executar

```bash
# 1. Clone o repositório
git clone https://github.com/[SEU-USUARIO]/spaceconnect.git
cd spaceconnect

# 2. Compile e execute
mvn clean spring-boot:run

# 3. Acesse os serviços
# Swagger UI  →  http://localhost:8080/swagger-ui.html
# H2 Console  →  http://localhost:8080/h2-console
# SOAP WSDL   →  http://localhost:8080/ws/focos.wsdl
# API Base    →  http://localhost:8080/api/focos
```

---

*Documento elaborado para a Global Solution 2026.1 – FIAP*
