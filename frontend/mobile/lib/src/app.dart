import 'package:material_ui/material_ui.dart';

import 'core/app_controller.dart';
import 'screens/auth_screen.dart';
import 'screens/home_shell.dart';
import 'screens/onboarding_screen.dart';
import 'theme.dart';

class ConecteSeApp extends StatelessWidget {
  const ConecteSeApp({super.key, required this.controller});
  final AppController controller;
  @override
  Widget build(BuildContext context) => ListenableBuilder(
    listenable: controller,
    builder: (context, _) => MaterialApp(
      title: 'Conecte-SE 50+',
      debugShowCheckedModeBanner: false,
      theme: buildTheme(),
      home: controller.loading
          ? const Scaffold(body: Center(child: CircularProgressIndicator()))
          : controller.session == null
          ? AuthScreen(controller: controller)
          : controller.me?.onboardingCompleted != true
          ? OnboardingScreen(controller: controller)
          : HomeShell(controller: controller),
    ),
  );
}
