import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class PublicProfileScreen extends StatefulWidget {
  const PublicProfileScreen({
    super.key,
    required this.controller,
    required this.userId,
  });
  final AppController controller;
  final String userId;
  @override
  State<PublicProfileScreen> createState() => _PublicProfileScreenState();
}

class _PublicProfileScreenState extends State<PublicProfileScreen> {
  PublicProfile? _profile;
  bool _busy = false;
  String? _error;
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final data =
          await widget.controller.api.get('/users/${widget.userId}') as Json;
      if (mounted) setState(() => _profile = PublicProfile.fromJson(data));
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    }
  }

  Future<void> _connect() async {
    final note = TextEditingController();
    final send = await showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      builder: (context) => Padding(
        padding: EdgeInsets.fromLTRB(
          20,
          22,
          20,
          MediaQuery.viewInsetsOf(context).bottom + 22,
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Enviar solicitação',
              style: TextStyle(
                fontSize: 22,
                color: brandInk,
                fontWeight: FontWeight.w800,
              ),
            ),
            const SizedBox(height: 8),
            const Text(
              'Uma mensagem pessoal aumenta as chances de uma boa conversa.',
            ),
            const SizedBox(height: 16),
            TextField(
              controller: note,
              maxLines: 4,
              maxLength: 500,
              decoration: const InputDecoration(
                labelText: 'Mensagem (opcional)',
                alignLabelWithHint: true,
              ),
            ),
            const SizedBox(height: 12),
            FilledButton(
              onPressed: () => Navigator.pop(context, true),
              child: const Text('Enviar solicitação'),
            ),
          ],
        ),
      ),
    );
    if (send != true) return;
    setState(() => _busy = true);
    try {
      await widget.controller.api.post('/connections', {
        'targetUserId': widget.userId,
        'message': note.text.trim().isEmpty ? null : note.text.trim(),
      });
      await _load();
      if (mounted)
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(const SnackBar(content: Text('Solicitação enviada.')));
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _busy = false);
      note.dispose();
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Perfil')),
    body: _profile == null
        ? Center(
            child: _error == null
                ? const CircularProgressIndicator()
                : Padding(
                    padding: const EdgeInsets.all(20),
                    child: ErrorNotice(_error!),
                  ),
          )
        : ListView(
            padding: const EdgeInsets.fromLTRB(18, 10, 18, 32),
            children: [
              Center(child: PersonAvatar(_profile!.displayName, radius: 48)),
              const SizedBox(height: 14),
              Text(
                _profile!.displayName,
                textAlign: TextAlign.center,
                style: const TextStyle(
                  fontSize: 27,
                  color: brandInk,
                  fontWeight: FontWeight.w800,
                ),
              ),
              if (_profile!.headline != null)
                Text(
                  _profile!.headline!,
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 16,
                    color: Color(0xFF5D7069),
                  ),
                ),
              if (_profile!.city != null)
                Padding(
                  padding: const EdgeInsets.only(top: 6),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      const Icon(
                        Icons.location_on_outlined,
                        size: 17,
                        color: brandGreen,
                      ),
                      Text(_profile!.city!),
                    ],
                  ),
                ),
              const SizedBox(height: 20),
              Row(
                children: [
                  Expanded(
                    child: _Stat(
                      '${_profile!.compatibility}%',
                      'compatibilidade',
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: _Stat(
                      '${_profile!.yearsOfExperience}',
                      'anos de experiência',
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: _Stat('${_profile!.totalConnections}', 'conexões'),
                  ),
                ],
              ),
              if (_error != null) ...[
                const SizedBox(height: 16),
                ErrorNotice(_error!),
              ],
              const SizedBox(height: 22),
              if (_profile!.connectionStatus == null)
                FilledButton.icon(
                  onPressed: _busy ? null : _connect,
                  icon: const Icon(Icons.person_add_alt_1),
                  label: const Text('Quero me conectar'),
                )
              else
                Container(
                  padding: const EdgeInsets.all(14),
                  decoration: BoxDecoration(
                    color: brandMint,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Text(
                    _statusText(_profile!.connectionStatus!),
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      color: brandGreen,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
              if (_profile!.bio != null) ...[
                const SizedBox(height: 26),
                const _Title('Sobre'),
                const SizedBox(height: 8),
                Text(_profile!.bio!, style: const TextStyle(height: 1.5)),
              ],
              if (_profile!.areas.isNotEmpty) ...[
                const SizedBox(height: 24),
                const _Title('Áreas de atuação'),
                const SizedBox(height: 9),
                _chips(_profile!.areas),
              ],
              if (_profile!.skills.isNotEmpty) ...[
                const SizedBox(height: 24),
                const _Title('Habilidades'),
                const SizedBox(height: 9),
                _chips(_profile!.skills),
              ],
              if (_profile!.sharedInterests.isNotEmpty) ...[
                const SizedBox(height: 24),
                const _Title('Interesses em comum'),
                const SizedBox(height: 9),
                _chips(_profile!.sharedInterests, green: true),
              ],
            ],
          ),
  );
  Widget _chips(List<String> values, {bool green = false}) => Wrap(
    spacing: 7,
    runSpacing: 7,
    children: values
        .map(
          (item) => Chip(
            label: Text(item),
            backgroundColor: green ? brandMint : null,
          ),
        )
        .toList(),
  );
  String _statusText(String status) => switch (status) {
    'PENDING_SENT' => 'Solicitação enviada',
    'PENDING_RECEIVED' => 'Esta pessoa quer se conectar com você',
    'ACCEPTED' => 'Vocês já estão conectados',
    _ => status,
  };
}

class _Stat extends StatelessWidget {
  const _Stat(this.value, this.label);
  final String value;
  final String label;
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.symmetric(vertical: 13, horizontal: 5),
    decoration: BoxDecoration(
      color: Colors.white,
      borderRadius: BorderRadius.circular(15),
      border: Border.all(color: const Color(0xFFE0E7E3)),
    ),
    child: Column(
      children: [
        Text(
          value,
          style: const TextStyle(
            fontSize: 19,
            color: brandGreen,
            fontWeight: FontWeight.w800,
          ),
        ),
        Text(
          label,
          textAlign: TextAlign.center,
          style: const TextStyle(fontSize: 11, color: Color(0xFF64756F)),
        ),
      ],
    ),
  );
}

class _Title extends StatelessWidget {
  const _Title(this.text);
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
