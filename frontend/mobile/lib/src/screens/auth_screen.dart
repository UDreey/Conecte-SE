import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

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
    body: SafeArea(
      child: SingleChildScrollView(
        padding: const EdgeInsets.fromLTRB(24, 28, 24, 32),
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 480),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Brand(),
                const SizedBox(height: 40),
                Text(
                  _register
                      ? 'Crie seu espaço de novas possibilidades.'
                      : 'Que bom ter você por aqui.',
                  style: const TextStyle(
                    fontSize: 32,
                    height: 1.08,
                    fontWeight: FontWeight.w800,
                    color: brandInk,
                  ),
                ),
                const SizedBox(height: 12),
                Text(
                  _register
                      ? 'Faça parte de uma rede que valoriza experiência, troca e colaboração.'
                      : 'Entre para encontrar pessoas, trocar experiências e fortalecer sua rede.',
                  style: const TextStyle(
                    fontSize: 16,
                    height: 1.5,
                    color: Color(0xFF5E716A),
                  ),
                ),
                const SizedBox(height: 28),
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
                  }),
                ),
                const SizedBox(height: 22),
                Form(
                  key: _form,
                  child: Column(
                    children: [
                      if (_register) ...[
                        TextFormField(
                          controller: _name,
                          textCapitalization: TextCapitalization.words,
                          decoration: const InputDecoration(
                            labelText: 'Nome completo',
                            prefixIcon: Icon(Icons.person_outline),
                          ),
                          validator: (v) => (v?.trim().length ?? 0) < 3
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
                          onChanged: (value) => setState(() => _role = value!),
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
                        validator: (v) => !(v ?? '').contains('@')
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
                        validator: (v) => (_register && (v?.length ?? 0) < 8)
                            ? 'Use pelo menos 8 caracteres.'
                            : (v?.isEmpty ?? true)
                            ? 'Informe sua senha.'
                            : null,
                      ),
                      if (_register)
                        CheckboxListTile(
                          value: _terms,
                          contentPadding: EdgeInsets.zero,
                          controlAffinity: ListTileControlAffinity.leading,
                          title: const Text(
                            'Li e aceito os termos e a política de privacidade.',
                            style: TextStyle(fontSize: 13),
                          ),
                          onChanged: (value) =>
                              setState(() => _terms = value ?? false),
                        ),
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
                                  color: Colors.white,
                                ),
                              )
                            : Text(_register ? 'Criar minha conta' : 'Entrar'),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 24),
                const Center(
                  child: Text(
                    'Conexões reais. Experiências que transformam.',
                    style: TextStyle(
                      color: brandGreen,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    ),
  );
}
