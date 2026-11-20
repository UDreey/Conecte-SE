# Conecte-SE Mobile

Aplicativo Flutter para Android da plataforma Conecte-SE 50+. Consome a mesma API Spring Boot usada pelo frontend web.

## Executar

Com a API em `http://localhost:8080`, um emulador Android acessa o servidor pelo endereço especial `10.0.2.2`, já configurado como padrão:

```powershell
flutter pub get
flutter run
```

Para um aparelho físico ou outro ambiente, informe a URL da API em tempo de compilação:

```powershell
flutter run --dart-define=API_URL=http://192.168.0.10:8080/api/v1
```

Para gerar o APK:

```powershell
flutter build apk --release --dart-define=API_URL=https://api.exemplo.com/api/v1
```

## Funcionalidades

- cadastro e login com sessão persistente e renovação de token;
- onboarding para clientes e profissionais;
- descoberta e busca de pessoas;
- perfis públicos e solicitações de conexão;
- gerenciamento de conexões;
- conversas e envio de mensagens;
- visualização e edição do perfil.

`usesCleartextTraffic` está habilitado no Android para desenvolvimento local via HTTP. Em produção, use HTTPS e desabilite essa opção.
