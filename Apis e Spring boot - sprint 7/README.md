# API Segurança — Autenticação, Hash de Senhas, JWT, RBAC e Swagger

API REST em **Java 21 + Spring Boot 4.2** com cadastro de usuários, senhas armazenadas com **hash BCrypt**, login com **JWT**, controle de acesso por perfil (**RBAC** — `comum` / `admin`) e documentação **Swagger/OpenAPI** com suporte a Bearer Token.

| Item | Tecnologia |
|---|---|
| Linguagem / framework | Java 21, Spring Boot 4.2 (Web MVC, Security, Data JPA, Validation) |
| Banco de dados | PostgreSQL 16 (via Docker Compose) |
| Hash de senha | BCrypt (custo 12) — `BCryptPasswordEncoder` do Spring Security |
| Token | JWT HS256 — biblioteca `jjwt` 0.12 |
| Documentação | springdoc-openapi 3 (Swagger UI) em **`/api-docs`** |
| Testes | JUnit 5 + MockMvc + H2 em memória |

Documentação complementar de banco de dados, rotas e diagramas UML: **[docs/DOCUMENTACAO_BANCO_DE_DADOS.md](docs/DOCUMENTACAO_BANCO_DE_DADOS.md)**.

---

## Como executar

### 1. Pré-requisitos
- JDK 21
- Docker Desktop (para o PostgreSQL) — ou um PostgreSQL local

### 2. Configurar o `.env`
Copie o modelo e preencha os valores:

```bash
cp .env.example .env
```

| Variável | Descrição |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL |
| `JWT_SECRET` | Segredo que assina o JWT (**mínimo 32 caracteres**). Gere com `openssl rand -base64 64` |
| `JWT_EXPIRATION_MINUTES` | Validade do token (padrão 60) |
| `ADMIN_EMAIL`, `ADMIN_SENHA` | Administrador criado automaticamente na primeira execução |

> O arquivo `.env` está no `.gitignore` e **nunca** é enviado ao GitHub. Apenas o `.env.example` (sem segredos reais) é versionado.

### 3. Subir o banco e a API

```bash
docker compose up -d          # sobe o PostgreSQL (usa o DB_PASSWORD do .env)
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

No IntelliJ basta rodar a classe `Api.seguranca.Application` (o `.env` é lido automaticamente da pasta do projeto).

### 4. Testar
- Swagger UI: **http://localhost:8080/api-docs**
- Especificação OpenAPI (JSON): http://localhost:8080/v3/api-docs
- Testes automatizados: `./mvnw test`

---

## Rotas da API

| Método | Rota | Acesso | Descrição | Respostas |
|---|---|---|---|---|
| POST | `/register` | Pública | Cadastra usuário (perfil `comum`), senha salva com hash | 201, 400, 409 |
| POST | `/login` | Pública | Valida credenciais e devolve o JWT | 200, 400, 401 |
| GET | `/perfil` | Autenticado (qualquer perfil) | Dados do usuário dono do token | 200, 401 |
| GET | `/usuarios` | Somente `admin` | Lista todos os usuários | 200, 401, 403 |
| GET | `/usuarios/{id}` | Somente `admin` | Busca usuário por id | 200, 401, 403, 404 |
| PATCH | `/usuarios/{id}/perfil` | Somente `admin` | Altera o perfil (`comum`/`admin`) | 200, 400, 401, 403, 404, 422 |
| DELETE | `/usuarios/{id}` | Somente `admin` | Exclui usuário | 204, 401, 403, 404, 422 |
| GET | `/api-docs` | Pública | Swagger UI | 200 |

### Exemplos

**Registro**
```http
POST /register
Content-Type: application/json

{ "nome": "Maria Silva", "email": "maria@exemplo.com", "senha": "Senha@123" }
```
```json
201 Created
{ "id": 2, "nome": "Maria Silva", "email": "maria@exemplo.com", "perfil": "comum", "criadoEm": "2026-12-12T21:35:47.929" }
```
Repare que **a resposta não contém o campo `senha`** — nem em texto, nem o hash.

**Login**
```http
POST /login
Content-Type: application/json

