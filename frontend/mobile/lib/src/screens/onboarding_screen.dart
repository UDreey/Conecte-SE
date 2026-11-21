import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key, required this.controller});
  final AppController controller;
  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final _form = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _birth = TextEditingController();
  final _headline = TextEditingController();
  final _bio = TextEditingController();
  final _custom = TextEditingController();
  final _needs = TextEditingController();
  List<City> _cities = const [];
  List<CatalogItem> _areas = const [];
  List<CatalogItem> _skills = const [];
  List<CatalogItem> _goals = const [];
  final Set<int> _areaIds = {};
  final Set<int> _skillIds = {};
  final Set<int> _goalIds = {};
  int? _cityId;
  bool _busy = false;
  bool _loading = true;
  String? _error;

  bool get _profileStep => widget.controller.me?.profile == null;
  bool get _professional => widget.controller.me?.role == UserRole.profissional;

  @override
  void initState() {
    super.initState();
    _name.text = widget.controller.me?.fullName.split(' ').first ?? '';
    _loadCatalogs();
  }

  Future<void> _loadCatalogs() async {
    try {
      final values = await Future.wait([
        widget.controller.api.get('/catalog/cities'),
        widget.controller.api.get('/catalog/areas'),
        widget.controller.api.get('/catalog/skills'),
        widget.controller.api.get('/catalog/goals'),
      ]);
      if (!mounted) return;
      setState(() {
        _cities = modelList(values[0], City.fromJson);
        _areas = modelList(values[1], CatalogItem.fromJson);
        _skills = modelList(values[2], CatalogItem.fromJson);
        _goals = modelList(values[3], CatalogItem.fromJson);
      });
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _submit() async {
    if (_profileStep && !_form.currentState!.validate()) return;
    if (!_profileStep && _professional && _areaIds.isEmpty) {
      setState(() => _error = 'Selecione pelo menos uma área de atuação.');
      return;
    }
    if (!_profileStep && !_professional && _goalIds.isEmpty) {
      setState(() => _error = 'Selecione pelo menos um objetivo.');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      if (_profileStep) {
        await widget.controller.api.put('/me/profile', {
          'displayName': _name.text.trim(),
          'birthDate': _birth.text,
          'cityId': _cityId,
          'headline': _empty(_headline.text),
          'bio': _empty(_bio.text),
        });
      } else if (_professional) {
        await widget.controller.api.put('/me/skills', {
          'areaIds': _areaIds.toList(),
          'skillIds': _skillIds.toList(),
          'customSkills': _custom.text
              .split(',')
              .map((e) => e.trim())
              .where((e) => e.isNotEmpty)
              .toList(),
        });
      } else {
        await widget.controller.api.put('/me/needs', {
          'goalIds': _goalIds.toList(),
          'needsDescription': _empty(_needs.text),
        });
      }
      await widget.controller.reloadMe();
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  String? _empty(String text) => text.trim().isEmpty ? null : text.trim();
  void _toggle(Set<int> values, int id, int limit) => setState(() {
    if (!values.remove(id) && values.length < limit) values.add(id);
  });

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Brand(compact: true),
      actions: [
        IconButton(
          tooltip: 'Sair',
          onPressed: widget.controller.logout,
          icon: const Icon(Icons.logout),
        ),
      ],
    ),
    body: _loading
        ? const Center(child: CircularProgressIndicator())
        : SafeArea(
            child: Form(
              key: _form,
              child: ListView(
                padding: const EdgeInsets.fromLTRB(20, 16, 20, 36),
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: LinearProgressIndicator(
                          value: _profileStep ? .66 : 1,
                          minHeight: 8,
                          borderRadius: BorderRadius.circular(10),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Text(
                        _profileStep ? '2 de 3' : '3 de 3',
                        style: const TextStyle(
                          color: brandGreen,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 28),
                  PageIntro(
                    'Seu perfil',
                    _profileStep
                        ? 'Conte um pouco sobre você'
                        : _professional
                        ? 'O que você gostaria de compartilhar?'
                        : 'O que você busca neste momento?',
                    _profileStep
                        ? 'Informações reais ajudam a criar conexões que fazem sentido.'
                        : 'Selecione as opções que mais combinam com você.',
                  ),
                  const SizedBox(height: 26),
                  if (_profileStep)
                    ..._profileFields()
                  else if (_professional)
                    ..._professionalFields()
                  else
                    ..._clientFields(),
                  if (_error != null) ...[
                    const SizedBox(height: 16),
                    ErrorNotice(_error!),
                  ],
                  const SizedBox(height: 24),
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
                        : Text(
                            _profileStep ? 'Continuar' : 'Concluir meu perfil',
                          ),
                  ),
                ],
              ),
            ),
          ),
  );

  List<Widget> _profileFields() => [
    TextFormField(
      controller: _name,
      textCapitalization: TextCapitalization.words,
      decoration: const InputDecoration(
        labelText: 'Como gostaria de ser chamado(a)?',
      ),
      validator: (v) =>
          (v?.trim().isEmpty ?? true) ? 'Informe seu nome.' : null,
    ),
    const SizedBox(height: 14),
    TextFormField(
      controller: _birth,
      readOnly: true,
      decoration: const InputDecoration(
        labelText: 'Data de nascimento',
        suffixIcon: Icon(Icons.calendar_month_outlined),
      ),
      onTap: () async {
        final date = await showDatePicker(
          context: context,
          initialDate: DateTime(1965),
          firstDate: DateTime(1900),
          lastDate: DateTime.now(),
        );
        if (date != null) _birth.text = date.toIso8601String().substring(0, 10);
      },
      validator: (v) =>
          (v?.isEmpty ?? true) ? 'Escolha sua data de nascimento.' : null,
    ),
    const SizedBox(height: 14),
    DropdownButtonFormField<int>(
      initialValue: _cityId,
      isExpanded: true,
      decoration: const InputDecoration(labelText: 'Cidade em Sergipe'),
      items: _cities
          .map(
            (city) => DropdownMenuItem(
              value: city.id,
              child: Text(
                '${city.name} — ${city.stateCode}',
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          )
          .toList(),
      onChanged: (value) => setState(() => _cityId = value),
      validator: (v) => v == null ? 'Escolha sua cidade.' : null,
    ),
    const SizedBox(height: 14),
    TextFormField(
      controller: _headline,
      maxLength: 120,
      decoration: const InputDecoration(
        labelText: 'Uma frase sobre você (opcional)',
      ),
    ),
    const SizedBox(height: 4),
    TextFormField(
      controller: _bio,
      maxLength: 300,
      maxLines: 4,
      decoration: const InputDecoration(
        labelText: 'Apresentação (opcional)',
        alignLabelWithHint: true,
      ),
    ),
  ];

  List<Widget> _professionalFields() => [
    _ChoiceSection(
      title: 'Áreas de atuação',
      subtitle: 'Escolha até 6',
      items: _areas,
      selected: _areaIds,
      onTap: (id) => _toggle(_areaIds, id, 6),
    ),
    const SizedBox(height: 20),
    _ChoiceSection(
      title: 'Habilidades',
      subtitle: 'Escolha até 30',
      items: _skills,
      selected: _skillIds,
      onTap: (id) => _toggle(_skillIds, id, 30),
    ),
    const SizedBox(height: 20),
    TextField(
      controller: _custom,
      decoration: const InputDecoration(
        labelText: 'Outras habilidades',
        hintText: 'Separe por vírgulas',
      ),
    ),
  ];

  List<Widget> _clientFields() => [
    _ChoiceSection(
      title: 'Objetivos',
      subtitle: 'Escolha até 4',
      items: _goals,
      selected: _goalIds,
      onTap: (id) => _toggle(_goalIds, id, 4),
    ),
    const SizedBox(height: 20),
    TextField(
      controller: _needs,
      maxLength: 400,
      maxLines: 4,
      decoration: const InputDecoration(
        labelText: 'Conte mais sobre o que procura (opcional)',
        alignLabelWithHint: true,
      ),
    ),
  ];
}

class _ChoiceSection extends StatelessWidget {
  const _ChoiceSection({
    required this.title,
    required this.subtitle,
    required this.items,
    required this.selected,
    required this.onTap,
  });
  final String title;
  final String subtitle;
  final List<CatalogItem> items;
  final Set<int> selected;
  final ValueChanged<int> onTap;
  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(
        title,
        style: const TextStyle(
          fontSize: 17,
          color: brandInk,
          fontWeight: FontWeight.w700,
        ),
      ),
      Text(subtitle, style: const TextStyle(color: Color(0xFF6B7B75))),
      const SizedBox(height: 11),
      Wrap(
        spacing: 8,
        runSpacing: 8,
        children: items
            .map(
              (item) => FilterChip(
                label: Text(item.name),
                selected: selected.contains(item.id),
                onSelected: (_) => onTap(item.id),
              ),
            )
            .toList(),
      ),
    ],
  );
}
