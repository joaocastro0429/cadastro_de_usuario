# API de Cadastro de Usuários

API REST desenvolvida com Java 17 e Spring Boot para cadastro, autenticação e gerenciamento de usuários. O projeto utiliza PostgreSQL, Spring Data JPA, Spring Security e tokens JWT.

## Tecnologias

- Java 17
- Spring Boot
- Maven
- Spring Web MVC
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Security
- JWT (Auth0 java-jwt)
- Springdoc OpenAPI / Swagger UI
- JUnit 5 e Spring Boot Test

## Funcionalidades

- Cadastro de usuários
- Autenticação por e-mail e senha
- Geração de token JWT
- Busca de usuário por e-mail
- Atualização de dados do usuário
- Exclusão de usuário
- Cadastro associado a endereços e telefones (conforme o modelo de entidades)

As senhas são codificadas com BCrypt antes de serem persistidas e não são incluídas nas respostas JSON da API.

## Pré-requisitos

- JDK 17
- PostgreSQL em execução
- Banco de dados criado com o nome `usuarios`

## Configuração

A aplicação lê as configurações do banco de dados por variáveis de ambiente. Os valores abaixo são os padrões locais definidos em `application.properties`:

| Variável | Finalidade | Padrão local |
| --- | --- | --- |
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/usuarios` |
| `DB_USERNAME` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | vazio |
| `DDL_AUTO` | Estratégia de atualização do schema | `update` |
| `SHOW_SQL` | Exibir SQL no log | `false` |
| `JWT_SECRET` | Segredo usado para assinar tokens JWT | vazio (chave temporária gerada ao iniciar) |

Configure `DB_PASSWORD` com a senha do seu PostgreSQL antes de iniciar a aplicação. Para ambientes persistentes ou produção, configure também `JWT_SECRET` com um segredo forte de pelo menos 32 bytes. Se o segredo não for configurado, a aplicação gera uma chave temporária em memória e os tokens deixam de ser válidos após reiniciar o serviço.

Não versione senhas, tokens ou segredos reais. O arquivo `.env.example` contém apenas nomes e valores ilustrativos; configure as variáveis no ambiente em que a aplicação será executada.

## Executar a aplicação

No Linux/macOS:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/usuarios"
export DB_USERNAME="postgres"
export DB_PASSWORD="sua_senha"
export JWT_SECRET="substitua-por-um-segredo-forte-com-pelo-menos-32-bytes"
./mvnw spring-boot:run
```

No Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/usuarios"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha"
$env:JWT_SECRET="substitua-por-um-segredo-forte-com-pelo-menos-32-bytes"
.\mvnw.cmd spring-boot:run
```

A API ficará disponível, por padrão, em `http://localhost:8080`.

## Documentação Swagger

Com a aplicação em execução, acesse:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoints

A rota-base dos recursos de usuário é `/usuario`.

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| POST | `/usuario` | Público | Cadastrar usuário |
| POST | `/usuario/login` | Público | Autenticar e receber JWT |
| GET | `/usuario/{email}` | JWT | Buscar usuário por e-mail |
| PUT | `/usuario/{email}` | JWT | Atualizar usuário |
| DELETE | `/usuario/{email}` | JWT | Excluir usuário |

### Cadastrar usuário

```http
POST /usuario
Content-Type: application/json
```

Exemplo de corpo:

```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "senha": "uma-senha-forte"
}
```

### Login

```http
POST /usuario/login
Content-Type: application/json
```

Exemplo de corpo:

```json
{
  "email": "maria@example.com",
  "senha": "uma-senha-forte"
}
```

A resposta contém o token JWT precedido por `Bearer `. Envie o token nas rotas protegidas usando o cabeçalho:

```http
Authorization: Bearer SEU_TOKEN
```

### Buscar, atualizar e excluir

Use o e-mail como parte do caminho, codificando caracteres especiais quando necessário:

```http
GET /usuario/maria%40example.com
PUT /usuario/maria%40example.com
DELETE /usuario/maria%40example.com
```

A atualização recebe um JSON com os campos que deseja alterar, por exemplo:

```json
{
  "nome": "Maria Souza"
}
```

## Testes

Execute a suíte de testes com:

```bash
./mvnw test
```

No Windows, use `./mvnw.cmd test`. O teste de contexto atual inicializa o Spring Boot e, portanto, precisa das dependências de infraestrutura configuradas, incluindo o PostgreSQL.

## Observações e próximos passos

- O projeto ainda pode evoluir com DTOs específicos para entrada e saída, validação de campos, paginação e testes automatizados de cada endpoint.
- Para produção, prefira migrações versionadas de banco (por exemplo, Flyway ou Liquibase) em vez de depender de `ddl-auto=update`.
- Configure HTTPS e segredos por um gerenciador de segredos no ambiente de implantação.
- Revise as regras de autorização para garantir que usuários autenticados só possam consultar, alterar ou excluir os recursos que têm permissão para acessar.

## Licença

Nenhuma licença foi especificada até o momento.
