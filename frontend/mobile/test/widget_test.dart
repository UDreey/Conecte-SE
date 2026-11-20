import 'package:conecte_se_mobile/src/theme.dart';
import 'package:conecte_se_mobile/src/widgets/common.dart';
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
}
