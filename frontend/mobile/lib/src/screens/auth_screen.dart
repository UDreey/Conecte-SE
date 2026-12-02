import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';
import 'onboarding_screen.dart';

class AuthScreen extends StatefulWidget {
  const AuthScreen({super.key, required this.controller});
  final AppController controller;

  @override
  State<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends State<AuthScreen> {
  final _form = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  final _confirmation = TextEditingController();
  bool _register = false;
  bool _busy = false;
  bool _obscure = true;
  bool _terms = false;
  UserRole _role = UserRole.cliente;
  String? _error;

  @override
  void dispose() {
    _name.dispose();
    _email.dispose();
    _password.dispose();
    _confirmation.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!_form.currentState!.validate()) return;
    if (_register && !_terms) {
      setState(
        () => _error =
            'É necessário aceitar os termos e a política de privacidade.',
      );
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      if (_register) {
        await widget.controller.register(
          fullName: _name.text,
          email: _email.text,
          password: _password.text,
          role: _role,
        );
      } else {
        await widget.controller.login(_email.text, _password.text);
      }
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    backgroundColor: appSurface,
    body: SafeArea(
      child: Column(
        children: [
          const OnboardingHeader(),
          Expanded(
            child: ListView(
              padding: EdgeInsets.zero,
              children: [
                Center(
                  child: ConstrainedBox(
                    constraints: const BoxConstraints(maxWidth: 620),
                    child: Padding(
                      padding: const EdgeInsets.fromLTRB(20, 18, 20, 26),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          Text(
                            _register
                                ? 'ETAPA 1 DE 4 · CADASTRO'
                                : 'ACESSO À SUA CONTA',
                            style: const TextStyle(
                              color: appAccentStrong,
                              fontSize: 11,
                              fontWeight: FontWeight.w800,
                              letterSpacing: .5,
                            ),
                          ),
                          if (_register) ...[
                            const SizedBox(height: 16),
                            const OnboardingProgress(currentStep: 0),
                          ],
                          const SizedBox(height: 26),
                          Text(
                            _register
                                ? 'Vamos começar a sua história'
                                : 'Que bom ter você por aqui.',
                            style: Theme.of(context).textTheme.headlineMedium,
                          ),
                          const SizedBox(height: 7),
                          Text(
                            _register
                                ? 'Crie seu acesso para descobrir novas conexões e possibilidades.'
                                : 'Entre para encontrar pessoas, trocar experiências e fortalecer sua rede.',
                            style: const TextStyle(
                              color: appSecondaryText,
                              fontSize: 14,
                              height: 1.45,
                            ),
                          ),
                          const SizedBox(height: 22),
                          SegmentedButton<bool>(
                            segments: const [
                              ButtonSegment(
                                value: false,
                                label: Text('Entrar'),
                                icon: Icon(Icons.login),
                              ),
                              ButtonSegment(
                                value: true,
                                label: Text('Criar conta'),
                                icon: Icon(Icons.person_add_alt),
                              ),
                            ],
                            selected: {_register},
                            onSelectionChanged: (value) => setState(() {
                              _register = value.first;
                              _error = null;
                              _form.currentState?.reset();
                            }),
                          ),
                          const SizedBox(height: 24),
                          Form(
                            key: _form,
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                if (_register) ...[
                                  const _AuthSectionHeading(
                                    'Nome completo',
                                    'Como podemos chamar você?',
                                  ),
                                  const SizedBox(height: 10),
                                  TextFormField(
                                    controller: _name,
                                    textCapitalization:
                                        TextCapitalization.words,
                                    decoration: const InputDecoration(
                                      labelText: 'Nome completo',
                                      prefixIcon: Icon(Icons.person_outline),
                                    ),
                                    validator: (value) =>
                                        (value?.trim().length ?? 0) < 3
                                        ? 'Informe seu nome completo.'
                                        : null,
                                  ),
                                  const SizedBox(height: 14),
                                  DropdownButtonFormField<UserRole>(
                                    initialValue: _role,
                                    isExpanded: true,
                                    decoration: const InputDecoration(
                                      labelText: 'Quero participar como',
                                      prefixIcon: Icon(Icons.people_outline),
                                    ),
                                    items: const [
                                      DropdownMenuItem(
                                        value: UserRole.cliente,
                                        child: Text(
                                          'Cliente — busco conhecimentos',
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                        ),
                                      ),
                                      DropdownMenuItem(
                                        value: UserRole.profissional,
                                        child: Text(
                                          'Profissional — compartilho experiências',
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                        ),
                                      ),
                                    ],
                                    onChanged: (value) =>
                                        setState(() => _role = value!),
                                  ),
                                  const SizedBox(height: 14),
                                ],
                                TextFormField(
                                  controller: _email,
                                  keyboardType: TextInputType.emailAddress,
                                  autofillHints: const [AutofillHints.email],
                                  decoration: const InputDecoration(
                                    labelText: 'E-mail',
                                    prefixIcon: Icon(Icons.mail_outline),
                                  ),
                                  validator: (value) =>
                                      !(value ?? '').contains('@')
                                      ? 'Informe um e-mail válido.'
                                      : null,
                                ),
                                const SizedBox(height: 14),
                                TextFormField(
                                  controller: _password,
                                  obscureText: _obscure,
                                  autofillHints: [
                                    _register
                                        ? AutofillHints.newPassword
                                        : AutofillHints.password,
                                  ],
                                  decoration: InputDecoration(
                                    labelText: 'Senha',
                                    helperText: _register
                                        ? 'Use pelo menos 8 caracteres'
                                        : null,
                                    prefixIcon: const Icon(Icons.lock_outline),
                                    suffixIcon: IconButton(
                                      onPressed: () =>
                                          setState(() => _obscure = !_obscure),
                                      icon: Icon(
                                        _obscure
                                            ? Icons.visibility_outlined
                                            : Icons.visibility_off_outlined,
                                      ),
                                    ),
                                  ),
                                  validator: (value) =>
                                      (_register && (value?.length ?? 0) < 8)
                                      ? 'Use pelo menos 8 caracteres.'
                                      : (value?.isEmpty ?? true)
                                      ? 'Informe sua senha.'
                                      : null,
                                ),
                                if (_register) ...[
                                  const SizedBox(height: 14),
                                  TextFormField(
                                    controller: _confirmation,
                                    obscureText: true,
                                    decoration: const InputDecoration(
                                      labelText: 'Confirmação da senha',
                                      prefixIcon: Icon(
                                        Icons.lock_reset_outlined,
                                      ),
                                    ),
                                    validator: (value) =>
                                        value != _password.text
                                        ? 'A confirmação não corresponde à senha.'
                                        : null,
                                  ),
                                  CheckboxListTile(
                                    value: _terms,
                                    contentPadding: EdgeInsets.zero,
                                    controlAffinity:
                                        ListTileControlAffinity.leading,
                                    title: const Text(
                                      'Li e aceito os termos e a política de privacidade.',
                                      style: TextStyle(
                                        fontSize: 12,
                                        color: appSecondaryText,
                                      ),
                                    ),
                                    onChanged: (value) =>
                                        setState(() => _terms = value ?? false),
                                  ),
                                ],
                                if (_error != null) ...[
                                  const SizedBox(height: 12),
                                  ErrorNotice(_error!),
                                ],
                                const SizedBox(height: 18),
                                FilledButton(
                                  onPressed: _busy ? null : _submit,
                                  child: _busy
                                      ? const SizedBox.square(
                                          dimension: 22,
                                          child: CircularProgressIndicator(
                                            strokeWidth: 2,
                                            color: appOnAccent,
                                          ),
                                        )
                                      : Text(
                                          _register ? 'Continuar' : 'Entrar',
                                        ),
                                ),
                                const SizedBox(height: 13),
                                Text(
                                  _register ? 'Uma etapa de cada vez.' : 'Conexões reais. Experiências que transformam.',
                                  textAlign: TextAlign.center,
                                  style: const TextStyle(
                                    color: appAccentStrong,
                                    fontSize: 11,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
                const OnboardingFooter(),
              ],
            ),
          ),
        ],
      ),
    ),
  );
}

class _AuthSectionHeading extends StatelessWidget {
  const _AuthSectionHeading(this.title, this.detail);
  final String title;
  final String detail;

  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(title, style: Theme.of(context).textTheme.titleLarge),
      const SizedBox(height: 3),
      Text(
        detail,
        style: const TextStyle(color: appSecondaryText, fontSize: 12),
      ),
    ],
  );
}
