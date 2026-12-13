# API de usuários — Spring Boot

API de gerenciamento de usuários integrada ao PostgreSQL, com autenticação JWT, perfis `admin` e `comum` e documentação Swagger.

## Escopo e situação da documentação

Este guia foi preparado com as informações e os testes relatados durante a integração. O código-fonte completo não foi inspecionado para produzir este documento. Portanto, rotas não confirmadas, nomes de variáveis, versões e regras específicas não são inventados. Confira esses detalhes no projeto e no Swagger.

A aplicação compilou e iniciou conforme relato do responsável. Isso não comprova, isoladamente, aprovação de todos os testes de CRUD, filtros, paginação ou respostas de erro.

## Organização sugerida

```text
entrega-api-spring-boot/
├── README.md
├── Documentacao_API_Spring_Boot.docx
├── .gitignore
├── pom.xml                         # se o projeto usar Maven
├── mvnw e mvnw.cmd                 # se existentes
├── .mvn/                           # se existente
├── src/
│   ├── main/java/                  # código atual
│   ├── main/resources/             # configuração sem segredos
│   └── test/java/                  # testes existentes
├── postman/                        # coleção real exportada
└── evidencias/                     # resultados reais dos testes
```

A árvore é orientativa: não representa arquivos automaticamente gerados nem exige reorganizar os pacotes Java. Se o projeto usa Gradle, mantenha seus arquivos existentes.

## Tecnologias e pré-requisitos

- Java e Spring Boot nas versões definidas no arquivo de build.
- Ferramenta de build do projeto: conferir `pom.xml` ou arquivos Gradle.
- PostgreSQL; o ambiente de banco demonstrado utiliza a versão 16.16.
- Docker, caso seja utilizado o container de banco do ambiente demonstrado.
- Swagger UI e cliente HTTP como Postman ou Insomnia para testes.

Não foram confirmadas versões de Java, Spring Boot ou dependências. Use as versões efetivamente configuradas no projeto.

## Configuração do PostgreSQL

No ambiente demonstrado:

- Container: `auth-postgres`.
- Banco: `authdb`.
- Tabela: `public.usuarios`.
- Um mapeamento anteriormente observado foi porta 5433 do host para 5432 do container. Confirme o mapeamento atual com `docker ps` antes de configurar a conexão.

A API precisa receber URL JDBC, usuário, senha do banco e a configuração de assinatura/validação JWT exigida pelo código. Consulte o arquivo de configuração para descobrir os nomes exatos das propriedades ou variáveis de ambiente; este documento não presume seus nomes.

Não publique valores reais de credenciais. Não substitua uma configuração local funcional sem necessidade.

Os scripts e a documentação do banco foram preparados como pacote separado de Banco de Dados. Esse pacote deve acompanhar a entrega ou ser indicado por um caminho/link real. O DDL não deve ser executado novamente sobre a tabela já existente.

## Como iniciar

1. Abra a raiz que contém o arquivo de build.
2. Inicie o PostgreSQL utilizado pelo projeto. Para o container existente, se estiver parado: `docker start auth-postgres`. Esse comando não cria um container novo.
3. Configure as propriedades exigidas pela aplicação, sem versionar segredos.
4. Execute a classe principal Spring Boot no IntelliJ ou utilize a ferramenta de build existente.
5. Confira o log de inicialização e a porta real antes de abrir o Swagger.

Se o projeto utiliza Maven Wrapper e o plugin Spring Boot já está configurado, no PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Para executar os testes existentes em um projeto Maven com Wrapper:

```powershell
.\mvnw.cmd test
```

Esses comandos não foram executados pelo gerador desta documentação. A execução depende dos arquivos e da configuração real do projeto.

## Swagger e endpoints

O caminho informado para acesso à documentação foi `/api-docs`. Use a porta real mostrada nos logs. A porta 8080 foi utilizada apenas como referência durante as orientações, não como configuração definitivamente confirmada.

Foi utilizado o fluxo de cadastro identificado durante os testes como `POST /register`; confira seu caminho completo, eventual prefixo e o esquema de entrada no Swagger. Não se presume que o login ou o CRUD usem caminhos específicos.

| Operação | Como identificar |
|---|---|
| Cadastro | Operação de cadastro apresentada no Swagger; confirmar `POST /register` e prefixos |
| Login | Operação de autenticação apresentada no Swagger |
| Consulta/listagem | Operações de usuários do projeto |
| Atualização e exclusão | Operações de usuários do projeto |
| Filtros e paginação | Parâmetros efetivamente expostos no Swagger |

Não envie `perfil` no cadastro se ele não integrar o contrato de entrada. Siga os campos e as validações apresentados pela aplicação.

