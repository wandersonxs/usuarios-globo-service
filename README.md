# Usuários Service (Spring Boot)

Este projeto implementa o **Usuários Service**, um microserviço responsável pelo gerenciamento de usuários do sistema,
incluindo operações de criação, consulta individual e listagem.

O serviço foi construído com **Spring Boot** e pode servir como referência para outros microserviços que adotem
**Arquitetura Hexagonal (Ports & Adapters)**, mantendo a lógica de negócio isolada de detalhes de infraestrutura.

Este projeto contempla as necessidades básicas de um microserviço moderno, como exposição de APIs HTTP,
persistência em banco de dados e documentação OpenAPI. Conforme a necessidade do domínio, novas bibliotecas
e integrações podem ser adicionadas ou removidas.

---

# Arquitetura

A arquitetura do projeto é baseada na **Arquitetura Hexagonal (Ports & Adapters)**, conforme proposta pela Netflix.
Para mais detalhes, consulte o artigo:

👉 https://netflixtechblog.com/ready-for-changes-with-hexagonal-architecture-b315ec967749

O modelo propõe o isolamento da aplicação em dois grandes grupos:
- **Business Logic**
- **Adapters (fronteiras externas)**

Neste projeto, essa separação foi aplicada da seguinte forma:
- O pacote `internal` contém tudo que diz respeito à **lógica de negócio**
- O pacote `adapter` contém todas as **interfaces de entrada e saída** da aplicação
- O pacote `configs` concentra configurações técnicas e transversais

Abaixo, uma breve descrição da responsabilidade de cada camada.

---

## Camadas da Aplicação

### **Transport Layer**
Camada responsável por acionar os casos de uso da aplicação, recebendo dados do mundo externo.

Nesta camada encontram-se:
- Controllers REST
- DTOs de request e response
- Handlers de exceção HTTP

Exemplos de tecnologias que podem compor essa camada:
- REST APIs
- Consumers de message brokers (Kafka, SQS, Redis, etc.)

---

### **Interactors (Use Cases)**
Camada responsável por orquestrar os **casos de uso** da aplicação.

Responsabilidades:
- Implementar regras de negócio
- Coordenar chamadas ao domínio e aos ports
- Não depender de frameworks ou tecnologias externas

---

### **Domain**
Camada que representa o **modelo de domínio** da aplicação.

Responsabilidades:
- Definir entidades de negócio
- Conter regras invariantes do domínio
- Evitar dependência de frameworks, anotações ou bibliotecas externas

---

### **Ports (Repositories)**
Camada responsável por definir **interfaces (ports de saída)** utilizadas pelos casos de uso.

Responsabilidades:
- Declarar contratos para acesso a dados
- Não conhecer implementações concretas
- Garantir independência do domínio em relação à infraestrutura

---

### **Datasources**
Camada responsável por implementar os ports definidos pelo domínio.

Responsabilidades:
- Implementar persistência (JPA, JDBC, etc.)
- Adaptar dados entre domínio e modelo de banco
- Integrar com sistemas externos

Esta camada pode possuir múltiplas implementações, conforme a fonte de dados.

---

## Estrutura do Projeto

```text
src
└── main
    └── java
        └── br.com.globo.sa.usuarios
            ├── adapter
            │   ├── datasources
            │   │   ├── adapters
            │   │   │   └── UsuarioAdapter
            │   │   ├── entities
            │   │   │   └── UsuarioEntity
            │   │   └── repositories
            │   │       └── UsuarioRepository
            │   ├── mappers
            │   │   └── UsuarioMapper
            │   └── transportlayers.restapi
            │       ├── dto
            │       │   ├── request
            │       │   └── response
            │       ├── handlers
            │       │   └── ApiExceptionHandler
            │       └── resources
            │           ├── impl
            │           └── spec
            ├── configs
            │   ├── JacksonConfig
            │   ├── OpenApiConfig
            │   └── UseCaseConfig
            ├── internal
            │   ├── domain
            │   │   └── Usuario
            │   ├── exceptions
            │   ├── interactors
            │   │   ├── CriarUsuarioUseCase
            │   │   ├── BuscarUsuarioUseCase
            │   │   └── BuscarTodosUsuariosUseCase
            │   └── repositories
            │       └── UsuarioRepositoryPort
            └── UsuariosApplication
```

---

# Tecnologias

As principais tecnologias utilizadas neste projeto são:

- [Java 25](https://openjdk.java.net/projects/jdk/25/)
- [Maven](https://maven.apache.org/)
- [Spring Boot 4.x](https://spring.io/projects/spring-boot)
- [SpringDoc OpenAPI](https://springdoc.org) (OpenAPI v3)
- [MapStruct](https://mapstruct.org/documentation/stable/reference/html/)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [ArchUnit](https://www.archunit.org/) (validação arquitetural)

---

# Build

Antes de subir a aplicação, execute:

```bash
mvn clean package
```

---

# URLs

- Swagger UI:  
  http://localhost:8080/swagger-ui.html

- OpenAPI JSON:  
  http://localhost:8080/v3/api-docs

- Spring Actuator:  
  http://localhost:8080/actuator

---

# Observações

- A arquitetura é validada automaticamente via testes ArchUnit
- Casos de uso não dependem de adapters ou configurações
- O domínio permanece isolado de frameworks e infraestrutura
