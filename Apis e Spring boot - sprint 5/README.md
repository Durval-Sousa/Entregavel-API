# API de Usuários — Java / Spring Boot

API REST desenvolvida em Java 21 com Spring Boot 3.4, focada em validação de entrada, tratamento global de exceções e padronização de mensagens de erro.

## Tecnologias

- Java 21
- Spring Boot 3.4.0
- Spring Web
- Spring Validation (Jakarta Bean Validation)
- Maven

## Como Executar

```bash
./mvnw spring-boot:run
```

A API sobe na porta `8080`: `http://localhost:8080`

## Endpoints

### POST /usuarios

Cadastra um novo usuário.

**Requisição:**
```json
{
  "nome": "Durval Sousa",
  "email": "durval@email.com",
  "idade": 20,
  "senha": "123456"
}
```

**Resposta (201 Created):**
```json
{
  "id": 1,
  "nome": "Durval Sousa",
  "email": "durval@email.com",
  "idade": 20,
  "criadoEm": "2026-12-03T10:00:00"
}
```

### GET /usuarios/{email}

Busca usuário por e-mail.

## Padrão de Resposta de Erro

Todas as falhas seguem este formato:

```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Os dados fornecidos são inválidos.",
  "details": [
    { "field": "email", "message": "O formato do e-mail está incorreto." }
  ],
  "timestamp": "2026-12-03T10:00:00Z"
}
```

## Códigos de Erro

| Situação | Status | Código |
|----------|--------|--------|
| Campos inválidos | 400 | `VALIDATION_ERROR` |
| E-mail duplicado | 409 | `USER_ALREADY_EXISTS` |
| Regra de negócio (ex: menor de 18) | 422 | `INSUFFICIENT_FUNDS` |
| Rota não encontrada | 404 | `ROUTE_NOT_FOUND` |
| Erro interno | 500 | `INTERNAL_SERVER_ERROR` |

---

## Parte 4 — Reflexão

**Por que expor o stack trace diretamente para o usuário final é uma falha de segurança gravíssima?**

O stack trace revela detalhes internos do servidor: estrutura de pastas, nomes de classes, versões de bibliotecas e caminhos de arquivos. Um atacante pode usar essas informações para mapear vulnerabilidades e planejar ataques. O usuário final deve receber apenas uma mensagem genérica, enquanto o detalhe fica nos logs internos.

**Como um padrão consistente de mensagens de erro ajuda os desenvolvedores frontend?**

Permite que o frontend trate falhas de forma automatizada e previsível. Sabendo exatamente quais campos esperar (`status`, `error`, `message`, `details`, `timestamp`), o desenvolvedor pode criar componentes genéricos que interpretam erros sem "achismo", reduzindo tempo de integração e manutenção.
