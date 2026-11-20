import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class ConnectionsScreen extends StatefulWidget {
  const ConnectionsScreen({super.key, required this.controller});
  final AppController controller;
  @override
  State<ConnectionsScreen> createState() => _ConnectionsScreenState();
}

class _ConnectionsScreenState extends State<ConnectionsScreen> {
  List<ConnectionModel> _accepted = const [];
  List<ConnectionModel> _pending = const [];
  bool _loading = true;
  String? _error;
  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final direction = widget.controller.me!.role == UserRole.profissional
          ? 'received'
          : 'sent';
      final data = await Future.wait([
        widget.controller.api.get('/connections'),
        widget.controller.api.get('/connections/requests?direction=$direction'),
      ]);
      if (mounted)
        setState(() {
          _accepted = modelList(data[0], ConnectionModel.fromJson);
          _pending = modelList(data[1], ConnectionModel.fromJson);
        });
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _action(String id, String verb) async {
    try {
      await widget.controller.api.patch('/connections/$id/$verb');
      await _load();
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    }
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
    onRefresh: _load,
    child: ListView(
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
      children: [
        const PageIntro(
          'Sua rede',
          'Conexões',
          'Acompanhe solicitações e pessoas que já fazem parte da sua rede.',
        ),
        const SizedBox(height: 20),
        if (_error != null) ErrorNotice(_error!),
        if (_loading)
          const Padding(
            padding: EdgeInsets.all(48),
            child: Center(child: CircularProgressIndicator()),
          )
        else ...[
          if (_pending.isNotEmpty) ...[
            const _SectionTitle('Solicitações'),
            const SizedBox(height: 10),
            ..._pending.map(
              (item) => _ConnectionCard(
                item: item,
                pending: true,
                professional:
                    widget.controller.me!.role == UserRole.profissional,
                onAction: _action,
              ),
            ),
            const SizedBox(height: 22),
          ],
          const _SectionTitle('Conexões aceitas'),
          const SizedBox(height: 10),
          if (_accepted.isEmpty)
            const EmptyState(
              icon: Icons.handshake_outlined,
              title: 'Sua rede está começando',
              detail: 'Quando uma conexão for aceita, ela aparecerá aqui.',
            )
          else
            ..._accepted.map(
              (item) => _ConnectionCard(
                item: item,
                pending: false,
                professional: false,
                onAction: _action,
              ),
            ),
        ],
      ],
    ),
  );
}

class _ConnectionCard extends StatelessWidget {
  const _ConnectionCard({
    required this.item,
    required this.pending,
    required this.professional,
    required this.onAction,
  });
  final ConnectionModel item;
  final bool pending;
  final bool professional;
  final Future<void> Function(String, String) onAction;
  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.only(bottom: 10),
    child: Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          children: [
            Row(
              children: [
                PersonAvatar(item.displayName, radius: 23),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        item.displayName,
                        style: const TextStyle(
                          fontSize: 16,
                          color: brandInk,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      if (item.headline != null)
                        Text(
                          item.headline!,
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                      if (item.city != null)
                        Text(
                          item.city!,
                          style: const TextStyle(
                            fontSize: 12,
                            color: brandGreen,
                          ),
                        ),
                    ],
                  ),
                ),
              ],
            ),
            if (item.message != null)
              Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: Text(
                    '“${item.message}”',
                    style: const TextStyle(
                      fontStyle: FontStyle.italic,
                      color: Color(0xFF52655F),
                    ),
                  ),
                ),
              ),
            if (pending) ...[
              const SizedBox(height: 12),
              Row(
                children: professional
                    ? [
                        Expanded(
                          child: FilledButton(
                            onPressed: () => onAction(item.id, 'accept'),
                            child: const Text('Aceitar'),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: OutlinedButton(
                            onPressed: () => onAction(item.id, 'reject'),
                            child: const Text('Recusar'),
                          ),
                        ),
                      ]
                    : [
                        Expanded(
                          child: OutlinedButton(
                            onPressed: () => onAction(item.id, 'cancel'),
                            child: const Text('Cancelar solicitação'),
                          ),
                        ),
                      ],
              ),
            ],
          ],
        ),
      ),
    ),
  );
}

class _SectionTitle extends StatelessWidget {
  const _SectionTitle(this.text);
  final String text;
  @override
  Widget build(BuildContext context) => Text(
    text,
    style: const TextStyle(
      fontSize: 18,
      color: brandInk,
      fontWeight: FontWeight.w800,
    ),
  );
}
