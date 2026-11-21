import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key, required this.controller});
  final AppController controller;
  @override
  Widget build(BuildContext context) {
    final me = controller.me!;
    final interests = me.role == UserRole.profissional
        ? [...me.areas, ...me.skills]
        : me.goals;
    return ListView(
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 30),
      children: [
        const PageIntro(
          'Sua apresentação',
          'Meu perfil',
          'Mantenha suas informações atualizadas para criar conexões melhores.',
        ),
        const SizedBox(height: 22),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(18),
            child: Column(
              children: [
                PersonAvatar(me.displayName, radius: 45),
                const SizedBox(height: 12),
                Text(
                  me.displayName,
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 24,
                    color: brandInk,
                    fontWeight: FontWeight.w800,
                  ),
                ),
                if (me.profile?.headline != null)
                  Text(
                    me.profile!.headline!,
                    textAlign: TextAlign.center,
                    style: const TextStyle(color: Color(0xFF586B65)),
                  ),
                if (me.profile?.city.isNotEmpty == true)
                  Padding(
                    padding: const EdgeInsets.only(top: 6),
                    child: Text(
                      me.profile!.city,
                      style: const TextStyle(color: brandGreen),
                    ),
                  ),
                const SizedBox(height: 14),
                OutlinedButton.icon(
                  onPressed: () => Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => EditProfileScreen(controller: controller),
                    ),
                  ),
                  icon: const Icon(Icons.edit_outlined),
                  label: const Text('Editar perfil'),
                ),
              ],
            ),
          ),
        ),
        if (me.profile?.bio != null) ...[
          const SizedBox(height: 20),
          const _Heading('Sobre mim'),
          const SizedBox(height: 8),
          Text(me.profile!.bio!, style: const TextStyle(height: 1.5)),
        ],
        const SizedBox(height: 20),
        _Heading(
          me.role == UserRole.profissional
              ? 'Áreas e habilidades'
              : 'Meus objetivos',
        ),
        const SizedBox(height: 10),
        if (interests.isEmpty)
          const Text('Nenhum interesse cadastrado.')
        else
          Wrap(
            spacing: 7,
            runSpacing: 7,
            children: interests
                .map(
                  (item) => Chip(label: Text(item), backgroundColor: brandMint),
                )
                .toList(),
          ),
        const SizedBox(height: 26),
        ListTile(
          tileColor: Colors.white,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
            side: const BorderSide(color: Color(0xFFE0E7E3)),
          ),
          leading: const Icon(Icons.mail_outline, color: brandGreen),
          title: const Text('E-mail'),
          subtitle: Text(me.email),
        ),
        const SizedBox(height: 12),
        OutlinedButton.icon(
          style: OutlinedButton.styleFrom(
            foregroundColor: const Color(0xFFA2372C),
            minimumSize: const Size.fromHeight(50),
          ),
          onPressed: () => _confirmLogout(context),
          icon: const Icon(Icons.logout),
          label: const Text('Sair da conta'),
        ),
        const SizedBox(height: 10),
        const Center(
          child: Text(
            'Conecte-SE 50+ • versão 1.0.0',
            style: TextStyle(fontSize: 12, color: Color(0xFF788780)),
          ),
        ),
      ],
    );
  }

  Future<void> _confirmLogout(BuildContext context) async {
    final yes = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Sair da conta?'),
        content: const Text(
          'Você precisará informar e-mail e senha para entrar novamente.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('Sair'),
          ),
        ],
      ),
    );
    if (yes == true) await controller.logout();
  }
}

class EditProfileScreen extends StatefulWidget {
  const EditProfileScreen({super.key, required this.controller});
  final AppController controller;
  @override
  State<EditProfileScreen> createState() => _EditProfileScreenState();
}

class _EditProfileScreenState extends State<EditProfileScreen> {
  late final TextEditingController _name, _birth, _headline, _bio;
  List<City> _cities = const [];
  int? _cityId;
  bool _busy = false;
  String? _error;
  @override
  void initState() {
    super.initState();
    final p = widget.controller.me!.profile!;
    _name = TextEditingController(text: p.displayName);
    _birth = TextEditingController(text: p.birthDate);
    _headline = TextEditingController(text: p.headline);
    _bio = TextEditingController(text: p.bio);
    _cityId = p.cityId;
    _load();
  }

  Future<void> _load() async {
    try {
      final data = await widget.controller.api.get('/catalog/cities');
      if (mounted) setState(() => _cities = modelList(data, City.fromJson));
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    }
  }

  Future<void> _save() async {
    setState(() => _busy = true);
    try {
      await widget.controller.api.put('/me/profile', {
        'displayName': _name.text.trim(),
        'birthDate': _birth.text,
        'cityId': _cityId,
        'headline': _headline.text.trim().isEmpty
            ? null
            : _headline.text.trim(),
        'bio': _bio.text.trim().isEmpty ? null : _bio.text.trim(),
      });
      await widget.controller.reloadMe();
      if (mounted) Navigator.pop(context);
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Editar perfil')),
    body: ListView(
      padding: const EdgeInsets.all(18),
      children: [
        if (_error != null) ...[
          ErrorNotice(_error!),
          const SizedBox(height: 14),
        ],
        TextField(
          controller: _name,
          decoration: const InputDecoration(labelText: 'Nome de exibição'),
        ),
        const SizedBox(height: 14),
        TextField(
          controller: _birth,
          readOnly: true,
          decoration: const InputDecoration(labelText: 'Data de nascimento'),
        ),
        const SizedBox(height: 14),
        DropdownButtonFormField<int>(
          initialValue: _cityId,
          isExpanded: true,
          decoration: const InputDecoration(labelText: 'Cidade'),
          items: _cities
              .map(
                (c) => DropdownMenuItem(
                  value: c.id,
                  child: Text(
                    c.name,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
              )
              .toList(),
          onChanged: (v) => _cityId = v,
        ),
        const SizedBox(height: 14),
        TextField(
          controller: _headline,
          maxLength: 120,
          decoration: const InputDecoration(labelText: 'Uma frase sobre você'),
        ),
        const SizedBox(height: 4),
        TextField(
          controller: _bio,
          maxLength: 300,
          maxLines: 5,
          decoration: const InputDecoration(
            labelText: 'Apresentação',
            alignLabelWithHint: true,
          ),
        ),
        const SizedBox(height: 18),
        FilledButton(
          onPressed: _busy ? null : _save,
          child: Text(_busy ? 'Salvando...' : 'Salvar alterações'),
        ),
      ],
    ),
  );
}

class _Heading extends StatelessWidget {
  const _Heading(this.text);
  final String text;
  @override
  Widget build(BuildContext context) => Text(
    text,
    style: const TextStyle(
      fontSize: 19,
      color: brandInk,
      fontWeight: FontWeight.w800,
    ),
  );
}
