# Sistema de Chamados do IFRN — API REST v2

API REST desenvolvida com Spring Boot para o gerenciamento e centralização de chamados de suporte do IFRN (Campus Pau dos Ferros). O sistema permite que solicitantes abram chamados de suporte, acompanhem interações e que técnicos dos setores responsáveis assumam, registrem andamento e encerrem os atendimentos.

## Como Executar

> [!NOTE]
>
> Pré-requisitos:
>
> - Docker
> - Docker Compose

#### 1. Copie as variáveis de ambiente

```bash
cp .envs/.env.dev.example .envs/.env.dev
```

#### 2. Execute o projeto

```bash
make run-dev
```

#### 3. Acesse a API

A documentação da API estará disponívelem:

- `http://localhost:8080`

### Scripts

| Comando                                         | Descrição                                                      |
| ----------------------------------------------- | -------------------------------------------------------------- |
| `make run-dev`                                  | Inicia servidor de desenvolvimento                             |
| `make run-dev-build`                            | Inicia servidor de desenvolvimento forçando sua construção     |
| `make run-test`                                 | Inicia servidor de testes                                      |
| `make down-dev`                                 | Derruba os containers de desenvolvimento sem limpar os volumes |
| `make down-dev-vol`                             | Derruba os containers de desenvolvimento e limpa os volumes    |
| `make down-test`                                | Derruba os containers de testes                                |
| `make provision-legacy-requester EMAIL=<email>` | Adicionar senha para usuários antigos sem senha                |

## Tecnologias utilizadas

| Tecnologia                               | Versão no projeto       | Uso                                                               |
| ---------------------------------------- | ----------------------- | ----------------------------------------------------------------- |
| Java / Eclipse Temurin                   | 21                      | Linguagem e ambiente de execução da API                           |
| Spring Boot                              | 4.1.1                   | Configuração, inicialização e empacotamento da aplicação          |
| Spring Web MVC                           | 7.0.9                   | Endpoints REST e processamento das requisições HTTP               |
| Spring Security                          | 7.1.1                   | Autenticação com JWT, autorização por perfil e BCrypt para senhas |
| Spring Data JPA                          | 4.1.1                   | Repositórios, consultas e paginação                               |
| Hibernate ORM                            | 7.4.5.Final             | Mapeamento das entidades Java para o banco                        |
| Jakarta Validation / Hibernate Validator | 3.1.1 / 9.1.3.Final     | Validação dos dados recebidos nos DTOs                            |
| PostgreSQL                               | 17                      | Banco de dados relacional, usando a imagem postgres:17            |
| Driver PostgreSQL JDBC                   | 42.7.13                 | Conexão entre a aplicação Java e o PostgreSQL                     |
| Flyway                                   | 12.4.0                  | Migrações versionadas do banco de dados                           |
| MapStruct                                | 1.6.3                   | Geração de mapeadores entre entidades e DTOs                      |
| Lombok                                   | 1.18.46                 | Geração de getters, setters e construtores                        |
| lombok-mapstruct-binding                 | 0.2.0                   | Integração dos processadores do Lombok e do MapStruct             |
| Springdoc OpenAPI                        | 3.1.0                   | Geração da especificação OpenAPI a partir dos endpoints           |
| Swagger UI                               | 5.32.11                 | Documentação interativa e execução de requisições no navegador    |
| Maven / Maven Wrapper                    | 3.10.0 / 3.3.4          | Build e gerenciamento de dependências                             |
| Docker / Docker Compose                  | Sem versão fixada       | Execução da API e do PostgreSQL em contêineres                    |
| Insomnia                                 | Coleção v5, esquema 5.1 | Requisições e roteiro de testes manuais                           |

## Estrutura de Pastas

