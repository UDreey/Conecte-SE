# Conecte-SE 50+ — aplicação web

Frontend React/Vite integrado à API Spring Boot em `../../projeto-conecte`.

## Executar localmente

1. Inicie PostgreSQL e configure `projeto-conecte/.env` a partir de `.env.example`.
2. Inicie a API em `projeto-conecte` com `./mvnw.cmd spring-boot:run`.
3. Nesta pasta, execute `npx.cmd pnpm@10.34.3 install --frozen-lockfile` e `npx.cmd pnpm@10.34.3 dev` no PowerShell. No macOS/Linux, use `npx` no lugar de `npx.cmd`.
4. Abra `http://localhost:3000`.

O Vite encaminha `/api` para `http://localhost:8080`. Se a API estiver em outro endereço, defina `VITE_DEV_API_TARGET` antes de iniciar o Vite. Para publicar o frontend, sirva `/api/v1` pelo mesmo domínio com proxy reverso, ou defina `VITE_API_URL` para a URL completa da API e configure essa origem em `CORS_ALLOWED_ORIGINS`.

## Fluxos integrados

- Cadastro e login com os papéis `CLIENTE` e `PROFISSIONAL`.
- Onboarding com cidades, áreas, habilidades e objetivos da API.
- Busca e recomendações para clientes.
- Solicitações de conexão, aceite/recusa e cancelamento conforme o papel.
- Conversas após conexão aceita, envio de mensagens e edição do perfil.
- Renovação de token e saída da conta. A sessão fica nesta aba do navegador e termina ao fechar a aba.

O servidor da API e o banco são necessários para usar os fluxos. A interface mostra erros de conexão quando eles não estão disponíveis. Antes de publicar para usuários, forneça os textos oficiais dos termos de uso e da política de privacidade; o backend exige consentimento no cadastro.

## Busca Inteligente para Clientes

A tela usa as rotas já existentes da API: `GET /recommendations` e `GET /users` para encontrar profissionais, `GET /ai/compatibility-explanation/{userId}` para a explicação do perfil em destaque, `POST /ai/connection-message-suggestion` para sugerir uma mensagem no perfil e `POST /connections` para solicitar uma conexão. O botão **Ver perfil** abre o mesmo fluxo da busca comum.

Configure `AI_API_KEY` no arquivo local `projeto-conecte/.env` do servidor (e, se necessário, `AI_BASE_URL` e `AI_MODEL`). A chave nunca deve ser definida em uma variável `VITE_` ou enviada ao navegador. A busca por palavras do pedido funciona mesmo se a explicação de IA não estiver disponível. Como não há endpoint de conversa ou histórico de IA no backend atual, as buscas desta tela ficam apenas na sessão da aba do navegador.
