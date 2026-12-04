import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';

class MessagesScreen extends StatefulWidget {
  const MessagesScreen({
    super.key,
    required this.controller,
    required this.active,
    required this.conversation,
    required this.onOpenConversation,
    required this.onCloseConversation,
  });
  final AppController controller;
  final bool active;
  final ConversationModel? conversation;
  final ValueChanged<ConversationModel> onOpenConversation;
  final VoidCallback onCloseConversation;
  @override
  State<MessagesScreen> createState() => _MessagesScreenState();
}

class _MessagesScreenState extends State<MessagesScreen> {
  List<ConversationModel> _items = const [];
  bool _loading = false;
  bool _loaded = false;
  String? _error;
  @override
  void initState() {
    super.initState();
    if (widget.active) _load();
  }

  @override
  void didUpdateWidget(covariant MessagesScreen oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.conversation == null &&
        (oldWidget.conversation != null ||
            (widget.active && !oldWidget.active))) {
      _load();
    }
  }

  Future<void> _load() async {
    if (_loading) return;
    setState(() => _loading = true);
    try {
      final data = await widget.controller.api.get('/conversations') as Json;
      if (mounted) {
        setState(() {
          _items = modelList(data['content'], ConversationModel.fromJson);
          _error = null;
          _loaded = true;
        });
      }
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final conversation = widget.conversation;
    if (conversation != null) {
      return ChatScreen(
        key: ValueKey(conversation.id),
        controller: widget.controller,
        conversation: conversation,
        onBack: widget.onCloseConversation,
      );
    }
    return RefreshIndicator(
      onRefresh: _load,
      child: ListView(
        key: const PageStorageKey('conversation-list'),
        padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
        children: [
          const SectionIntro(
            'Mensagens',
            'Suas conversas com conexões aceitas.',
          ),
          const SizedBox(height: 20),
          if (_error != null) ErrorNotice(_error!),
          if (_loading && !_loaded)
            const Padding(
              padding: EdgeInsets.all(48),
              child: Center(child: CircularProgressIndicator()),
            )
          else if (_items.isEmpty)
            const EmptyState(
              icon: Icons.chat_bubble_outline,
              title: 'Nenhuma conversa ainda',
              detail: 'As mensagens ficam disponíveis depois que uma conexão é aceita.',
            )
          else ...[
            Text('Conversas', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 10),
            ..._items.map(
              (item) => Padding(
                padding: const EdgeInsets.only(bottom: 9),
                child: Card(
                  child: ListTile(
                    contentPadding: const EdgeInsets.symmetric(
                      horizontal: 14,
                      vertical: 8,
                    ),
                    leading: PersonAvatar(item.displayName, radius: 23),
                    title: Text(
                      item.displayName,
                      style: const TextStyle(
                        color: brandInk,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    subtitle: Text(
                      item.lastMessage ?? 'Comece a conversar',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    trailing: item.unreadCount > 0
                        ? Badge(label: Text('${item.unreadCount}'))
                        : const Icon(Icons.chevron_right),
                    onTap: () => widget.onOpenConversation(item),
                  ),
                ),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class ChatScreen extends StatefulWidget {
  const ChatScreen({
    super.key,
    required this.controller,
    required this.conversation,
    required this.onBack,
  });
  final AppController controller;
  final ConversationModel conversation;
  final VoidCallback onBack;
  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends State<ChatScreen> {
  final _text = TextEditingController();
  List<ChatMessage> _messages = const [];
  bool _sending = false;
  String? _error;
  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _text.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    try {
      final data = await widget.controller.api.get(
        '/conversations/${widget.conversation.id}/messages?size=50',
      ) as Json;
      await widget.controller.api.patch(
        '/conversations/${widget.conversation.id}/read',
      );
      if (mounted)
        setState(
          () => _messages = modelList(data['content'], ChatMessage.fromJson),
        );
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    }
  }

  Future<void> _send() async {
    final content = _text.text.trim();
    if (content.isEmpty) return;
    setState(() => _sending = true);
    try {
      await widget.controller.api.post(
        '/conversations/${widget.conversation.id}/messages',
        {'content': content},
      );
      if (!mounted) return;
      _text.clear();
      await _load();
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.fromLTRB(14, 0, 14, 8),
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        TextButton.icon(
          onPressed: widget.onBack,
          icon: const Icon(Icons.chevron_left),
          label: const Text('Conversas'),
        ),
        Expanded(
          child: Card(
            clipBehavior: Clip.antiAlias,
            child: Column(
              children: [
                ListTile(
                  leading: PersonAvatar(
                    widget.conversation.displayName,
                    radius: 18,
                  ),
                  title: Text(
                    widget.conversation.displayName,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                  subtitle: const Text('Conexão aceita'),
                ),
                const Divider(height: 1),
                if (_error != null)
                  Padding(
                    padding: const EdgeInsets.all(10),
                    child: ErrorNotice(_error!),
                  ),
                Expanded(
                  child: ColoredBox(
                    color: appBackground,
                    child: _messages.isEmpty
                        ? const EmptyState(
                            icon: Icons.waving_hand_outlined,
                            title: 'Diga olá',
                            detail:
                                'Envie uma mensagem para iniciar a conversa.',
                          )
                        : ListView.builder(
                            reverse: true,
                            padding: const EdgeInsets.all(14),
                            itemCount: _messages.length,
                            itemBuilder: (context, index) {
                              final message =
                                  _messages[_messages.length - 1 - index];
                              final mine =
                                  message.senderId == widget.controller.me!.id;
                              return Align(
                                alignment: mine
                                    ? Alignment.centerRight
                                    : Alignment.centerLeft,
                                child: Container(
                                  constraints: const BoxConstraints(
                                    maxWidth: 310,
                                  ),
                                  margin: const EdgeInsets.only(bottom: 8),
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 14,
                                    vertical: 10,
                                  ),
                                  decoration: BoxDecoration(
                                    color: mine ? brandGreen : Colors.white,
                                    borderRadius: BorderRadius.only(
                                      topLeft: const Radius.circular(17),
                                      topRight: const Radius.circular(17),
                                      bottomLeft: Radius.circular(
                                        mine ? 17 : 4,
                                      ),
                                      bottomRight: Radius.circular(
                                        mine ? 4 : 17,
                                      ),
                                    ),
                                  ),
                                  child: Text(
                                    message.content,
                                    style: TextStyle(
                                      color: mine ? Colors.white : brandInk,
                                      height: 1.35,
                                    ),
                                  ),
                                ),
                              );
                            },
                          ),
                  ),
                ),
                Container(
                  color: Colors.white,
                  padding: const EdgeInsets.fromLTRB(12, 9, 8, 9),
                  child: Row(
                    children: [
                      Expanded(
                        child: TextField(
                          controller: _text,
                          minLines: 1,
                          maxLines: 4,
                          textInputAction: TextInputAction.newline,
                          decoration: const InputDecoration(
                            hintText: 'Escreva sua mensagem',
                            contentPadding: EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 11,
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(width: 8),
                      FilledButton(
                        onPressed: _sending ? null : _send,
                        style: FilledButton.styleFrom(
                          minimumSize: const Size(0, 46),
                          padding: const EdgeInsets.symmetric(horizontal: 12),
                        ),
                        child: const Text('Enviar'),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ],
    ),
  );
}
