import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/app_controller.dart';
import '../core/models.dart';
import '../services/intelligent_search_service.dart';
import '../theme.dart';
import '../widgets/common.dart';
import 'public_profile_screen.dart';

class IntelligentSearchScreen extends StatefulWidget {
  const IntelligentSearchScreen({super.key, required this.controller});
  final AppController controller;

  @override
  State<IntelligentSearchScreen> createState() =>
      _IntelligentSearchScreenState();
}

class _IntelligentSearchScreenState extends State<IntelligentSearchScreen> {
  final _draft = TextEditingController();
  final _scroll = ScrollController();
  late final IntelligentSearchService _service;
  List<IntelligentSearchResult> _history = const [];
  final Map<String, String> _connectionStatus = {};
  bool _loading = true;
  bool _sending = false;
  String? _connectingId;
  String? _error;

  @override
  void initState() {
    super.initState();
    _service = IntelligentSearchService(widget.controller.api);
    _loadHistory();
  }

  @override
  void dispose() {
    _draft.dispose();
    _scroll.dispose();
    super.dispose();
  }

  Future<void> _loadHistory() async {
    final values = await _service.loadHistory(widget.controller.me!.id);
    if (!mounted) return;
    setState(() {
      _history = values;
      _loading = false;
    });
    _scrollToBottom();
  }

  Future<void> _submit() async {
    final query = _draft.text.trim();
    if (query.isEmpty || _sending) return;
    setState(() {
      _sending = true;
      _error = null;
    });
    _draft.clear();
    _scrollToBottom();
    try {
      final result = await _service.search(query);
      final next = [result, ..._history];
      await _service.saveHistory(widget.controller.me!.id, next);
      if (mounted) setState(() => _history = next);
    } catch (error) {
      if (mounted) setState(() => _error = _friendlyError(error));
    } finally {
      if (mounted) {
        setState(() => _sending = false);
        _scrollToBottom();
      }
    }
  }

