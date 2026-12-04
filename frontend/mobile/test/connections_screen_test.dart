import 'package:conecte_se_mobile/src/core/api_client.dart';
import 'package:conecte_se_mobile/src/core/app_controller.dart';
import 'package:conecte_se_mobile/src/core/models.dart';
import 'package:conecte_se_mobile/src/screens/connections_screen.dart';
import 'package:conecte_se_mobile/src/theme.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('atualiza pendências ao entrar e permite cancelar ou desfazer', (
    tester,
  ) async {
    final api = _ConnectionsApi();
    final controller = AppController(api)
      ..me = const Me(
        id: 'cliente',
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

    Future<void> open({required bool active}) async {
      await tester.pumpWidget(
        MaterialApp(
          theme: buildTheme(),
          home: Scaffold(
            body: ConnectionsScreen(controller: controller, active: active),
          ),
        ),
      );
      await tester.pumpAndSettle();
    }

    await open(active: true);
    expect(find.text('Nenhuma solicitação pendente'), findsOneWidget);

    await open(active: false);
    api.pending = true;
    await open(active: true);
    expect(find.text('Solicitações pendentes enviadas'), findsOneWidget);
    expect(find.text('Ana Ribeiro'), findsOneWidget);

    await tester.tap(find.text('Cancelar solicitação'));
    await tester.pumpAndSettle();
    expect(api.cancelledPath, '/connections/pendente/cancel');
    expect(find.text('Ana Ribeiro'), findsNothing);

    await tester.scrollUntilVisible(find.text('Desfazer conexão'), 200);
    await tester.tap(find.text('Desfazer conexão'));
    await tester.pumpAndSettle();
    expect(api.removedPath, isNull);
    await tester.tap(find.widgetWithText(FilledButton, 'Desfazer conexão'));
    await tester.pumpAndSettle();
    expect(api.removedPath, '/connections/aceita');
    expect(find.text('João Lima'), findsNothing);
  });
}

class _ConnectionsApi extends ApiClient {
  bool pending = false;
  String? cancelledPath;
  String? removedPath;

  @override
  Future<dynamic> get(String path) async {
    if (path == '/connections') {
      return <String, dynamic>{
        'content': [
          if (removedPath == null)
            _connection('aceita', 'João Lima', 'ACEITA'),
        ],
      };
    }
    expect(path, '/connections/requests?direction=sent');
    return <String, dynamic>{
      'content': [
        if (pending) _connection('pendente', 'Ana Ribeiro', 'PENDENTE'),
      ],
    };
  }

  @override
  Future<dynamic> patch(String path, [Object? body]) async {
    cancelledPath = path;
    pending = false;
    return null;
  }

  @override
  Future<dynamic> delete(String path) async {
    removedPath = path;
    return null;
  }

  Json _connection(String id, String name, String status) => {
    'id': id,
    'status': status,
    'person': {'id': 'pessoa-$id', 'displayName': name},
  };
}
