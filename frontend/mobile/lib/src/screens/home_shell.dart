import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';
import 'connections_screen.dart';
import 'discover_screen.dart';
import 'intelligent_search_screen.dart';
import 'messages_screen.dart';
import 'profile_screen.dart';

class HomeShell extends StatefulWidget {
  const HomeShell({super.key, required this.controller});
  final AppController controller;
  @override
  State<HomeShell> createState() => _HomeShellState();
}

enum _Section {
  home('Início', Icons.home_outlined, Icons.home),
  people('Pessoas', Icons.people_outline, Icons.people),
  connections('Conexões', Icons.link, Icons.link),
  messages('Mensagens', Icons.chat_bubble_outline, Icons.chat_bubble),
  ai('IA', Icons.auto_awesome_outlined, Icons.auto_awesome);

  const _Section(this.label, this.icon, this.selectedIcon);
  final String label;
  final IconData icon;
  final IconData selectedIcon;
}

class _HomeShellState extends State<HomeShell> {
  _Section _section = _Section.home;
  ConversationModel? _conversation;
  bool _showProfile = false;

  void _select(_Section section) {
    FocusManager.instance.primaryFocus?.unfocus();
    setState(() {
      if (section != _Section.messages) _conversation = null;
      _showProfile = false;
      _section = section;
    });
  }

  void _closeDetail() {
    FocusManager.instance.primaryFocus?.unfocus();
    setState(() {
      if (_showProfile) {
        _showProfile = false;
      } else {
        _conversation = null;
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final me = widget.controller.me!;
    final client = me.role == UserRole.cliente;
    final sections = [
      _Section.home,
      if (client) _Section.people,
      _Section.connections,
      _Section.messages,
      if (client) _Section.ai,
    ];
    final active = sections.indexOf(_section);
    final conversation = _conversation;
    final screens = <Widget>[
      _HomeOverview(
        name: me.displayName,
        client: client,
        onExplore: () =>
            _select(client ? _Section.people : _Section.connections),
        onMessages: () => _select(_Section.messages),
      ),
      if (client) DiscoverScreen(controller: widget.controller),
      ConnectionsScreen(
        controller: widget.controller,
        active: _section == _Section.connections && !_showProfile,
      ),
      MessagesScreen(
        controller: widget.controller,
        active: _section == _Section.messages && !_showProfile,
        conversation: conversation,
        onOpenConversation: (item) => setState(() => _conversation = item),
        onCloseConversation: _closeDetail,
      ),
      if (client) IntelligentSearchScreen(controller: widget.controller),
      ProfileScreen(controller: widget.controller),
    ];
    final title = _showProfile
        ? 'Meu perfil'
        : conversation != null
        ? 'Conversa'
        : _section == _Section.ai
        ? 'Busca inteligente'
        : _section.label;
    final inDetail = _showProfile || conversation != null;
    return PopScope(
      canPop: !inDetail,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop && inDetail) _closeDetail();
      },
      child: Scaffold(
        appBar: AppBar(
          backgroundColor: appSurface,
          surfaceTintColor: Colors.transparent,
          shape: const Border(bottom: BorderSide(color: appSeparator)),
          title: Row(
            children: [
              const Expanded(child: Brand(compact: true)),
              Flexible(
                child: Text(
                  title,
                  textAlign: TextAlign.end,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontSize: 12, color: appSecondaryText),
                ),
              ),
            ],
          ),
          actions: [
            IconButton(
              tooltip: _showProfile ? 'Voltar à seção' : 'Meu perfil',
              onPressed: _showProfile
                  ? _closeDetail
                  : () => setState(() => _showProfile = true),
              icon: Icon(
                _showProfile ? Icons.close : Icons.account_circle_outlined,
              ),
            ),
          ],
        ),
        body: IndexedStack(
          index: _showProfile ? screens.length - 1 : active,
          children: screens,
        ),
        bottomNavigationBar: DecoratedBox(
          decoration: const BoxDecoration(
            border: Border(top: BorderSide(color: appSeparator)),
          ),
          child: Padding(
            padding: const EdgeInsets.only(top: 1),
            child: NavigationBarTheme(
              data: NavigationBarTheme.of(context).copyWith(
                iconTheme: WidgetStateProperty.resolveWith(
                  (states) => IconThemeData(
                    size: 22,
                    color: states.contains(WidgetState.selected)
                        ? appAccentStrong
                        : appSecondaryText,
                  ),
                ),
                labelTextStyle: WidgetStateProperty.resolveWith(
                  (states) => TextStyle(
                    fontSize: 11,
                    color: states.contains(WidgetState.selected)
                        ? appAccentStrong
                        : appSecondaryText,
                  ),
                ),
              ),
              child: NavigationBar(
                height: 64,
                selectedIndex: active,
                onDestinationSelected: (value) => _select(sections[value]),
                destinations: [
                  for (final section in sections)
                    NavigationDestination(
                      icon: Icon(section.icon),
                      selectedIcon: Icon(section.selectedIcon),
                      label: section.label,
                    ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _HomeOverview extends StatelessWidget {
  const _HomeOverview({
    required this.name,
    required this.client,
    required this.onExplore,
    required this.onMessages,
  });
  final String name;
  final bool client;
  final VoidCallback onExplore;
  final VoidCallback onMessages;

  @override
  Widget build(BuildContext context) => ListView(
    padding: const EdgeInsets.fromLTRB(18, 18, 18, 28),
    children: [
      SectionIntro(
        'Olá, ${name.trim().split(RegExp(r'\s+')).first}!',
        'Aprenda, compartilhe e crie novas conexões.',
      ),
      const SizedBox(height: 16),
      Card(
        color: appAccentSoft,
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const ListTile(
                contentPadding: EdgeInsets.zero,
                leading: Icon(Icons.check_circle_outline, color: appSuccess),
                title: Text('Seu perfil está pronto'),
              ),
              const Text(
                'Veja quem faz parte da comunidade e continue ampliando sua rede.',
              ),
              const SizedBox(height: 14),
              FilledButton(
                onPressed: onExplore,
                child: Text(client ? 'Explorar pessoas' : 'Ver conexões'),
              ),
            ],
          ),
        ),
      ),
      const SizedBox(height: 20),
      Text('Sua rede', style: Theme.of(context).textTheme.titleLarge),
      const SizedBox(height: 10),
      Card(
        child: ListTile(
          leading: const Icon(
            Icons.chat_bubble_outline,
            color: appAccentStrong,
          ),
          title: const Text('Suas conversas'),
          subtitle: const Text('Veja as mensagens das suas conexões.'),
          trailing: const Icon(Icons.chevron_right),
          onTap: onMessages,
        ),
      ),
    ],
  );
}
