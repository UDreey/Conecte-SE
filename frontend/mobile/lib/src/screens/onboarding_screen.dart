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
  bool _reviewProfile = false;
  String? _error;

  bool get _profileStep =>
      widget.controller.me?.profile == null || _reviewProfile;
  bool get _professional => widget.controller.me?.role == UserRole.profissional;
  int get _visualStep => _profileStep ? 1 : (_professional ? 2 : 3);

  @override
  void initState() {
    super.initState();
    final me = widget.controller.me;
    final profile = me?.profile;
    _name.text = profile?.displayName ?? me?.fullName.split(' ').first ?? '';
    _birth.text = profile?.birthDate ?? '';
    _headline.text = profile?.headline ?? '';
    _bio.text = profile?.bio ?? '';
    _needs.text = profile?.needsDescription ?? '';
    _cityId = profile?.cityId;
    _loadCatalogs();
  }

  @override
  void dispose() {
    _name.dispose();
    _birth.dispose();
    _headline.dispose();
    _bio.dispose();
    _custom.dispose();
    _needs.dispose();
    super.dispose();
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
              .map((item) => item.trim())
              .where((item) => item.isNotEmpty)
              .toList(),
        });
      } else {
        await widget.controller.api.put('/me/needs', {
          'goalIds': _goalIds.toList(),
          'needsDescription': _empty(_needs.text),
        });
      }
      await widget.controller.reloadMe();
      if (mounted && _reviewProfile) setState(() => _reviewProfile = false);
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
    backgroundColor: appSurface,
    body: SafeArea(
      child: Column(
        children: [
          OnboardingHeader(onSignOut: widget.controller.logout),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Form(
                    key: _form,
                    child: ListView(
                      padding: EdgeInsets.zero,
                      children: [
                        Center(
                          child: ConstrainedBox(
                            constraints: const BoxConstraints(maxWidth: 620),
                            child: Padding(
                              padding: const EdgeInsets.fromLTRB(
                                20,
                                18,
                                20,
                                26,
                              ),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.stretch,
                                children: [
                                  Text(
                                    _profileStep
                                        ? 'ETAPA 2 DE 4 · PERFIL'
                                        : _professional
                                        ? 'ETAPA 3 DE 4 · HABILIDADES'
                                        : 'ETAPA 4 DE 4 · NECESSIDADES',
                                    style: const TextStyle(
                                      color: appAccentStrong,
                                      fontSize: 11,
                                      fontWeight: FontWeight.w800,
                                      letterSpacing: .5,
                                    ),
                                  ),
                                  const SizedBox(height: 16),
                                  OnboardingProgress(currentStep: _visualStep),
                                  const SizedBox(height: 26),
                                  Text(
                                    _profileStep
                                        ? 'Conte um pouco sobre você'
                                        : _professional
                                        ? 'Seu conhecimento tem valor'
                                        : 'O que você busca neste momento?',
                                    style: Theme.of(context)
                                        .textTheme
                                        .headlineMedium,
                                  ),
                                  const SizedBox(height: 7),
                                  Text(
                                    _profileStep
                                        ? 'Deixe seu perfil com a sua cara. Sua história merece ser conhecida.'
                                        : _professional
                                        ? 'Escolha as áreas e habilidades que você gostaria de compartilhar.'
                                        : 'Selecione seus interesses para encontrar conexões que façam sentido.',
                                    style: const TextStyle(
                                      color: appSecondaryText,
                                      fontSize: 14,
                                      height: 1.45,
                                    ),
                                  ),
                                  const SizedBox(height: 24),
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
                                  const SizedBox(height: 22),
                                  if (!_profileStep) ...[
                                    OutlinedButton(
                                      onPressed: _busy
                                          ? null
                                          : () => setState(() {
                                              _reviewProfile = true;
                                              _error = null;
                                            }),
                                      style: OutlinedButton.styleFrom(
                                        minimumSize: const Size.fromHeight(48),
                                      ),
                                      child: const Text('Voltar'),
                                    ),
                                    const SizedBox(height: 10),
                                  ],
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
                                            _profileStep
                                                ? 'Continuar'
                                                : _professional
                                                ? 'Concluir meu perfil'
                                                : 'Concluir cadastro',
                                          ),
                                  ),
                                  const SizedBox(height: 13),
                                  const Text(
                                    'Uma etapa de cada vez.',
                                    textAlign: TextAlign.center,
                                    style: TextStyle(
                                      color: appSecondaryText,
                                      fontSize: 11,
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
          ),
        ],
      ),
    ),
  );

  List<Widget> _profileFields() => [
    const _FormHeading(
      'Como quer ser chamado(a)?',
      'Esses dados ajudam outras pessoas a reconhecer você.',
    ),
    const SizedBox(height: 12),
    TextFormField(
      controller: _name,
      textCapitalization: TextCapitalization.words,
      decoration: const InputDecoration(labelText: 'Seu nome de exibição'),
      validator: (value) =>
          (value?.trim().isEmpty ?? true) ? 'Informe seu nome.' : null,
    ),
    const SizedBox(height: 14),
    TextFormField(
      controller: _birth,
      readOnly: true,
      decoration: const InputDecoration(
        labelText: 'Data de nascimento',
        hintText: 'DD/MM/AAAA',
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
      validator: (value) =>
          (value?.isEmpty ?? true) ? 'Escolha sua data de nascimento.' : null,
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
      validator: (value) => value == null ? 'Escolha sua cidade.' : null,
    ),
    const SizedBox(height: 22),
    const _FormHeading('Sobre você', 'Opcional'),
    const SizedBox(height: 12),
    TextFormField(
      controller: _headline,
      maxLength: 120,
      decoration: const InputDecoration(labelText: 'Uma frase sobre você'),
    ),
    const SizedBox(height: 4),
    TextFormField(
      controller: _bio,
      maxLength: 300,
      maxLines: 4,
      decoration: const InputDecoration(
        labelText: 'Conte um pouco da sua experiência e interesses',
        alignLabelWithHint: true,
      ),
    ),
  ];

  List<Widget> _professionalFields() => [
    const _FormHeading(
      'Áreas de atuação',
      'Em quais áreas você tem experiência? Escolha uma ou mais.',
    ),
    const SizedBox(height: 12),
    _ChoiceSection(
      title: 'Áreas',
      subtitle: 'Escolha até 6',
      items: _areas,
      selected: _areaIds,
      onTap: (id) => _toggle(_areaIds, id, 6),
    ),
    const SizedBox(height: 24),
    _ChoiceSection(
      title: 'Habilidades',
      subtitle: '${_skillIds.length} de 30 selecionadas',
      items: _skills,
      selected: _skillIds,
      onTap: (id) => _toggle(_skillIds, id, 30),
    ),
    const SizedBox(height: 20),
    TextField(
      controller: _custom,
      decoration: const InputDecoration(
        labelText: 'Outras habilidades',
        hintText: 'Ex.: Planejamento financeiro',
      ),
    ),
  ];

  List<Widget> _clientFields() => [
    const _FormHeading(
      'Objetivos, interesses e necessidades',
      'Você pode combinar opções e mudar de ideia depois.',
    ),
    const SizedBox(height: 12),
    _ChoiceSection(
      title: 'O que você procura?',
      subtitle: 'Escolha até 4',
      items: _goals,
      selected: _goalIds,
      onTap: (id) => _toggle(_goalIds, id, 4),
      cardStyle: true,
    ),
    const SizedBox(height: 22),
    const _FormHeading('Descreva o que você precisa', 'Opcional'),
    const SizedBox(height: 12),
    TextField(
      controller: _needs,
      maxLength: 400,
      maxLines: 4,
      decoration: const InputDecoration(
        hintText: 'Ex.: Quero desenvolver um projeto de educação e procuro pessoas para colaborar.',
        alignLabelWithHint: true,
      ),
    ),
  ];
}

class OnboardingHeader extends StatelessWidget {
  const OnboardingHeader({super.key, this.onSignOut});
  final VoidCallback? onSignOut;

  @override
  Widget build(BuildContext context) => DecoratedBox(
    decoration: const BoxDecoration(
      color: appSurface,
      border: Border(bottom: BorderSide(color: appSeparator)),
    ),
    child: Padding(
      padding: const EdgeInsets.fromLTRB(20, 12, 10, 12),
      child: Row(
        children: [
          const Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Brand(compact: true),
                SizedBox(height: 5),
                Text(
                  'Seu espaço de novas possibilidades',
                  style: TextStyle(color: appSecondaryText, fontSize: 11),
                ),
              ],
            ),
          ),
          if (onSignOut != null)
            IconButton(
              tooltip: 'Sair',
              onPressed: onSignOut,
              color: appSecondaryText,
              icon: const Icon(Icons.logout, size: 21),
            )
          else
            const SizedBox(width: 38),
        ],
      ),
    ),
  );
}

class OnboardingProgress extends StatelessWidget {
  const OnboardingProgress({super.key, required this.currentStep});
  final int currentStep;
  static const labels = ['Cadastro', 'Perfil', 'Habilidades', 'Necessidades'];

  @override
  Widget build(BuildContext context) => Column(
    children: [
      Padding(
        padding: const EdgeInsets.symmetric(horizontal: 18),
        child: Row(
          children: List.generate(7, (index) {
            if (index.isOdd) {
              final connector = index ~/ 2;
              return Expanded(
                child: Divider(
                  height: 2,
                  thickness: 1.5,
                  color: connector < currentStep ? appAccent : appSeparator,
                ),
              );
            }
            final step = index ~/ 2;
            final completed = step < currentStep;
            final current = step == currentStep;
            return AnimatedContainer(
              duration: const Duration(milliseconds: 200),
              width: 30,
              height: 30,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: current
                    ? appAccentStrong
                    : completed
                    ? appAccentSoft
                    : appSurface,
                border: Border.all(
                  color: current
                      ? appAccentStrong
                      : completed
                      ? appAccent
                      : appSeparator,
                  width: 1.5,
                ),
              ),
              child: Center(
                child: completed
                    ? const Icon(Icons.check, size: 17, color: appSuccess)
                    : Text(
                        '${step + 1}',
                        style: TextStyle(
                          color: current ? appOnAccent : appDisabled,
                          fontSize: 12,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
              ),
            );
          }),
        ),
      ),
      const SizedBox(height: 7),
      Row(
        children: List.generate(
          labels.length,
          (step) => Expanded(
            child: Text(
              labels[step],
              textAlign: TextAlign.center,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(
                color: step == currentStep
                    ? appAccentStrong
                    : step < currentStep
                    ? appSuccess
                    : appDisabled,
                fontSize: 10,
                fontWeight: step == currentStep
                    ? FontWeight.w800
                    : FontWeight.w500,
              ),
            ),
          ),
        ),
      ),
    ],
  );
}

class _FormHeading extends StatelessWidget {
  const _FormHeading(this.title, this.detail);
  final String title;
  final String detail;

  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(title, style: Theme.of(context).textTheme.titleLarge),
      const SizedBox(height: 4),
      Text(
        detail,
        style: const TextStyle(
          color: appSecondaryText,
          fontSize: 12,
          height: 1.4,
        ),
      ),
    ],
  );
}

class _ChoiceSection extends StatelessWidget {
  const _ChoiceSection({
    required this.title,
    required this.subtitle,
    required this.items,
    required this.selected,
    required this.onTap,
    this.cardStyle = false,
  });
  final String title;
  final String subtitle;
  final List<CatalogItem> items;
  final Set<int> selected;
  final ValueChanged<int> onTap;
  final bool cardStyle;

  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Row(
        children: [
          Expanded(
            child: Text(
              title,
              style: const TextStyle(
                fontSize: 16,
                color: appText,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
          Text(
            subtitle,
            style: const TextStyle(color: appSecondaryText, fontSize: 11),
          ),
        ],
      ),
      const SizedBox(height: 11),
      if (cardStyle)
        ...items.map(
          (item) => Padding(
            padding: const EdgeInsets.only(bottom: 9),
            child: _ChoiceCard(
              item: item,
              selected: selected.contains(item.id),
              onTap: () => onTap(item.id),
            ),
          ),
        )
      else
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

class _ChoiceCard extends StatelessWidget {
  const _ChoiceCard({
    required this.item,
    required this.selected,
    required this.onTap,
  });
  final CatalogItem item;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => InkWell(
    onTap: onTap,
    borderRadius: BorderRadius.circular(14),
    child: AnimatedContainer(
      duration: const Duration(milliseconds: 180),
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: selected ? appAccentBlueSoft : appSurface,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(
          color: selected ? appAccentStrong : appSeparator,
          width: selected ? 1.5 : 1,
        ),
      ),
      child: Row(
        children: [
          Container(
            width: 34,
            height: 34,
            decoration: BoxDecoration(
              color: selected ? appAccentSoft : appBackground,
              borderRadius: BorderRadius.circular(10),
            ),
            child: Icon(
              Icons.auto_awesome_outlined,
              color: selected ? appAccentStrong : appAccent,
              size: 18,
            ),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              item.name,
              style: const TextStyle(
                color: appText,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
          Icon(
            selected ? Icons.radio_button_checked : Icons.radio_button_off,
            color: selected ? appAccentStrong : appSeparator,
            size: 20,
          ),
        ],
      ),
    ),
  );
}

class OnboardingFooter extends StatelessWidget {
  const OnboardingFooter({super.key});

  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.stretch,
    children: [
      Container(
        padding: const EdgeInsets.fromLTRB(20, 24, 20, 26),
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [appBrandGradientStart, appBrandGradientEnd],
          ),
        ),
        child: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'UM NOVO CAPÍTULO, JUNTOS',
              style: TextStyle(
                color: appHighlight,
                fontSize: 11,
                fontWeight: FontWeight.w800,
                letterSpacing: .6,
              ),
            ),
            SizedBox(height: 10),
            Text(
              'Experiência que conecta.\nConhecimento que transforma.',
              style: TextStyle(
                color: appOnAccent,
                fontSize: 22,
                height: 1.18,
                fontWeight: FontWeight.w800,
              ),
            ),
            SizedBox(height: 12),
            Text(
              'Sua história tem valor. E muito ainda está por vir.',
              style: TextStyle(color: appOnAccent, fontSize: 13, height: 1.4),
            ),
            SizedBox(height: 12),
            Text(
              'No seu tempo.\nDo seu jeito.',
              style: TextStyle(color: appOnAccent, fontSize: 12, height: 1.5),
            ),
          ],
        ),
      ),
      const ColoredBox(
        color: appSurface,
        child: Padding(
          padding: EdgeInsets.symmetric(horizontal: 20, vertical: 12),
          child: Text(
            'Conecte-SE 50+ · Uma etapa de cada vez.',
            style: TextStyle(color: appSecondaryText, fontSize: 10),
          ),
        ),
      ),
    ],
  );
}
