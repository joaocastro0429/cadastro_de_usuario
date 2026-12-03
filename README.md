# API de Cadastro de Usuários

API REST desenvolvida com Java 17 e Spring Boot para cadastro, autenticação e gerenciamento de usuários, usando PostgreSQL, Spring Data JPA, Spring Security e JWT.

## Tecnologias

- Java 17 e Spring Boot
- Spring Web MVC, Spring Data JPA e Hibernate
- PostgreSQL
- Spring Security e Auth0 java-jwt
- Bean Validation
- Springdoc OpenAPI / Swagger UI
- Maven e JUnit 5

## Funcionalidades

- Cadastro de usuários com senha codificada usando BCrypt
- Login por e-mail e senha, com emissão de token JWT
- Consulta, atualização e exclusão de cadastro
- Validação dos dados de entrada
- Acesso restrito ao próprio cadastro: o e-mail informado na rota deve corresponder ao usuário autenticado
- Tratamento padronizado de erros
- Documentação interativa pelo Swagger

A senha não é incluída nas respostas JSON.

## Pré-requisitos

- JDK 17
- PostgreSQL em execução
- Banco de dados criado com o nome `usuarios`

## Configuração

A aplicação lê as configurações por variáveis de ambiente. Os valores padrão estão em `src/main/resources/application.properties`.

| Variável | Finalidade | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/usuarios` |
| `DB_USERNAME` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | vazio |
| `JWT_SECRET` | Segredo de assinatura JWT | vazio (chave temporária em memória) |
| `DDL_AUTO` | Estratégia de schema | `update` |
| `SHOW_SQL` | Exibir SQL no log | `false` |

Configure `DB_PASSWORD` conforme seu PostgreSQL. Para ambientes persistentes, defina `JWT_SECRET` com uma chave aleatória forte de pelo menos 32 bytes. Sem essa variável, uma chave temporária é gerada a cada inicialização e tokens anteriores deixam de funcionar após reiniciar a aplicação.

Linux/macOS:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/usuarios"
export DB_USERNAME="postgres"
export DB_PASSWORD="sua_senha_local"
export JWT_SECRET="substitua-por-uma-chave-aleatoria-com-pelo-menos-32-bytes"
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/usuarios"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha_local"
$env:JWT_SECRET="substitua-por-uma-chave-aleatoria-com-pelo-menos-32-bytes"
.\mvnw.cmd spring-boot:run
```

A API inicia, por padrão, em `http://localhost:8080`.

## Endpoints

Base: `/usuario`

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/usuario` | Público | Cadastrar usuário |
| POST | `/usuario/login` | Público | Autenticar e receber JWT |
| GET | `/usuario/{email}` | JWT | Consultar o próprio cadastro |
| PUT | `/usuario/{email}` | JWT | Atualizar o próprio cadastro |
| DELETE | `/usuario/{email}` | JWT | Excluir o próprio cadastro |

### Cadastro

```http
POST /usuario
Content-Type: application/json
```

```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "senha": "senha-forte-123",
  "endereco": [],
  "telefone": []
}
```

Sucesso: `201 Created`.

### Login

```http
POST /usuario/login
Content-Type: application/json
```

```json
{
  "email": "maria@example.com",
  "senha": "senha-forte-123"
}
```

A resposta contém o token no formato `Bearer <token>`.

### Autenticação nas rotas protegidas

Envie o token no cabeçalho:

```http
Authorization: Bearer SEU_TOKEN
```

### Consultar usuário

```http
GET /usuario/maria%40example.com
Authorization: Bearer SEU_TOKEN
```

### Atualizar usuário

Envie apenas os campos que deseja alterar:

```http
PUT /usuario/maria%40example.com
Authorization: Bearer SEU_TOKEN
Content-Type: application/json
```

```json
{
  "nome": "Maria Souza"
}
```

### Excluir usuário

```http
DELETE /usuario/maria%40example.com
Authorization: Bearer SEU_TOKEN
```

Sucesso: `204 No Content`.

## Respostas de erro

As respostas tratadas pela aplicação incluem timestamp, status, descrição do erro, mensagem e caminho da requisição.

- `400 Bad Request`: dados de entrada inválidos
- `401 Unauthorized`: autenticação ausente ou token inválido/expirado
- `403 Forbidden`: tentativa de acessar cadastro de outro usuário
- `404 Not Found`: usuário não encontrado
- `409 Conflict`: e-mail já cadastrado

## Swagger / OpenAPI

Com a aplicação em execução:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

No Swagger, use **Authorize** para informar o token JWT.

## Testes

Execute a suíte com:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

Há testes unitários para geração, validação, usuário associado e rejeição de token JWT. O teste de contexto da aplicação também está presente e depende da infraestrutura configurada, incluindo o PostgreSQL.

## Recomendações para produção

- Defina `JWT_SECRET` por variável de ambiente ou gestor de segredos; nunca versione segredos reais.
- Use HTTPS.
- Prefira Flyway ou Liquibase para migrações de banco em vez de depender de `ddl-auto=update`.
- Use um usuário de banco com privilégios mínimos e configure backups.
- Avalie DTOs de resposta específicos e paginação conforme a API crescer.

## Licença

Nenhuma licença foi especificada no repositório.
