# Conecte-SE Mobile

Aplicativo Android em Flutter da plataforma **Conecte-SE 50+**. O app consome a
mesma API Spring Boot do projeto e oferece experiências específicas para
clientes e profissionais.

## Funcionalidades

- cadastro, login, renovação de token e sessão persistente;
- onboarding responsivo em quatro etapas;
- fluxos distintos para clientes e profissionais;
- descoberta e busca convencional de profissionais;
- Busca Inteligente com IA para clientes;
- perfis públicos, compatibilidade e solicitações de conexão;
- sugestões de mensagem para conexão geradas por IA;
- gerenciamento de solicitações e conexões aceitas;
- conversas e envio de mensagens;
- visualização e edição do perfil;
- identidade visual, ícone adaptativo e splash próprios.

## Requisitos

- Flutter compatível com o SDK Dart `^3.14.0`;
- Android Studio e Android SDK configurados;
- NDK Android `28.2.13676358`;
- JDK 17;
- API do Conecte-SE em execução;
- celular e computador na mesma rede para testes via Wi-Fi.

Verifique o ambiente com:

```powershell
flutter doctor
flutter devices
```

## Instalação

No diretório `frontend/mobile`:

```powershell
flutter pub get
```

Para limpar artefatos antes de uma nova compilação:

```powershell
flutter clean
flutter pub get
```

## Configuração da API

A URL é definida em tempo de compilação por `API_URL`. O valor padrão atual é:

```text
http://192.168.10.62:8080/api/v1
```

Esse endereço é adequado para o celular físico na rede local atual. Caso o IP
do computador mude, consulte o novo IPv4 com `ipconfig` e execute:

```powershell
flutter run -d ID_DO_CELULAR --dart-define=API_URL=http://NOVO_IP:8080/api/v1
```

Para o emulador Android, o endereço do computador é `10.0.2.2`:

```powershell
flutter run -d emulator-5554 --dart-define=API_URL=http://10.0.2.2:8080/api/v1
```

Em produção, utilize uma API HTTPS:

```powershell
flutter build apk --release --dart-define=API_URL=https://api.exemplo.com/api/v1
```

## Executar em um celular físico

Ative a depuração USB no Android, conecte o aparelho e confirme que ele aparece:

```powershell
adb devices
flutter devices
```

Inicie a API em outro terminal:

```powershell
Set-Location projeto-conecte
.\mvnw.cmd spring-boot:run
```

Depois execute o aplicativo:

```powershell
Set-Location frontend\mobile
flutter run -d RXGYA02QJHH
```

O backend deve aceitar conexões na porta `8080`, e essa porta precisa estar
liberada no Firewall do Windows para o perfil de rede privada.

## Busca Inteligente e IA

A aba **IA** aparece somente para contas com o papel `CLIENTE`. O fluxo:

1. interpreta os termos escritos pelo usuário;
2. combina recomendações e resultados da busca convencional;
3. ranqueia os profissionais mais relevantes;
4. solicita à API uma explicação de compatibilidade;
5. apresenta cartões para abrir o perfil ou solicitar conexão;
6. oferece sugestões de mensagem geradas pela IA;
7. salva no aparelho as 20 buscas mais recentes.

O aplicativo não contém chaves de provedores de IA. Ele utiliza apenas os
endpoints autenticados da API:

- `GET /api/v1/ai/compatibility-explanation/{userId}`;
- `POST /api/v1/ai/connection-message-suggestion`.

Para as respostas geradas funcionarem, o backend precisa estar iniciado com
`AI_API_KEY` configurada. Se o provedor estiver indisponível, a busca de
profissionais e a abertura de perfis continuam funcionando normalmente.

## Gerar e instalar o APK

APK de depuração:

```powershell
flutter build apk --debug
```

Artefato gerado:

```text
build/app/outputs/flutter-apk/app-debug.apk
```

Instalação manual em um aparelho conectado:

```powershell
adb install -r build\app\outputs\flutter-apk\app-debug.apk
```

## Ícone e splash

A imagem principal está em:

```text
assets/images/app-icon-square.png
```

Depois de alterar a imagem ou as cores, regenere os recursos Android:

```powershell
flutter pub run flutter_launcher_icons
flutter pub run flutter_native_splash:create
```

## Estrutura principal

```text
lib/
├── main.dart
└── src/
    ├── core/       # API, sessão, estado global e modelos
    ├── screens/    # autenticação, onboarding, IA e telas principais
    ├── services/   # busca inteligente e persistência do histórico
    ├── widgets/    # componentes reutilizáveis
    ├── app.dart
    └── theme.dart
```

## Qualidade

```powershell
flutter analyze
flutter test
```

Os testes incluem telas estreitas, estrutura do onboarding, navegação de
clientes e comportamento da Busca Inteligente.

## Observação sobre HTTP local

O Android está configurado com `usesCleartextTraffic` para permitir a API HTTP
durante o desenvolvimento na rede local. Para uma publicação de produção, use
HTTPS e desabilite tráfego não criptografado.
