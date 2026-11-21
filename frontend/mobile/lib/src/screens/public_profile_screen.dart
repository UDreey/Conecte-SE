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
  String? _connectionStatus;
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
      final profile = PublicProfile.fromJson(data);
      if (mounted) {
        setState(() {
          _profile = profile;
          _connectionStatus = profile.connectionStatus;
        });
      }
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    }
  }

  Future<void> _connect() async {
    var note = '';
    final message = await showModalBottomSheet<String>(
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
              onChanged: (value) => note = value,
              maxLines: 4,
              maxLength: 250,
              decoration: const InputDecoration(
                labelText: 'Mensagem (opcional)',
                alignLabelWithHint: true,
              ),
            ),
            const SizedBox(height: 12),
            FilledButton(
              onPressed: () => Navigator.pop(context, note.trim()),
              child: const Text('Enviar solicitação'),
            ),
          ],
        ),
      ),
    );
    if (message == null || !mounted) return;
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await widget.controller.api.post('/connections', {
        'targetUserId': widget.userId,
        'message': message.isEmpty ? null : message,
      });
      if (mounted) {
        setState(() => _connectionStatus = 'PENDING_SENT');
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(const SnackBar(content: Text('Solicitação enviada.')));
      }
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final viewer = widget.controller.me;
    final canRequest =
        viewer?.role == UserRole.cliente &&
        _profile?.role == UserRole.profissional &&
        viewer?.id != _profile?.id &&
        (_connectionStatus == null || _connectionStatus == 'NONE');
    final statusText = _statusText(_connectionStatus);
    return Scaffold(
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
                      color: appSecondaryText,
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
                if (canRequest)
                  FilledButton.icon(
                    onPressed: _busy ? null : _connect,
                    icon: const Icon(Icons.person_add_alt_1),
                    label: const Text('Quero me conectar'),
                  )
                else if (statusText != null)
                  Container(
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: brandMint,
                      borderRadius: BorderRadius.circular(14),
                    ),
                    child: Text(
                      statusText,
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
  }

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
  String? _statusText(String? status) => switch (status) {
    'PENDING_SENT' => 'Solicitação enviada',
    'PENDING_RECEIVED' => 'Esta pessoa quer se conectar com você',
    'ACCEPTED' => 'Vocês já estão conectados',
    _ => null,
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
      border: Border.all(color: appSeparator),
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
          style: const TextStyle(fontSize: 11, color: appSecondaryText),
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
