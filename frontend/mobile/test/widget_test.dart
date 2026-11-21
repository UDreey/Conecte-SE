import 'package:conecte_se_mobile/src/theme.dart';
import 'package:conecte_se_mobile/src/widgets/common.dart';
import 'package:conecte_se_mobile/src/core/api_client.dart';
import 'package:conecte_se_mobile/src/core/app_controller.dart';
import 'package:conecte_se_mobile/src/screens/auth_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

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
  });
}