## Autenticação e autorização

O projeto utiliza JWT e distingue os perfis de aplicação `admin` e `comum`.

Fluxo conceitual: cadastrar uma conta de teste pelo fluxo permitido; autenticar; obter o token; apresentar o token em operações protegidas no formato exigido pela configuração. Para configuração Bearer, o cabeçalho é `Authorization: Bearer <token>`.

Não publique um token real na coleção ou nas evidências. Ter token válido não significa possuir autorização para todas as operações. A matriz exata de permissões de cada endpoint deve ser conferida no código e testada.

Os papéis PostgreSQL `entrega_admin` e `entrega_analista` pertencem aos testes do banco. Eles não se tornam automaticamente os perfis JWT e o teste SQL de DELETE negado não comprova HTTP 403 na API.

## Persistência

A tabela `public.usuarios` possui:

| Campo | Tipo PostgreSQL | Restrições |
|---|---|---|
| id | bigint | PRIMARY KEY, IDENTITY |
| nome | varchar(100) | NOT NULL |
| email | varchar(150) | NOT NULL, UNIQUE |
| senha | varchar(100) | NOT NULL; destinado ao hash |
| perfil | varchar(20) | CHECK admin/comum; NOT NULL |
| criado_em | timestamp(6) without time zone | NOT NULL |

Existe índice único em `LOWER(email)` e índice em `(perfil, id)`, além dos índices de chave primária e unicidade original.

Cadastros fictícios realizados pelo Swagger apareceram em consultas PostgreSQL. Isso demonstra persistência desses cadastros, não a aprovação de todo o CRUD.

O povoamento SQL separado gera hashes de valores aleatórios. Não foi demonstrada compatibilidade desses hashes com o encoder da API. Para testar login, utilize contas cadastradas pelo fluxo da aplicação.

## Validações e tratamento de erros

Durante a integração foram mencionados `UsuarioAutenticado.java` e `GlobalExceptionHandler.java`. A compilação e a inicialização foram informadas como bem-sucedidas após ajustes. A presença dessas classes não comprova todas as validações ou o mapeamento completo de erros.

O contrato real de mensagens, campos obrigatórios e respostas deve ser conferido no Swagger e nas saídas dos testes. Não se presume que toda violação de restrição no banco já seja convertida no status HTTP desejado.

## Roteiro de testes e evidências

| Cenário | Verificação pretendida | Situação nesta documentação |
|---|---|---|
| Inicialização | Aplicação inicia e conecta ao banco | Sucesso informado pelo responsável |
| Cadastro | Requisição válida persiste usuário | Cadastros fictícios observados no banco |
| Login | Credenciais válidas produzem token | Requer evidência HTTP específica |
| Consulta | Dados corretos e sem hash de senha | Requer evidência HTTP específica |
| Atualização | Alteração persistida | Requer evidência HTTP específica |
| Exclusão | Comportamento conforme autorização | Requer evidência HTTP específica |
| Filtros/paginação | Parâmetros alteram corretamente a resposta | SQL demonstrado; HTTP a comprovar |
| 400 | Entrada inválida conforme validações | A comprovar com resposta real |
| 401 | Falta/falha de autenticação em operação protegida | A comprovar com resposta real |
| 403 | Usuário autenticado sem permissão | A comprovar com resposta real |
| 404 | Recurso inexistente após passar pela segurança | A comprovar com resposta real |

A tabela é roteiro e registro de situação, não declaração de aprovação. Para testar 404 em endpoint protegido, utilize autenticação/autorização adequadas para não medir apenas 401 ou 403.

Guarde evidências reais em `evidencias/`, mostrando método, caminho, status e resposta sanitizada. Não exponha cabeçalho Authorization, senhas, hashes ou dados pessoais do administrador. Testes destrutivos devem usar somente registros fictícios descartáveis.

## Coleção Postman ou Insomnia

Exporte uma coleção real das operações da aplicação para `postman/` ou pasta equivalente do Insomnia. Inclua cadastro, autenticação, CRUD, filtros/paginação e cenários de erro que tenham sido configurados. Utilize variáveis de ambiente e remova seus valores sensíveis antes de exportar. Um JSON vazio não substitui a coleção.

A coleção não é gerada por este README e sua exportação ainda precisa ser confirmada.

## Segurança e limitações

- Não publicar `.env`, senha de banco, segredo JWT, tokens ou dados pessoais.
- Não retornar hashes de senha nos endpoints.
- Conferir o contrato real de autorização antes de declarar quem pode executar cada operação.
- Os diagramas e a divisão de responsabilidades na documentação são conceituais; não representam inspeção de todas as classes.
- Não há declaração de execução automatizada de testes sem saída real correspondente.
