# Projeto Fullstack API (Spring Boot)

API REST desenvolvida em **Spring Boot** com banco de dados **MySQL**, implementando o mesmo modelo de domínio definido no diagrama de classes `DiagramaClassesProjetoFullStack` (entidades **Usuario**, **Projeto** e **Tarefa**), com **autenticação JWT** e documentação interativa via **Swagger (springdoc-openapi)**.

> Esta é a versão em **Java/Spring Boot** da mesma API originalmente construída em Flask/Python. Ambas compartilham o mesmo modelo de dados, as mesmas rotas (`/api/...`) e o mesmo contrato JSON, podendo inclusive apontar para o mesmo schema MySQL.

## Sumário

- [Arquitetura e modelo de domínio](#arquitetura-e-modelo-de-domínio)
- [Stack utilizada](#stack-utilizada)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Pré-requisitos](#pré-requisitos)
- [Instalação e configuração](#instalação-e-configuração)
  - [Opção A: ambiente local (Maven + MySQL local)](#opção-a-ambiente-local-maven--mysql-local)
  - [Opção B: Docker Compose (recomendado)](#opção-b-docker-compose-recomendado)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Migrações do banco de dados (Flyway)](#migrações-do-banco-de-dados-flyway)
- [Documentação Swagger](#documentação-swagger)
- [Autenticação JWT](#autenticação-jwt)
- [Referência da API](#referência-da-api)
- [Códigos de erro padronizados](#códigos-de-erro-padronizados)
- [Testes automatizados](#testes-automatizados)
- [Deploy em produção](#deploy-em-produção)
- [Nota sobre verificação de build neste ambiente](#nota-sobre-verificação-de-build-neste-ambiente)

---

## Arquitetura e modelo de domínio

Mesmo modelo de domínio da versão Flask, agora mapeado com **JPA/Hibernate**:

- **Usuario** `1 --- *` **Projeto** (um usuário é responsável por vários projetos)
- **Projeto** `1 --- *` **Tarefa** (um projeto possui várias tarefas)

Enumerações do domínio (mapeadas como `VARCHAR` via `@Enumerated(EnumType.STRING)`):

| Enum            | Valores                              |
|------------------|---------------------------------------|
| `StatusUsuario`  | `ATIVO`, `INATIVO`, `BLOQUEADO`       |
| `StatusProjeto`  | `ATIVO`, `CONCLUIDO`, `CANCELADO`     |
| `StatusTarefa`   | `PENDENTE`, `FAZENDO`, `CONCLUIDA`    |
| `Prioridade`     | `BAIXA`, `MEDIA`, `ALTA`              |

Cada entidade expõe um método `toDTO()`, responsável por converter a entidade JPA em um `record` Java seguro para serialização em JSON (o `Usuario.toDTO()`, por exemplo, nunca expõe o campo `senha` — que também é anotado com `@JsonIgnore` como camada extra de proteção).

## Stack utilizada

- **Java 17**
- **Spring Boot 3.3** (Web, Data JPA, Security, Validation)
- **Spring Security** — autenticação/autorização stateless via JWT
- **jjwt (io.jsonwebtoken)** — geração e validação dos tokens JWT
- **springdoc-openapi** — geração automática do Swagger/OpenAPI 3
- **Flyway** — migrações versionadas do banco de dados
- **MySQL 8** — banco de dados relacional (driver `mysql-connector-j`)
- **Lombok** — redução de boilerplate em entidades e serviços
- **Maven** — build e gerenciamento de dependências
- **H2** (apenas em testes) — banco em memória para os testes automatizados
- **Docker / Docker Compose** — containerização

## Estrutura de pastas

```
projeto-api-spring/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/projetofullstack/api/
│   │   │   ├── ProjetoApiApplication.java     # Classe principal
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java        # Cadeia de segurança, rotas públicas, filtro JWT
│   │   │   │   └── OpenApiConfig.java         # Swagger com esquema Bearer
│   │   │   ├── security/
│   │   │   │   ├── JwtService.java            # Geração/validação de tokens
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── model/
│   │   │   │   ├── Usuario.java, Projeto.java, Tarefa.java
│   │   │   │   └── enums/                     # StatusUsuario, StatusProjeto, StatusTarefa, Prioridade
│   │   │   ├── repository/                    # UsuarioRepository, ProjetoRepository, TarefaRepository
│   │   │   ├── dto/
│   │   │   │   ├── UsuarioDTO.java, ProjetoDTO.java, TarefaDTO.java, ResponsavelResumoDTO.java
│   │   │   │   ├── request/                    # DTOs de entrada, com Bean Validation
│   │   │   │   └── response/                   # TokenResponse, RefreshResponse, ErroValidacaoResponse...
│   │   │   ├── service/                        # AuthService, UsuarioService, ProjetoService, TarefaService
│   │   │   ├── controller/                     # AuthController, UsuarioController, ProjetoController, TarefaController
│   │   │   └── exception/                      # Exceções customizadas + GlobalExceptionHandler
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           └── V1__criacao_inicial.sql     # Migração Flyway (schema inicial)
│   └── test/
│       ├── java/.../ProjetoApiApplicationTests.java
│       └── resources/application-test.yml       # Perfil de teste (H2 em memória)
├── Dockerfile                                    # Build multi-stage (Maven -> JRE)
├── docker-compose.yml                            # API + MySQL prontos para uso
├── .env.example
└── README.md
```

## Pré-requisitos

- Java 17+ (JDK)
- Maven 3.8+ (ou use o wrapper, se adicionado ao projeto)
- MySQL 8.x (local ou via Docker)
- Docker e Docker Compose (opcional, mas recomendado)

## Instalação e configuração

### Opção A: ambiente local (Maven + MySQL local)

```bash
# 1. Acesse a pasta do projeto
cd projeto-api-spring

# 2. Crie o banco de dados no MySQL (uma única vez)
mysql -u root -p -e "CREATE DATABASE projeto_fullstack_db;"

# 3. Copie o arquivo de variáveis de ambiente e ajuste conforme seu MySQL
cp .env.example .env
export $(cat .env | xargs)   # ou configure as variáveis de outra forma no seu SO

# 4. Rode a aplicação (o Flyway aplica as migrações automaticamente na subida)
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

Para gerar o `.jar` executável:

```bash
mvn -DskipTests package
java -jar target/projeto-api.jar
```

### Opção B: Docker Compose (recomendado)

Sobe a API e o MySQL já configurados, sem necessidade de instalar Java/Maven localmente:

```bash
docker compose up --build
```

Isso irá:
1. Subir um container MySQL 8 com o banco `projeto_fullstack_db` já criado (porta `3307` no host, para não conflitar com a versão Flask do projeto, que usa `3306`);
2. Buildar a imagem da API em duas etapas (build com Maven + runtime enxuto com JRE);
3. Aplicar as migrações Flyway automaticamente na inicialização da aplicação;
4. Iniciar a API em `http://localhost:8080`.

## Variáveis de ambiente

Veja `.env.example`. As principais são:

| Variável                          | Descrição                                        | Padrão                     |
|-----------------------------------|-----------------------------------------------------|-----------------------------|
| `DB_USER`                         | Usuário do MySQL                                     | `root`                     |
| `DB_PASSWORD`                     | Senha do MySQL                                       | `root`                     |
| `DB_HOST`                         | Host do MySQL                                        | `localhost`                |
| `DB_PORT`                         | Porta do MySQL                                       | `3306`                     |
| `DB_NAME`                         | Nome do banco de dados                               | `projeto_fullstack_db`     |
| `JWT_SECRET_KEY`                  | Chave secreta usada para assinar os tokens JWT (mín. 32 caracteres) | —      |
| `JWT_ACCESS_TOKEN_EXPIRES_MINUTES`| Validade do access token, em minutos                 | `60`                        |
| `JWT_REFRESH_TOKEN_EXPIRES_DAYS`  | Validade do refresh token, em dias                   | `30`                        |
| `PORT`                            | Porta HTTP da aplicação                              | `8080`                      |

> ⚠️ Em produção, sempre defina `JWT_SECRET_KEY` com um valor forte, único e com pelo menos 32 caracteres — nunca utilize o valor padrão do `.env.example`.

## Migrações do banco de dados (Flyway)

Diferente da versão Flask (que usa Alembic), aqui as migrações ficam em `src/main/resources/db/migration/` e são aplicadas **automaticamente** pelo Flyway sempre que a aplicação sobe (`spring.flyway.enabled=true`).

A migração inicial (`V1__criacao_inicial.sql`) cria as tabelas `usuarios`, `projetos` e `tarefas` com o mesmo nome de tabelas/colunas usado na versão Flask — o que permite, se desejado, apontar ambas as APIs para o **mesmo banco de dados**.

Para novas alterações no modelo, basta adicionar um novo arquivo `V2__descricao.sql`, `V3__descricao.sql` etc. em `db/migration/`; o Flyway detecta e aplica automaticamente na próxima subida.

`spring.jpa.hibernate.ddl-auto` está propositalmente configurado como `validate`: o Hibernate nunca altera o schema sozinho — quem manda é o Flyway.

## Documentação Swagger

Com a aplicação em execução, a documentação interativa (Swagger UI, gerada automaticamente pelo springdoc-openapi) fica disponível em:

```
http://localhost:8080/api/docs
```

O JSON da especificação OpenAPI pode ser consultado em:

```
http://localhost:8080/v3/api-docs
```

Para testar endpoints protegidos diretamente pela interface do Swagger, clique em **Authorize**, informe o `accessToken` (sem o prefixo `Bearer`, o Swagger adiciona automaticamente) e execute as requisições normalmente.

Um endpoint simples de verificação de disponibilidade (fora do Swagger) também está disponível em `GET /health`.

## Autenticação JWT

O fluxo de autenticação segue o padrão *access token + refresh token*, idêntico ao da versão Flask:

1. **Registro** (`POST /api/auth/registrar`) — cria um novo usuário.
2. **Login** (`POST /api/auth/login`) — retorna `accessToken` e `refreshToken`. Internamente, a autenticação é delegada ao `AuthenticationManager` do Spring Security, que usa `CustomUserDetailsService` + `BCryptPasswordEncoder`; usuários com status diferente de `ATIVO` são automaticamente rejeitados (mapeados para `disabled=true` no `UserDetails`).
3. Para acessar endpoints protegidos, envie o cabeçalho:
   ```
   Authorization: Bearer <accessToken>
   ```
4. Quando o `accessToken` expirar, use `POST /api/auth/refresh` enviando o `refreshToken` no cabeçalho `Authorization` para obter um novo `accessToken`, sem precisar logar novamente.

Todos os endpoints de `/api/usuarios`, `/api/projetos` e `/api/tarefas` exigem um `accessToken` válido (`JwtAuthenticationFilter` valida o token e popula o `SecurityContext` do Spring em cada requisição).

### Exemplo com cURL

```bash
# Registrar
curl -X POST http://localhost:8080/api/auth/registrar \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva",
    "cpf": "123.456.789-00",
    "email": "maria@example.com",
    "senha": "senhaForte123",
    "dataNascimento": "1995-04-12"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "maria@example.com", "senha": "senhaForte123"}'

# Endpoint protegido
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <accessToken>"
```

## Referência da API

Base URL: `http://localhost:8080/api`

### Auth (`/auth`)

| Método | Rota               | Autenticação        | Descrição                                   |
|--------|--------------------|----------------------|-----------------------------------------------|
| POST   | `/auth/registrar`  | Não                  | Cria (registra) um novo usuário               |
| POST   | `/auth/login`      | Não                  | Autentica e retorna `accessToken`/`refreshToken` |
| POST   | `/auth/refresh`    | Refresh token         | Gera um novo `accessToken`                    |
| GET    | `/auth/me`         | Access token          | Retorna os dados do usuário autenticado       |

### Usuários (`/usuarios`)

| Método | Rota                  | Descrição                                              |
|--------|------------------------|------------------------------------------------------------|
| GET    | `/usuarios`            | Lista usuários (filtros: `status`; paginação Spring: `page`, `size`, `sort`) |
| POST   | `/usuarios`            | Cria um usuário (uso administrativo)                        |
| GET    | `/usuarios/{id}`       | Busca um usuário pelo id                                    |
| PUT    | `/usuarios/{id}`       | Atualiza um usuário (parcial ou total)                       |
| DELETE | `/usuarios/{id}`       | Remove um usuário                                            |

### Projetos (`/projetos`)

| Método | Rota                             | Descrição                                                        |
|--------|-----------------------------------|-----------------------------------------------------------------------|
| GET    | `/projetos`                       | Lista projetos (filtros: `status`, `responsavelId`; paginação Spring)   |
| POST   | `/projetos`                       | Cria um projeto vinculado a um usuário responsável                       |
| GET    | `/projetos/{id}`                  | Busca um projeto pelo id                                                  |
| PUT    | `/projetos/{id}`                  | Atualiza um projeto (parcial ou total)                                     |
| DELETE | `/projetos/{id}`                  | Remove um projeto (e suas tarefas, em cascata)                             |
| GET    | `/projetos/{id}/tarefas`          | Lista as tarefas de um projeto específico                                  |

### Tarefas (`/tarefas`)

| Método | Rota                  | Descrição                                                                    |
|--------|------------------------|------------------------------------------------------------------------------|
| GET    | `/tarefas`              | Lista tarefas (filtros: `status`, `prioridade`, `projetoId`; paginação Spring) |
| POST   | `/tarefas`              | Cria uma tarefa vinculada a um projeto                                          |
| GET    | `/tarefas/{id}`         | Busca uma tarefa pelo id                                                         |
| PUT    | `/tarefas/{id}`         | Atualiza uma tarefa (parcial ou total)                                            |
| DELETE | `/tarefas/{id}`         | Remove uma tarefa                                                                 |

> Todos os endpoints acima (exceto `registrar`, `login` e `refresh`) exigem o cabeçalho `Authorization: Bearer <accessToken>`. A paginação segue o padrão do Spring Data (`?page=0&size=20&sort=nome,asc`). Consulte o Swagger (`/api/docs`) para o schema completo de requisição/resposta de cada rota, incluindo exemplos.

## Códigos de erro padronizados

| Código | Situação                                                          |
|--------|--------------------------------------------------------------------|
| 400    | Erro de validação dos dados enviados (Bean Validation)              |
| 401    | Token ausente, inválido, expirado, ou credenciais incorretas no login |
| 403    | Usuário autenticado, porém com status `INATIVO`/`BLOQUEADO`, ou acesso negado |
| 404    | Recurso não encontrado                                              |
| 409    | Conflito (e-mail ou CPF já cadastrados)                              |
| 500    | Erro interno do servidor                                            |

Erros de validação seguem o formato:

```json
{ "mensagem": "Erro de validação", "erros": { "campo": "detalhe do erro" } }
```

Demais erros seguem o formato:

```json
{ "mensagem": "descrição do erro" }
```

## Testes automatizados

O projeto inclui testes de fumaça (`ProjetoApiApplicationTests`) que sobem o contexto completo do Spring com um banco **H2 em memória** (perfil `test`, sem depender de um MySQL real) e validam:

- Que o contexto da aplicação sobe corretamente;
- Que endpoints protegidos retornam `401` sem token;
- O fluxo completo de registro → login → acesso a `/api/auth/me` com o `accessToken` retornado.

Para rodar os testes:

```bash
mvn test
```

## Deploy em produção

- Gere o artefato com `mvn -DskipTests package` e execute `java -jar target/projeto-api.jar`, ou utilize o `Dockerfile` (build multi-stage já otimizado para produção).
- Configure `JWT_SECRET_KEY` com um valor forte e as credenciais reais do MySQL via variáveis de ambiente — nunca use os valores padrão.
- As migrações Flyway são aplicadas automaticamente no start da aplicação; garanta que o usuário do banco tenha permissão de `CREATE`/`ALTER TABLE` no ambiente de deploy, ou aplique as migrações antecipadamente com `mvn flyway:migrate`.
- Considere colocar a aplicação atrás de um proxy reverso (nginx, por exemplo) e habilitar HTTPS.

## Nota sobre verificação de build neste ambiente

Este projeto foi escrito seguindo as convenções padrão do Spring Boot 3 / Java 17 (Spring Web, Spring Data JPA, Spring Security, springdoc-openapi, Flyway, jjwt, Lombok). O ambiente onde este código foi gerado não possui acesso de rede ao Maven Central, então **não foi possível rodar `mvn compile`/`mvn test` para validar o build de ponta a ponta** aqui (diferente da versão Flask, que foi testada de ponta a ponta contra um MySQL real).

Recomenda-se, ao rodar o projeto pela primeira vez:

```bash
mvn -DskipTests package   # valida a compilação
mvn test                  # roda os testes de fumaça com H2
```

Caso encontre algum erro de compilação pontual (nome de método, import, etc.), ele deve ser localizado e trivial de corrigir — a estrutura, a lógica de negócio e a configuração de segurança/JWT foram cuidadosamente revisadas manualmente.