{ "email": "maria@exemplo.com", "senha": "Senha@123" }
```
```json
200 OK
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "tipo": "Bearer", "expiraEmSegundos": 3600, "usuario": { ... } }
```
Payload do token (decodificado):
```json
{ "sub": "2", "perfil": "comum", "email": "maria@exemplo.com", "iat": 1797111348, "exp": 1797114948 }
```

**Rota protegida**
```http
GET /perfil
Authorization: Bearer <token>
```

**Usuário comum tentando excluir (RBAC)**
```json
DELETE /usuarios/2  ->  403 Forbidden
{ "status": 403, "erro": "Forbidden", "mensagem": "Acesso negado: esta rota exige o perfil 'admin'.", "caminho": "/usuarios/2", ... }
```

---

## Como cada parte da atividade foi implementada

### Parte 1 — Manipulação e validação de dados
- **Modelo/tabela** `usuarios`: [`model/Usuario.java`](src/main/java/Api/seguranca/model/Usuario.java) — `id`, `nome`, `email` (**UNIQUE**), `senha`, `perfil` (`comum`/`admin`) e `criado_em`.
- **Rota pública** `POST /register`: [`controller/AuthController.java`](src/main/java/Api/seguranca/controller/AuthController.java).
- **Validação** com Bean Validation em [`dto/RegisterRequest.java`](src/main/java/Api/seguranca/dto/RegisterRequest.java) (nome obrigatório, e-mail válido, senha de 8 a 72 caracteres). E-mail duplicado retorna **409**.
- **Hash de senha**: [`service/AuthService.java`](src/main/java/Api/seguranca/service/AuthService.java) chama `passwordEncoder.encode()` (BCrypt, custo 12, com *salt* aleatório) **antes** de salvar. No banco fica algo como `$2a$12$YILlXRdclX...`.
- Todo cadastro público recebe perfil `comum` — não é possível se registrar como admin.

### Parte 2 — Login e proteção com JWT
- `POST /login` busca o usuário pelo e-mail e usa `passwordEncoder.matches(senhaEnviada, hashDoBanco)`. Mensagem de erro genérica ("E-mail ou senha inválidos") para não revelar quais e-mails existem.
- [`security/JwtService.java`](src/main/java/Api/seguranca/security/JwtService.java) gera o token com **ID do usuário (`sub`) e perfil (`perfil`)** no payload, assinado com o `JWT_SECRET` do `.env`.
- **Middleware de autenticação**: [`security/JwtAuthenticationFilter.java`](src/main/java/Api/seguranca/security/JwtAuthenticationFilter.java) intercepta as requisições, lê `Authorization: Bearer <token>`, verifica assinatura e expiração e libera o acesso. Token inválido ou expirado → **401**.

### Parte 3 — RBAC e documentação
- **Middleware de autorização**: [`security/AdminAuthorizationFilter.java`](src/main/java/Api/seguranca/security/AdminAuthorizationFilter.java) roda depois do filtro JWT e bloqueia as rotas `/usuarios/**` (ex.: `DELETE /usuarios/{id}`) quando o perfil não é `admin`, retornando **403 Forbidden**. A mesma regra também está no [`SecurityConfig`](src/main/java/Api/seguranca/security/SecurityConfig.java) (`hasRole("ADMIN")`) como defesa em profundidade.
- **Swagger UI** em `/api-docs`, configurado em [`config/OpenApiConfig.java`](src/main/java/Api/seguranca/config/OpenApiConfig.java) com esquema de segurança **HTTP Bearer (JWT)**. Todos os endpoints listam parâmetros, corpo de entrada e *schemas* de resposta (inclusive os de erro).
- Para testar no Swagger: `POST /login` → copiar o `token` → botão **Authorize** → colar o token → executar as rotas com cadeado.

![Endpoints no Swagger](docs/imagens/swagger-endpoints.png)

![Botão Authorize com Bearer Token](docs/imagens/swagger-authorize.png)

![GET /perfil executado pelo Swagger com token](docs/imagens/swagger-get-perfil.png)

### Boas práticas aplicadas
- A senha **nunca** é retornada: as respostas usam o DTO `UsuarioResponse`, que não tem o campo `senha`.
- `JWT_SECRET` e senha do banco ficam no `.env`, que está no `.gitignore`.
- API *stateless* (sem sessão), CSRF desativado por não usar cookies, erros em JSON padronizado (`ErroResponse`).
- O admin não pode excluir nem rebaixar a própria conta (evita ficar sem administrador).
- **HTTPS em produção**: em `localhost` usamos HTTP, mas em produção o token deve trafegar apenas sobre HTTPS (TLS), senão pode ser interceptado (*Man-in-the-Middle*).

### Estrutura do projeto
```
src/main/java/Api/seguranca
├── Application.java
├── config/       OpenApiConfig (Swagger), AdminInicializador (cria o 1º admin)
├── controller/   AuthController, PerfilController, UsuarioAdminController   <- arquivos de rotas
├── dto/          RegisterRequest, LoginRequest, LoginResponse, UsuarioResponse, AlterarPerfilRequest, ErroResponse
├── exception/    exceções de negócio + GlobalExceptionHandler
├── model/        Usuario, Perfil, PerfilConverter
├── repository/   UsuarioRepository
├── security/     JwtService, JwtAuthenticationFilter, AdminAuthorizationFilter, SecurityConfig, UsuarioAutenticado
└── service/      AuthService, UsuarioService
src/main/resources/application.properties   <- configurações
database/schema.sql                         <- script SQL de referência
docs/                                       <- documentação de BD, rotas e diagramas UML
```

---

## Parte 4 — Reflexão

### Por que armazenar senhas em texto plano (ou com criptografia reversível) é uma das maiores falhas de segurança?

Porque, em caso de invasão ou vazamento do banco de dados (SQL Injection, backup exposto, funcionário mal-intencionado, servidor comprometido), **todas as senhas ficam imediatamente disponíveis** para o atacante. Como a maioria das pessoas reutiliza a mesma senha em vários serviços, o estrago não fica restrito ao nosso sistema: o atacante passa a ter acesso a e-mails, redes sociais e contas bancárias dos usuários (*credential stuffing*).

A **criptografia reversível** (ex.: AES) não resolve o problema, apenas o desloca: se existe uma chave capaz de descriptografar, basta o invasor obter essa chave (que normalmente está no mesmo servidor) para recuperar todas as senhas.

O **hash** é uma função de **mão única**: transforma a senha em uma sequência fixa de caracteres e **não existe operação para voltar** ao valor original. Para fazer login, o sistema não "descriptografa" nada; ele aplica o hash na senha digitada e compara com o hash armazenado (`BCrypt.matches`). Além disso, o BCrypt:
- usa um **salt aleatório** por senha — duas pessoas com a mesma senha geram hashes diferentes, o que inutiliza tabelas pré-computadas (*rainbow tables*);
- é **propositalmente lento** (fator de custo 12) — tentar bilhões de combinações por força bruta se torna inviável.

Assim, mesmo que o banco vaze, o invasor obtém apenas hashes inúteis, e não as senhas.

### Por que a documentação via Swagger/OpenAPI não é apenas uma "formalidade"?

1. **Padroniza o contrato da API**: a especificação OpenAPI descreve exatamente quais rotas existem, que dados cada uma recebe, quais campos são obrigatórios, quais status HTTP podem ser retornados e o formato de cada resposta. Front-end, mobile e outras equipes integram com base nesse contrato, o que **evita erros de integração** ("o campo é `senha` ou `password`?", "retorna 401 ou 403?").
2. **É uma ferramenta de segurança**: ao documentar explicitamente quais rotas são públicas e quais exigem Bearer Token e perfil admin, a equipe enxerga e revisa a superfície de ataque da API. Fica fácil perceber uma rota sensível sem cadeado ou um *schema* de resposta que expõe um campo indevido (como a senha).
3. **Agiliza testes**: o Swagger UI permite fazer login, colar o token no botão *Authorize* e testar rotas protegidas e o bloqueio 403 **direto no navegador**, sem Postman e sem escrever código, inclusive pelo professor ou por um novo membro da equipe.
4. **Facilita a manutenção**: a documentação é gerada a partir do próprio código, então permanece atualizada. Novos desenvolvedores entendem o sistema rapidamente, e o contrato pode ser usado para gerar clientes automaticamente e para testes de contrato.

Em resumo: o **hash** protege os dados dos usuários mesmo no pior cenário (vazamento), e o **Swagger/OpenAPI** transforma a API em um produto documentado, testável e seguro de integrar.
