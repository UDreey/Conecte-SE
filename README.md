# Conecte-SE 50+

O repositório contém a API Spring Boot em `projeto-conecte` e a aplicação web React e mobile Flutter em `frontend`. Consulte [as instruções do frontend web](frontend/web/README.md) ou [as instruções do frontend mobile](frontend/mobile/README.md) para executar a interface ligada à API.

API para pessoas com **50 anos ou mais** em Sergipe trocarem experiências e conhecimentos.

## Regras e tecnologias

- Java 17, Spring Boot 3.5, PostgreSQL e Flyway.
- Cada conta escolhe um papel fixo: `PROFISSIONAL` oferece experiências; `CLIENTE` busca profissionais e envia solicitações de conexão.
- Profissionais informam áreas e habilidades; clientes registram objetivos. A idade mínima é configurável (50 anos por padrão).
- Autenticação JWT. Conversas são liberadas após o aceite da conexão.

## Executar

Requer JDK 17. Copie `projeto-conecte\.env.example` para `.env` e configure a senha do PostgreSQL e um `JWT_SECRET` aleatório com pelo menos 32 caracteres.

O usuário definido em `DB_USERNAME` precisa poder criar tabelas no esquema usado pela conexão, pois o Flyway cria `flyway_schema_history` antes das migrações. Se o banco já existe e pertence a outro usuário, conecte-se **ao banco da aplicação** como administrador e conceda a permissão (substitua `conectese` pelo usuário configurado):

```sql
GRANT USAGE, CREATE ON SCHEMA public TO conectese;
```

Como alternativa, caso o usuário da aplicação tenha permissão `CREATE` no banco, crie um esquema próprio conectado como esse usuário e selecione-o em `projeto-conecte/.env`:

```sql
CREATE SCHEMA conectese;
```

```properties
DB_URL=jdbc:postgresql://localhost:5432/conectese?currentSchema=conectese
```

Ajuste o nome do banco e do esquema conforme a instalação. O Flyway e o Hibernate usarão o esquema indicado por `currentSchema`.

No PowerShell:

```powershell
Set-Location .\projeto-conecte
.\mvnw.cmd spring-boot:run
```

Execute os testes com `.\mvnw.cmd test`. Eles não exigem Docker; a suíte não faz integração com um PostgreSQL real.

## API

- Swagger: http://localhost:8080/swagger-ui.html
- Saúde: http://localhost:8080/actuator/health
- Rotas privadas usam `Authorization: Bearer <access-token>`.
- O cadastro (`POST /api/v1/auth/register`) exige `role: "PROFISSIONAL"` ou `role: "CLIENTE"`.

Principais rotas: autenticação (`/api/v1/auth`), perfil e onboarding (`/api/v1/me`), catálogos (`/api/v1/catalog`), descoberta (`/api/v1/recommendations`), conexões (`/api/v1/connections`), experiências (`/api/v1/me/experiences`), conversas (`/api/v1/conversations`) e IA (`/api/v1/ai`).
