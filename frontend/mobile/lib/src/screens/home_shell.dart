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

class _HomeShellState extends State<HomeShell> {
  int _index = 0;
  @override
  Widget build(BuildContext context) {
    final client = widget.controller.me!.role == UserRole.cliente;
    final screens = <Widget>[
      if (client) DiscoverScreen(controller: widget.controller),
      ConnectionsScreen(controller: widget.controller),
      MessagesScreen(controller: widget.controller),
      ProfileScreen(controller: widget.controller),
      if (client) IntelligentSearchScreen(controller: widget.controller),
    ];
    final destinations = <NavigationDestination>[
      if (client)
        const NavigationDestination(
          icon: Icon(Icons.people_outline),
          selectedIcon: Icon(Icons.people),
          label: 'Pessoas',
        ),
      const NavigationDestination(
        icon: Icon(Icons.handshake_outlined),
        selectedIcon: Icon(Icons.handshake),
        label: 'Conexões',
      ),
      const NavigationDestination(
        icon: Icon(Icons.chat_bubble_outline),
        selectedIcon: Icon(Icons.chat_bubble),
        label: 'Mensagens',
      ),
      const NavigationDestination(
        icon: Icon(Icons.person_outline),
        selectedIcon: Icon(Icons.person),
        label: 'Perfil',
      ),
      if (client)
        const NavigationDestination(
          icon: Icon(Icons.chat_outlined),
          selectedIcon: Icon(Icons.chat),
          label: 'IA',
        ),
    ];
    if (_index >= screens.length) _index = screens.length - 1;
    final aiIndex = client ? screens.length - 1 : -1;
    final showingAi = _index == aiIndex;
    return Scaffold(
      appBar: AppBar(
        title: showingAi
            ? const Row(
                children: [
                  Brand(compact: true),
                  SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      'Busca inteligente',
                      textAlign: TextAlign.end,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(fontSize: 12, color: appSecondaryText),
                    ),
                  ),
                ],
              )
            : const Brand(compact: true),
        actions: [
          if (!showingAi)
            Padding(
              padding: const EdgeInsets.only(right: 16),
              child: PersonAvatar(
                widget.controller.me!.displayName,
                radius: 18,
              ),
            ),
        ],
      ),
      body: IndexedStack(index: _index, children: screens),
      bottomNavigationBar: NavigationBar(
        backgroundColor: Colors.white,
        indicatorColor: brandMint,
        selectedIndex: _index,
        onDestinationSelected: (value) => setState(() => _index = value),
        destinations: destinations,
      ),
    );
  }
}
