import 'package:conecte_se_mobile/src/core/api_client.dart';
import 'package:conecte_se_mobile/src/core/app_controller.dart';
import 'package:conecte_se_mobile/src/core/models.dart';
import 'package:conecte_se_mobile/src/screens/public_profile_screen.dart';
import 'package:conecte_se_mobile/src/theme.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/testing.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('cliente solicita conexão quando a API retorna NONE', (
    tester,
  ) async {
    final api = _ProfileApi();
    final controller = AppController(api)
      ..me = const Me(
        id: 'cliente-1',
        fullName: 'Maria',
        email: 'maria@example.com',
        role: UserRole.cliente,
        onboardingCompleted: true,
        onboardingStep: 4,
        areas: [],
        skills: [],
        goals: [],
      );
    addTearDown(controller.dispose);

    await tester.pumpWidget(
      MaterialApp(
        theme: buildTheme(),
        home: PublicProfileScreen(
          controller: controller,
          userId: 'profissional-1',
        ),
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Quero me conectar'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField), 'Olá, Ana!');
    await tester.tap(find.widgetWithText(FilledButton, 'Enviar solicitação'));
    await tester.pumpAndSettle();

    expect(api.request, {
      'targetUserId': 'profissional-1',
      'message': 'Olá, Ana!',
    });
    expect(find.text('Solicitação enviada'), findsOneWidget);
    expect(find.text('Quero me conectar'), findsNothing);
  });
}

class _ProfileApi extends ApiClient {
  _ProfileApi()
    : super(
        client: MockClient((request) async {
          throw StateError('Requisição inesperada: ${request.url}');
        }),
      );

  Object? request;

  @override
  Future<dynamic> get(String path) async {
    expect(path, '/users/profissional-1');
    return <String, dynamic>{
      'id': 'profissional-1',
      'displayName': 'Ana Ribeiro',
      'role': 'PROFISSIONAL',
      'connectionStatus': 'NONE',
    };
  }

  @override
  Future<dynamic> post(String path, [Object? body]) async {
    expect(path, '/connections');
    request = body;
    return null;
  }
}
