# Conecte-SE Mobile

Aplicativo Flutter para Android da plataforma Conecte-SE 50+. Consome a mesma API Spring Boot usada pelo frontend web.

## Executar em um celular pela rede Wi-Fi

O aplicativo está configurado para acessar a API no computador pelo endereço
`http://192.168.10.62:8080/api/v1`. O computador e o celular precisam estar
conectados à mesma rede Wi-Fi.

Inicie primeiro o backend:

```powershell
Set-Location ..\..\projeto-conecte
.\mvnw.cmd spring-boot:run
```

Depois, em outro terminal, execute o aplicativo no celular conectado:

```powershell
Set-Location frontend\mobile
flutter pub get
flutter devices
flutter run -d RXGYA02QJHH
```

Se o IP do computador mudar, descubra o novo endereço com `ipconfig` e informe-o
sem alterar o código:

```powershell
flutter run -d RXGYA02QJHH --dart-define=API_URL=http://NOVO_IP:8080/api/v1
```

Para executar no emulador Android, use o endereço especial do host:

```powershell
flutter run --dart-define=API_URL=http://10.0.2.2:8080/api/v1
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