```bash
.
├── .envs/
│   ├── .env.dev.example                 # Modelo das variáveis de desenvolvimento
│   ├── .env.dev                         # Configuração local de desenvolvimento (ignorada pelo Git)
│   ├── .env.test.example                # Modelo das variáveis de teste
│   └── .env.test                        # Configuração local de teste (ignorada pelo Git)
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties     # Configuração do Maven Wrapper
├── .dockerignore                        # Arquivos excluídos do contexto de build do Docker
├── .gitattributes
├── .gitignore
├── Dockerfile                           # Build em estágios para desenvolvimento, testes e produção
├── docs/
│   ├── API.md                           # Contrato REST, permissões e respostas HTTP
│   └── insomnia/
│       └── chamados.insomnia.yaml       # Coleção de requisições, variáveis e scripts do Insomnia
├── infra/
│   ├── docker-compose.yml               # Configuração base da API e do PostgreSQL 17
│   ├── docker-compose.dev.yml           # Desenvolvimento com código montado e banco persistente
│   └── docker-compose.test.yml          # Ambiente de testes com banco em tmpfs
├── INSOMNIA.md                          # Roteiro de testes manuais no Insomnia
├── Makefile                             # Atalhos do Compose e do provisionamento legado
├── mvnw                                 # Maven Wrapper para Linux e macOS
├── mvnw.cmd                             # Maven Wrapper para Windows
├── pom.xml                              # Dependências e configuração do build Maven
├── README.md
└── src/
    ├── main/
    │   ├── java/com/ifrn/chamados/
    │   │   ├── ChamadosApplication.java  # Inicialização da API e do modo de provisionamento
    │   │   ├── auth/                     # Cadastro, login, JWT e segurança HTTP
    │   │   │   ├── AccountDetailsService.java  # Busca a conta pelo e-mail
    │   │   │   ├── AuthController.java         # Rotas públicas de cadastro e login
    │   │   │   ├── AuthService.java            # Autentica credenciais e solicita a emissão do JWT
    │   │   │   ├── AuthenticatedUser.java      # Identidade usada pelos serviços na requisição
    │   │   │   ├── JwtService.java              # Emissão e validação dos tokens JWT
    │   │   │   ├── Passwords.java               # Validação e hash BCrypt das senhas
    │   │   │   ├── SecurityConfig.java          # Filtro Bearer e permissões por rota
    │   │   │   ├── SecurityErrors.java          # Respostas HTTP 401 e 403 do filtro
    │   │   │   └── dto/
    │   │   │       ├── LoginRequest.java
    │   │   │       ├── LoginResponse.java
    │   │   │       └── RegisterRequest.java
    │   │   ├── category/                 # Categorias vinculadas aos setores
    │   │   │   ├── Category.java
    │   │   │   ├── CategoryController.java
    │   │   │   ├── CategoryMapper.java
    │   │   │   ├── CategoryRepository.java
    │   │   │   ├── CategoryService.java
    │   │   │   └── dto/
    │   │   │       ├── CategoryCreateDTO.java
    │   │   │       ├── CategoryResponseDTO.java
    │   │   │       └── CategoryUpdateDTO.java
    │   │   ├── common/                   # Tipos e utilitários compartilhados
    │   │   │   ├── enums/
    │   │   │   │   ├── Priority.java
    │   │   │   │   ├── Status.java
    │   │   │   │   └── UserType.java
    │   │   │   ├── exception/            # Exceções e respostas no formato ProblemDetail
    │   │   │   │   ├── ApiErrorCode.java
    │   │   │   │   ├── ApiException.java
    │   │   │   │   ├── ApiProblems.java
    │   │   │   │   ├── BadRequestException.java
    │   │   │   │   ├── BusinessRuleException.java
    │   │   │   │   ├── DuplicateResourceException.java
    │   │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   │   ├── InvalidStateException.java
    │   │   │   │   ├── ResourceInUseException.java
    │   │   │   │   └── ResourceNotFoundException.java
    │   │   │   └── utils/
    │   │   │       └── EntityFinder.java  # Busca de entidades com tratamento de recurso inexistente
    │   │   ├── config/
    │   │   │   ├── HealthController.java  # Rota de verificação da API
    │   │   │   └── SwaggerConfig.java     # Metadados OpenAPI e esquema de autenticação Bearer
    │   │   ├── department/               # Setores responsáveis pelo atendimento
    │   │   │   ├── Department.java
    │   │   │   ├── DepartmentController.java
    │   │   │   ├── DepartmentMapper.java
    │   │   │   ├── DepartmentRepository.java
    │   │   │   ├── DepartmentService.java
    │   │   │   └── dto/
    │   │   │       ├── DepartmentRequestDTO.java
    │   │   │       ├── DepartmentResponseDTO.java
    │   │   │       └── DepartmentUpdateDTO.java
    │   │   ├── interaction/              # Histórico de mensagens dos chamados
    │   │   │   ├── Interaction.java
    │   │   │   ├── InteractionController.java
    │   │   │   ├── InteractionMapper.java
    │   │   │   ├── InteractionRepository.java
    │   │   │   ├── InteractionService.java
    │   │   │   └── dto/
    │   │   │       ├── InteractionCreateDTO.java
    │   │   │       └── InteractionResponseDTO.java
    │   │   ├── ticket/                   # Abertura, atribuição, resolução e cancelamento de chamados
    │   │   │   ├── Ticket.java
    │   │   │   ├── TicketAccess.java       # Verificações de dono, setor e técnico responsável
    │   │   │   ├── TicketController.java
    │   │   │   ├── TicketMapper.java
    │   │   │   ├── TicketRepository.java   # Consultas paginadas e bloqueios transacionais
    │   │   │   ├── TicketService.java
    │   │   │   └── dto/
    │   │   │       ├── TicketCreateDTO.java
    │   │   │       ├── TicketDetailResponseDTO.java
    │   │   │       ├── TicketResolveDTO.java
    │   │   │       └── TicketResponseDTO.java
    │   │   └── users/                    # Contas de ADMIN, SOLICITANTE e TECNICO
    │   │       ├── AdminSeed.java                 # Criação da conta administrativa inicial
    │   │       ├── LegacyRequesterProvision.java # Definição de senha para solicitantes legados
    │   │       ├── UserMapper.java
    │   │       ├── Users.java
    │   │       ├── UsersController.java           # Gerenciamento administrativo de técnicos
    │   │       ├── UsersRepository.java
    │   │       ├── UsersService.java
    │   │       └── dto/
    │   │           ├── UserCreateDTO.java
    │   │           ├── UserResponseDTO.java
    │   │           └── UserUpdateDTO.java
    │   └── resources/
    │       ├── application.properties    # Configuração do Spring, JPA e Swagger
    │       └── db/
    │           └── migration/
    │               ├── V1__create_tables.sql                      # Esquema inicial
    │               ├── V2__insert_initial_data.sql                # Dados iniciais
    │               └── V3__authentication_and_ticket_workflow.sql # Autenticação e migração dos chamados
    └── test/
        └── java/com/ifrn/chamados/
            └── ChamadosApplicationTests.java # Testes de integração da API
```

