# Conecte-SE 50+ — API

API para pessoas com **50 anos ou mais** em Sergipe trocarem experiências e conhecimentos.

## Regras e tecnologias

- Java 17, Spring Boot 3.5, PostgreSQL e Flyway.
- Cada conta escolhe um papel fixo: `PROFISSIONAL` oferece experiências; `CLIENTE` busca profissionais e envia solicitações de conexão.
- Profissionais informam áreas e habilidades; clientes registram objetivos. A idade mínima é configurável (50 anos por padrão).
- Autenticação JWT. Conversas são liberadas após o aceite da conexão.

## Executar

Requer JDK 17. Copie `projeto-conecte\.env.example` para `.env` e configure a senha do PostgreSQL e um `JWT_SECRET` aleatório com pelo menos 32 caracteres.

No PowerShell:

```powershell
Set-Location .\projeto-conecte
.\mvnw.cmd spring-boot:run
```

Para executar com Docker Compose:

```powershell
Set-Location .\projeto-conecte
Copy-Item .env.example .env
docker compose up --build
```

Os testes podem ser executados com `.\mvnw.cmd test`. Testes PostgreSQL com Testcontainers são ignorados se o Docker não estiver disponível.

## API

- Swagger: http://localhost:8080/swagger-ui.html
- Saúde: http://localhost:8080/actuator/health
- Rotas privadas usam `Authorization: Bearer <access-token>`.
- O cadastro (`POST /api/v1/auth/register`) exige `role: "PROFISSIONAL"` ou `role: "CLIENTE"`.

Principais rotas: autenticação (`/api/v1/auth`), perfil e onboarding (`/api/v1/me`), catálogos (`/api/v1/catalog`), descoberta (`/api/v1/recommendations`), conexões (`/api/v1/connections`), experiências (`/api/v1/me/experiences`), conversas (`/api/v1/conversations`) e IA (`/api/v1/ai`).
