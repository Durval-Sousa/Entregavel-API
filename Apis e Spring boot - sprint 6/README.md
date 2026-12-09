# API de Produtos — Java / Spring Boot

API REST desenvolvida em Java 21 com Spring Boot 3.4, focada em paginação, ordenação, filtros e metadados de paginação com links de navegação (HATEOAS).

## Tecnologias

- Java 21
- Spring Boot 3.4.0
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring HATEOAS
- Banco H2 (em memória)
- Maven

## Como Executar

```bash
./mvnw spring-boot:run
```

A API sobe na porta `8080`: `http://localhost:8080`

Ao iniciar, o banco H2 é populado com 15 produtos de exemplo.

## Endpoints

### GET /produtos

Lista produtos com paginação, ordenação e filtros.

**Query Parameters:**

| Parâmetro | Tipo | Descrição | Exemplo |
|-----------|------|-----------|---------|
| `page` | int | Página atual (começa em 1) | `?page=1` |
| `limit` | int | Itens por página (máximo 100) | `?limit=10` |
| `sort` | string | Campo para ordenação | `?sort=preco` |
| `order` | string | Direção: `asc` ou `desc` | `?order=desc` |
| `categoria` | string | Filtro por categoria | `?categoria=Eletrônicos` |
| `ativo` | boolean | Filtro por status | `?ativo=true` |
| `minPrice` | decimal | Preço mínimo (intervalo) | `?minPrice=100` |
| `maxPrice` | decimal | Preço máximo (intervalo) | `?maxPrice=500` |

**Exemplo:**
```http
GET /produtos?page=1&limit=5&sort=preco&order=desc
```

Se `limit` for maior que 100, a API força o valor para 100.

## Padrão de Resposta

```json
{
  "data": [
    {
      "id": 2,
      "nome": "iPhone 15",
      "categoria": "Eletrônicos",
      "preco": 5500.00,
      "ativo": true
    }
  ],
  "meta": {
    "totalItems": 15,
    "itemsPerPage": 5,
    "currentPage": 1,
    "totalPages": 3,
    "links": {
      "first": "http://localhost:8080/produtos?page=1&limit=5",
      "prev": null,
      "self": "http://localhost:8080/produtos?page=1&limit=5",
      "next": "http://localhost:8080/produtos?page=2&limit=5",
      "last": "http://localhost:8080/produtos?page=3&limit=5"
    }
  }
}
```

---

## Parte 4 — Reflexão

**Por que uma API nunca deve retornar todos os registros do banco de dados de uma vez (ex: SELECT * sem LIMIT)?**

Retornar todos os registros pode causar esgotamento de memória (Out Of Memory) no servidor, pois todos os dados precisam ser carregados na RAM e convertidos em JSON. Além disso, a resposta gigante sobrecarrega a rede e deixa o frontend lento ou travado. Com paginação, a API entrega apenas uma fatia dos dados, mantendo o desempenho estável mesmo com o banco crescendo.

**Como um padrão consistente de metadados de paginação melhora a vida do desenvolvedor que consome essa API no frontend?**

Com metadados previsíveis (`totalItems`, `itemsPerPage`, `currentPage`, `totalPages` e `links`), o desenvolvedor frontend consegue criar componentes de paginação genéricos e reutilizáveis. Ele não precisa calcular o total de páginas nem montar URLs manualmente, pois basta usar os links `first`, `prev`, `next` e `last`. Isso reduz erros e acelera a integração.