## Estudo e Controle de Versão do Banco de Dados com Flyway

### 1. Como o Flyway registra as versões na tabela `flyway_schema_history`

O Flyway é uma ferramenta de migração de banco de dados baseada em versionamento explícito. Ao ser executado na inicialização da aplicação, ele cria e gerencia automaticamente a tabela `flyway_schema_history` no banco de dados. Cada arquivo de migração localizado na pasta `src/main/resources/db/migration` (ex: `V1__criar_tabelas.sql`) é registrado nessa tabela com dados como:

- `installed_rank`: A ordem de execução da migração.

- `version`: A versão extraída do nome do arquivo (ex: 1, 2).

- `description`: A descrição textual da migração.

- `type`: O tipo de migração (ex: SQL).

- `script`: O nome exato do arquivo executado.

- `checksum`: Um código hash calculado a partir do conteúdo do arquivo SQL.

- `installed_on`: A data e hora em que o script foi aplicado.

- `success`: Booleano indicando se a execução do script foi concluída com sucesso.

### 2. O que acontece quando o checksum de uma migration aplicada muda

Quando uma migração é aplicada, seu `checksum` (hash digital do arquivo) fica gravado na tabela `flyway_schema_history`. Caso o desenvolvedor modifique o conteúdo de um arquivo de migração que já foi executado no banco (ex: editando o `V1__criar_tabelas.sql` em vez de criar uma nova versão V3), na próxima inicialização o Flyway recalculará o hash local e o comparará com o hash armazenado no banco.

Ao identificar a divergência, a inicialização da aplicação é abortada com o erro: `FlywayValidateException: Validate failed: Migration checksum mismatch for migration version X`.

Isso ocorre por segurança: a ferramenta impede que o sistema rode em um banco cujo estado real divirja do histórico declarado de alterações no código. A regra estrita é: migrations já aplicadas nunca devem ser editadas; correções ou evoluções de esquema devem ser feitas em novos arquivos de migração sequenciais (ex: `V3__alterar_tabela.sql`).

### 3. Por que `spring.jpa.hibernate.ddl-auto=update` não é utilizado em produção

A propriedade `spring.jpa.hibernate.ddl-auto=update` faz com que o Hibernate compare o modelo de entidades Java com a estrutura do banco e tente aplicar alterações automaticamente na inicialização. No entanto, ela é fortemente contraindicada para ambientes de produção pelos seguintes motivos:

- **Falta de controle e auditabilidade**: Não há registro histórico do que foi alterado, quando foi alterado nem quem alterou a estrutura do banco.

- **Risco de destruição de dados**: O Hibernate pode reinterpretar tipos de dados, renomear ou remover colunas de forma inesperada durante refatorações de código Java, resultando em perda irreversível de dados sensíveis.

- **Incompatibilidade com locks e concorrência**: Se múltiplas instâncias da aplicação subirem em paralelo num cluster em produção, todas tentarão alterar a estrutura do banco ao mesmo tempo, causando _deadlocks_ ou corrupção no esquema.

- **Erros silenciosos em scripts complexos**: Operações estruturais complexas (como criação de índices parciais, triggers, FKs personalizadas ou dados iniciais) não são suportadas adequadamente pelo gerador automático do Hibernate.

Em ambientes profissionais e de produção, adota-se o bloqueio de criação automática via JPA (`spring.jpa.hibernate.ddl-auto=validate`), delegando a evolução do esquema exclusivamente a ferramentas de migração explícitas e versionadas como o Flyway.

## Documentação

- [Contrato REST da API v2](docs/API.md)
- [Roteiro de testes manuais no Insomnia](INSOMNIA.md)
- [Coleção de requisições do Insomnia](docs/insomnia/chamados.insomnia.yaml)

## Autor

<div align="center">
  <img src="https://github.com/genzo-dev.png" alt="Gabriel Enzo (genzo-dev)" width="160"/>
</div>

<div align="center">
  <strong>Gabriel Enzo (genzo-dev)</strong>
</div>

<div align="center">
  <sub>Fullstack web developer</sub>
</div>

&nbsp;

<div align="center">
  <a href="https://www.linkedin.com/in/genzo-dev/">💼 LinkedIn</a>
  |
  <a href="https://github.com/genzo-dev">🐙 GitHub</a>
</div>
