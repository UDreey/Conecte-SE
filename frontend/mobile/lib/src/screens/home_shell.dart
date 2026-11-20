import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';
import 'connections_screen.dart';
import 'discover_screen.dart';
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
    ];
    if (_index >= screens.length) _index = screens.length - 1;
    return Scaffold(
      appBar: AppBar(
        title: const Brand(compact: true),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 16),
            child: PersonAvatar(widget.controller.me!.displayName, radius: 18),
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
