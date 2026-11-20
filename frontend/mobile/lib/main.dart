import 'package:material_ui/material_ui.dart';

import 'src/app.dart';
import 'src/core/api_client.dart';
import 'src/core/app_controller.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final controller = AppController(ApiClient());
  await controller.bootstrap();
  runApp(ConecteSeApp(controller: controller));
}
