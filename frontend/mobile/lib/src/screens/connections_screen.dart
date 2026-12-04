import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class ConnectionsScreen extends StatefulWidget {
  const ConnectionsScreen({
    super.key,
    required this.controller,
    required this.active,
  });
  final AppController controller;
  final bool active;
  @override
  State<ConnectionsScreen> createState() => _ConnectionsScreenState();
}

class _ConnectionsScreenState extends State<ConnectionsScreen> {
  List<ConnectionModel> _accepted = const [];
  List<ConnectionModel> _pending = const [];
  bool _loading = false;
  bool _loaded = false;
  bool _acting = false;
  String? _error;
  bool get _professional => widget.controller.me!.role == UserRole.profissional;

  @override
  void initState() {
    super.initState();
    if (widget.active) _load();
  }

  @override
  void didUpdateWidget(covariant ConnectionsScreen oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.active && !oldWidget.active && !_acting) _load();
  }

  Future<void> _load() async {
    if (_loading) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final direction = _professional ? 'received' : 'sent';
      final data = await Future.wait([
        widget.controller.api.get('/connections'),
        widget.controller.api.get('/connections/requests?direction=$direction'),
      ]);
      final acceptedPage = data[0] as Json;
      final pendingPage = data[1] as Json;
      if (mounted)
        setState(() {
          _accepted = modelList(
            acceptedPage['content'],
            ConnectionModel.fromJson,
          );
          _pending = modelList(
            pendingPage['content'],
            ConnectionModel.fromJson,
          );
          _loaded = true;
        });
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _action(ConnectionModel item, String verb) async {
    if (_acting || _loading) return;
    setState(() {
      _acting = true;
      _error = null;
    });
    try {
      if (verb == 'remove') {
        final confirmed = await showDialog<bool>(
          context: context,
          builder: (context) => AlertDialog(
            title: const Text('Desfazer conexão?'),
            content: Text(
              'A conexão com ${item.displayName} e as mensagens da conversa serão removidas.',
            ),
            actions: [
              TextButton(
                onPressed: () => Navigator.pop(context, false),
                child: const Text('Manter conexão'),
              ),
              FilledButton(
                onPressed: () => Navigator.pop(context, true),
                child: const Text('Desfazer conexão'),
              ),
            ],
          ),
        );
        if (confirmed != true || !mounted) return;
        await widget.controller.api.delete('/connections/${item.id}');
      } else {
        await widget.controller.api.patch('/connections/${item.id}/$verb');
      }
      if (!mounted) return;
      setState(() {
        _pending = _pending.where((entry) => entry.id != item.id).toList();
        if (verb == 'remove') {
          _accepted = _accepted.where((entry) => entry.id != item.id).toList();
        }
      });
      await _load();
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _acting = false);
    }
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
    onRefresh: () async {
      if (!_acting) await _load();
    },
    child: ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
      children: [
        const SectionIntro(
          'Suas conexões',
          'Acompanhe solicitações e pessoas que já fazem parte da sua rede.',
        ),
        const SizedBox(height: 20),
        if (_error != null) ErrorNotice(_error!),
        if (_loading && !_loaded)
          const Padding(
            padding: EdgeInsets.all(48),
            child: Center(child: CircularProgressIndicator()),
          )
        else if (_loaded) ...[
          _SectionTitle(
            _professional
                ? 'Solicitações pendentes recebidas'
                : 'Solicitações pendentes enviadas',
          ),
          const SizedBox(height: 10),
          if (_pending.isEmpty)
            const EmptyState(
              icon: Icons.schedule,
              title: 'Nenhuma solicitação pendente',
              detail: 'As novas solicitações aparecerão aqui.',
            )
          else
            ..._pending.map(
              (item) => _ConnectionCard(
                item: item,
                pending: true,
                professional: _professional,
                onAction: _acting || _loading
                    ? null
                    : (verb) => _action(item, verb),
              ),
            ),
          const SizedBox(height: 22),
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
                onAction: _acting || _loading
                    ? null
                    : (verb) => _action(item, verb),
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
  final ValueChanged<String>? onAction;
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
                      color: appSecondaryText,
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
                            onPressed: onAction == null
                                ? null
                                : () => onAction!('accept'),
                            child: const Text('Aceitar'),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: OutlinedButton(
                            onPressed: onAction == null
                                ? null
                                : () => onAction!('reject'),
                            child: const Text('Recusar'),
                          ),
                        ),
                      ]
                    : [
                        Expanded(
                          child: OutlinedButton(
                            onPressed: onAction == null
                                ? null
                                : () => onAction!('cancel'),
                            child: const Text('Cancelar solicitação'),
                          ),
                        ),
                      ],
              ),
            ] else ...[
              const SizedBox(height: 12),
              Align(
                alignment: Alignment.centerRight,
                child: OutlinedButton(
                  onPressed: onAction == null
                      ? null
                      : () => onAction!('remove'),
                  child: const Text('Desfazer conexão'),
                ),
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
