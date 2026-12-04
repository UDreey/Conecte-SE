import 'package:conecte_se_mobile/src/theme.dart';
import 'package:conecte_se_mobile/src/widgets/common.dart';
import 'package:conecte_se_mobile/src/core/api_client.dart';
import 'package:conecte_se_mobile/src/core/app_controller.dart';
import 'package:conecte_se_mobile/src/core/models.dart';
import 'package:conecte_se_mobile/src/screens/auth_screen.dart';
import 'package:conecte_se_mobile/src/screens/home_shell.dart';
import 'package:conecte_se_mobile/src/screens/onboarding_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  testWidgets('exibe a marca do aplicativo', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        theme: buildTheme(),
        home: const Scaffold(body: Brand()),
      ),
    );
    expect(find.text('Conecte-SE'), findsOneWidget);
  });

  testWidgets('cadastro não transborda em uma tela estreita', (tester) async {
    tester.view.physicalSize = const Size(360, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    await tester.pumpWidget(
      MaterialApp(
        theme: buildTheme(),
        home: AuthScreen(controller: AppController(ApiClient())),
      ),
    );
    await tester.tap(find.text('Criar conta'));
    await tester.pumpAndSettle();

    expect(tester.takeException(), isNull);
    expect(find.text('Quero participar como'), findsOneWidget);
    expect(find.text('Cadastro'), findsOneWidget);
    expect(find.text('Perfil'), findsOneWidget);
    expect(find.text('Habilidades'), findsOneWidget);
    expect(find.text('Necessidades'), findsOneWidget);
    expect(find.text('Confirmação da senha'), findsOneWidget);
    await tester.drag(find.byType(ListView).first, const Offset(0, -1500));
    await tester.pumpAndSettle();
    expect(find.textContaining('Experiência que conecta.'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('onboarding exibe progresso, formulário e footer sem overflow', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(360, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    final controller = AppController(_CatalogApi())
      ..me = const Me(
        id: 'user-1',
        fullName: 'Maria da Silva',
        email: 'maria@example.com',
        role: UserRole.cliente,
        onboardingCompleted: false,
        onboardingStep: 2,
        areas: [],
        skills: [],
        goals: [],
      );

    await tester.pumpWidget(
      MaterialApp(
        theme: buildTheme(),
        home: OnboardingScreen(controller: controller),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Cadastro'), findsOneWidget);
    expect(find.text('Perfil'), findsOneWidget);
    expect(find.text('Habilidades'), findsOneWidget);
    expect(find.text('Necessidades'), findsOneWidget);
    expect(find.text('Conte um pouco sobre você'), findsOneWidget);
    expect(tester.takeException(), isNull);

    await tester.drag(find.byType(ListView), const Offset(0, -900));
    await tester.pumpAndSettle();
    expect(find.textContaining('Experiência que conecta.'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  testWidgets('cliente navega entre início, pessoas, conversa e IA', (
    tester,
  ) async {
    SharedPreferences.setMockInitialValues({});
    tester.view.physicalSize = const Size(360, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    final controller = AppController(_CatalogApi())
      ..me = const Me(
        id: 'cliente-1',
        fullName: 'Maria da Silva',
        email: 'maria@example.com',
        role: UserRole.cliente,
        onboardingCompleted: true,
        onboardingStep: 4,
        areas: [],
        skills: [],
        goals: ['Aprender algo novo'],
        profile: Profile(
          displayName: 'Maria',
          birthDate: '1960-01-01',
          cityId: 1,
          city: 'Aracaju',
        ),
      );

    await tester.pumpWidget(
      MaterialApp(
        theme: buildTheme(),
        home: HomeShell(controller: controller),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Olá, Maria!'), findsOneWidget);
    await tester.tap(find.text('Explorar pessoas'));
    await tester.pumpAndSettle();
    expect(find.text('Encontre pessoas'), findsOneWidget);

    await tester.tap(
      find.descendant(
        of: find.byType(NavigationBar),
        matching: find.text('Mensagens'),
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Ana Ribeiro'));
    await tester.pumpAndSettle();
    expect(find.text('Conversa'), findsOneWidget);
    expect(find.text('Escreva sua mensagem'), findsOneWidget);
    expect(find.byType(NavigationBar), findsOneWidget);
    await tester.tap(find.text('Conversas'));
    await tester.pumpAndSettle();
    expect(find.text('Ana Ribeiro'), findsOneWidget);

    await tester.tap(find.text('IA'));
    await tester.pumpAndSettle();

    expect(find.text('Busca inteligente'), findsOneWidget);
    expect(
      find.text(
        'Olá, sou seu assistente inteligente. Como posso ajudar você hoje?',
      ),
      findsOneWidget,
    );
    expect(find.text('Escreva uma mensagem...'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
}

class _CatalogApi extends ApiClient {
  @override
  Future<dynamic> get(String path) async {
    if (path.startsWith('/recommendations') || path.contains('/messages?')) {
      return <String, dynamic>{'content': <dynamic>[]};
    }
    if (path == '/conversations') {
      return <String, dynamic>{
        'content': [
          <String, dynamic>{'id': 'conversa-1', 'displayName': 'Ana Ribeiro'},
        ],
      };
    }
    return <dynamic>[];
  }

  @override
  Future<dynamic> patch(String path, [Object? body]) async => null;
}