  Future<void> _clearHistory() async {
    if (_history.isEmpty) return;
    final clear = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Iniciar uma nova busca?'),
        content: const Text(
          'O histórico desta conversa será removido do aparelho.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('Nova busca'),
          ),
        ],
      ),
    );
    if (clear != true) return;
    await _service.saveHistory(widget.controller.me!.id, const []);
    if (mounted) setState(() => _history = const []);
  }

  Future<void> _openProfile(String userId) async {
    await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) =>
            PublicProfileScreen(controller: widget.controller, userId: userId),
      ),
    );
  }

  Future<void> _requestConnection(UserCardModel person) async {
    if (_connectingId != null || _connectionStatus.containsKey(person.id))
      return;
    setState(() => _connectingId = person.id);
    final suggestions = await _service.connectionSuggestions(person.id);
    if (!mounted) return;
    final note = TextEditingController();
    final send = await showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      backgroundColor: appSurface,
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
            Text(
              'Conectar com ${person.displayName}',
              style: Theme.of(context).textTheme.titleLarge,
            ),
            const SizedBox(height: 7),
            const Text(
              'Envie uma mensagem de apresentação ou escolha uma sugestão da IA.',
              style: TextStyle(color: appSecondaryText),
            ),
            if (suggestions.isNotEmpty) ...[
              const SizedBox(height: 14),
              const Text(
                'Sugestões',
                style: TextStyle(color: appText, fontWeight: FontWeight.w700),
              ),
              const SizedBox(height: 8),
              ...suggestions
                  .take(3)
                  .map(
                    (text) => Padding(
                      padding: const EdgeInsets.only(bottom: 7),
                      child: InkWell(
                        onTap: () => note.text = text,
                        borderRadius: BorderRadius.circular(12),
                        child: Container(
                          width: double.infinity,
                          padding: const EdgeInsets.all(11),
                          decoration: BoxDecoration(
                            color: appAccentBlueSoft,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: appSeparator),
                          ),
                          child: Text(
                            text,
                            style: const TextStyle(
                              fontSize: 13,
                              color: appText,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
            ],
            const SizedBox(height: 12),
            TextField(
              controller: note,
              maxLength: 250,
              maxLines: 4,
              decoration: const InputDecoration(
                labelText: 'Mensagem (opcional)',
                alignLabelWithHint: true,
              ),
            ),
            const SizedBox(height: 10),
            FilledButton.icon(
              onPressed: () => Navigator.pop(context, true),
              icon: const Icon(Icons.person_add_alt_1),
              label: const Text('Enviar solicitação'),
            ),
          ],
        ),
      ),
    );
    try {
      if (send == true) {
        await widget.controller.api.post('/connections', {
          'targetUserId': person.id,
          'message': note.text.trim().isEmpty ? null : note.text.trim(),
        });
        if (mounted) {
          setState(() => _connectionStatus[person.id] = 'Solicitação enviada');
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Solicitação enviada com sucesso.')),
          );
        }
      }
    } catch (error) {
      if (mounted) setState(() => _error = _friendlyError(error));
    } finally {
      note.dispose();
      if (mounted) setState(() => _connectingId = null);
    }
  }

  void _scrollToBottom() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (_scroll.hasClients) {
        _scroll.animateTo(
          _scroll.position.maxScrollExtent,
          duration: const Duration(milliseconds: 280),
          curve: Curves.easeOut,
        );
      }
    });
  }

  String _friendlyError(Object error) {
    if (error is ApiException) {
      if (error.status == 429)
        return 'Você atingiu o limite de buscas por enquanto. Tente novamente mais tarde.';
      if (error.status == 401)
        return 'Sua sessão expirou. Entre novamente para continuar.';
      if (error.status >= 500)
        return 'O assistente está indisponível no momento. Tente novamente em instantes.';
    }
    return readableError(error);
  }

  @override
  Widget build(BuildContext context) {
    final results = _history.reversed.toList();
    return ColoredBox(
      color: appBackground,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(8, 6, 8, 8),
        child: Container(
          decoration: BoxDecoration(
            color: appAccentSoft.withValues(alpha: .35),
            borderRadius: BorderRadius.circular(18),
            border: Border.all(color: appSeparator),
          ),
          child: Column(
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(12, 8, 8, 2),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    const Spacer(),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 5,
                      ),
                      decoration: BoxDecoration(
                        color: appAccentBlueSoft,
                        borderRadius: BorderRadius.circular(20),
                      ),
                      child: const Text(
                        'Hoje',
                        style: TextStyle(
                          color: appAccentStrong,
                          fontSize: 11,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    Expanded(
                      child: Align(
                        alignment: Alignment.centerRight,
                        child: IconButton(
                          tooltip: 'Nova busca',
                          onPressed: _history.isEmpty ? null : _clearHistory,
                          icon: const Icon(
                            Icons.add_comment_outlined,
                            size: 20,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              Expanded(
                child: _loading
                    ? const Center(child: CircularProgressIndicator())
                    : ListView(
                        controller: _scroll,
                        padding: const EdgeInsets.fromLTRB(10, 8, 10, 14),
                        children: [
                          const _AssistantBubble(
                            text: 'Olá, sou seu assistente inteligente. Como posso ajudar você hoje?',
                          ),
                          for (final result in results) ...[
                            const SizedBox(height: 10),
                            _UserBubble(text: result.query),
                            const SizedBox(height: 10),
                            _AssistantBubble(text: result.answer),
                            if (result.matches.isNotEmpty) ...[
                              const SizedBox(height: 10),
                              ...result.matches.map(
                                (person) => Padding(
                                  padding: const EdgeInsets.only(bottom: 9),
                                  child: _AiPersonCard(
                                    person: person,
                                    status: _connectionStatus[person.id],
                                    connecting: _connectingId == person.id,
                                    onProfile: () => _openProfile(person.id),
                                    onConnect: () => _requestConnection(person),
                                  ),
                                ),
                              ),
                            ],
                          ],
                          if (_sending) ...[
                            const SizedBox(height: 10),
                            const _ThinkingBubble(),
                          ],
                          if (_error != null) ...[
                            const SizedBox(height: 10),
                            ErrorNotice(_error!),
                          ],
                        ],
                      ),
              ),
              _Composer(controller: _draft, sending: _sending, onSend: _submit),
            ],
          ),
        ),
      ),
    );
  }
}

class _AssistantBubble extends StatelessWidget {
  const _AssistantBubble({required this.text});
  final String text;

  @override
  Widget build(BuildContext context) => Align(
    alignment: Alignment.centerLeft,
    child: Container(
      constraints: const BoxConstraints(maxWidth: 310),
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
      decoration: BoxDecoration(
        color: appSurface,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: appSeparator),
      ),
      child: Text(
        text,
        style: const TextStyle(color: appText, fontSize: 15, height: 1.35),
      ),
    ),
  );
}

class _UserBubble extends StatelessWidget {
  const _UserBubble({required this.text});
  final String text;

  @override
  Widget build(BuildContext context) => Align(
    alignment: Alignment.centerRight,
    child: Container(
      constraints: const BoxConstraints(maxWidth: 300),
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
      decoration: BoxDecoration(
        color: appAccentStrong,
        borderRadius: BorderRadius.circular(14),
      ),
      child: Text(
        text,
        style: const TextStyle(color: appOnAccent, fontSize: 15, height: 1.35),
      ),
    ),
  );
}

class _ThinkingBubble extends StatelessWidget {
  const _ThinkingBubble();

  @override
  Widget build(BuildContext context) => const Align(
    alignment: Alignment.centerLeft,
    child: DecoratedBox(
      decoration: BoxDecoration(
        color: appSurface,
        borderRadius: BorderRadius.all(Radius.circular(14)),
      ),
      child: Padding(
        padding: EdgeInsets.symmetric(horizontal: 14, vertical: 11),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            SizedBox.square(
              dimension: 16,
              child: CircularProgressIndicator(strokeWidth: 2),
            ),
            SizedBox(width: 9),
            Text(
              'Procurando profissionais...',
              style: TextStyle(color: appSecondaryText),
            ),
          ],
        ),
      ),
    ),
  );
}

class _AiPersonCard extends StatelessWidget {
  const _AiPersonCard({
    required this.person,
    required this.status,
    required this.connecting,
    required this.onProfile,
    required this.onConnect,
  });
  final UserCardModel person;
  final String? status;
  final bool connecting;
  final VoidCallback onProfile;
  final VoidCallback onConnect;

  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(13),
    decoration: BoxDecoration(
      color: appAccentBlueSoft,
      borderRadius: BorderRadius.circular(14),
      border: Border.all(color: appSeparator),
    ),
    child: Column(
      children: [
        Row(
          children: [
            PersonAvatar(person.displayName, radius: 23),
            const SizedBox(width: 11),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    person.displayName,
                    style: const TextStyle(
                      color: appText,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    person.headline ??
                        person.featuredSkills.firstOrNull ??
                        'Profissional da comunidade',
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: appSecondaryText,
                      fontSize: 12,
                    ),
                  ),
                ],
              ),
            ),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 5),
              decoration: BoxDecoration(
                color: appSurface,
                borderRadius: BorderRadius.circular(10),
              ),
              child: Text(
                '${person.compatibility}%',
                style: const TextStyle(
                  color: appAccentStrong,
                  fontSize: 11,
                  fontWeight: FontWeight.w800,
                ),
              ),
            ),
          ],
        ),
        const SizedBox(height: 11),
        Row(
          children: [
            Expanded(
              child: OutlinedButton(
                onPressed: onProfile,
                child: const Text('Ver perfil'),
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: FilledButton(
                onPressed: connecting || status != null ? null : onConnect,
                style: FilledButton.styleFrom(
                  minimumSize: const Size(0, 42),
                  padding: const EdgeInsets.symmetric(horizontal: 8),
                ),
                child: Text(
                  status ?? (connecting ? 'Preparando...' : 'Conectar'),
                  maxLines: 1,
                ),
              ),
            ),
          ],
        ),
      ],
    ),
  );
}

class _Composer extends StatelessWidget {
  const _Composer({
    required this.controller,
    required this.sending,
    required this.onSend,
  });
  final TextEditingController controller;
  final bool sending;
  final VoidCallback onSend;

  @override
  Widget build(BuildContext context) => SafeArea(
    top: false,
    child: Container(
      padding: const EdgeInsets.fromLTRB(8, 8, 8, 8),
      decoration: const BoxDecoration(
        color: appSurface,
        border: Border(top: BorderSide(color: appSeparator)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          Expanded(
            child: TextField(
              controller: controller,
              enabled: !sending,
              minLines: 1,
              maxLines: 4,
              maxLength: 1000,
              buildCounter: (
                _, {
                required currentLength,
                required isFocused,
                maxLength,
              }) => null,
              textInputAction: TextInputAction.newline,
              decoration: const InputDecoration(
                hintText: 'Escreva uma mensagem...',
                contentPadding: EdgeInsets.symmetric(
                  horizontal: 13,
                  vertical: 11,
                ),
              ),
            ),
          ),
          const SizedBox(width: 7),
          FilledButton(
            onPressed: sending ? null : onSend,
            style: FilledButton.styleFrom(
              minimumSize: const Size(74, 48),
              padding: const EdgeInsets.symmetric(horizontal: 13),
            ),
            child: const Text('Enviar'),
          ),
        ],
      ),
    ),
  );
}
