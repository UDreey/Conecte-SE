import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../core/app_controller.dart';
import '../core/models.dart';
import '../theme.dart';
import '../widgets/common.dart';
import 'public_profile_screen.dart';

class DiscoverScreen extends StatefulWidget {
  const DiscoverScreen({super.key, required this.controller});
  final AppController controller;
  @override
  State<DiscoverScreen> createState() => _DiscoverScreenState();
}

class _DiscoverScreenState extends State<DiscoverScreen> {
  final _search = TextEditingController();
  List<UserCardModel> _people = const [];
  bool _loading = true;
  String? _error;
  Timer? _debounce;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _search.dispose();
    _debounce?.cancel();
    super.dispose();
  }

  Future<void> _load([String query = '']) async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final path = query.trim().isEmpty
          ? '/recommendations?page=0&size=50'
          : '/users?q=${Uri.encodeQueryComponent(query.trim())}&page=0&size=50';
      final data = await widget.controller.api.get(path) as Json;
      if (mounted)
        setState(
          () => _people = modelList(data['content'], UserCardModel.fromJson),
        );
    } catch (error) {
      if (mounted) setState(() => _error = readableError(error));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  void _onSearch(String value) {
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 450), () => _load(value));
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
    onRefresh: () => _load(_search.text),
    child: ListView(
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
      children: [
        const PageIntro(
          'Descubra novas conexões',
          'Pessoas para conhecer',
          'Encontre profissionais pela experiência, área ou habilidade que você procura.',
        ),
        const SizedBox(height: 20),
        SearchBar(
          controller: _search,
          hintText: 'Ex.: artesanato, tecnologia, finanças...',
          leading: const Icon(Icons.search),
          trailing: [
            if (_search.text.isNotEmpty)
              IconButton(
                onPressed: () {
                  _search.clear();
                  _load();
                },
                icon: const Icon(Icons.close),
              ),
          ],
          onChanged: (value) {
            setState(() {});
            _onSearch(value);
          },
        ),
        const SizedBox(height: 12),
        Container(
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: brandMint,
            borderRadius: BorderRadius.circular(16),
          ),
          child: const Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Icon(Icons.auto_awesome, color: brandGreen),
              SizedBox(width: 10),
              Expanded(
                child: Text(
                  'Busca inteligente: escreva com suas palavras o tipo de ajuda que deseja encontrar.',
                  style: TextStyle(color: brandInk, height: 1.35),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 20),
        if (_error != null) ErrorNotice(_error!),
        if (_loading)
          const Padding(
            padding: EdgeInsets.all(48),
            child: Center(child: CircularProgressIndicator()),
          )
        else if (_people.isEmpty)
          const EmptyState(
            icon: Icons.person_search,
            title: 'Nenhuma pessoa encontrada',
            detail: 'Experimente buscar por outra habilidade, área ou nome.',
          )
        else
          ..._people.map(
            (person) => Padding(
              padding: const EdgeInsets.only(bottom: 12),
              child: _PersonCard(
                person: person,
                onTap: () => Navigator.push(
                  context,
                  MaterialPageRoute(
                    builder: (_) => PublicProfileScreen(
                      controller: widget.controller,
                      userId: person.id,
                    ),
                  ),
                ),
              ),
            ),
          ),
      ],
    ),
  );
}

class _PersonCard extends StatelessWidget {
  const _PersonCard({required this.person, required this.onTap});
  final UserCardModel person;
  final VoidCallback onTap;
  @override
  Widget build(BuildContext context) => Card(
    child: InkWell(
      borderRadius: BorderRadius.circular(20),
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                PersonAvatar(person.displayName),
                const SizedBox(width: 13),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        person.displayName,
                        style: const TextStyle(
                          fontSize: 18,
                          color: brandInk,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                      if (person.headline != null)
                        Text(
                          person.headline!,
                          style: const TextStyle(
                            color: Color(0xFF536761),
                            height: 1.3,
                          ),
                        ),
                      if (person.city != null)
                        Padding(
                          padding: const EdgeInsets.only(top: 5),
                          child: Row(
                            children: [
                              const Icon(
                                Icons.location_on_outlined,
                                size: 16,
                                color: brandGreen,
                              ),
                              const SizedBox(width: 3),
                              Expanded(
                                child: Text(
                                  person.city!,
                                  style: const TextStyle(fontSize: 13),
                                ),
                              ),
                            ],
                          ),
                        ),
                    ],
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 9,
                    vertical: 6,
                  ),
                  decoration: BoxDecoration(
                    color: brandMint,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Text(
                    '${person.compatibility}%',
                    style: const TextStyle(
                      color: brandGreen,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                ),
              ],
            ),
            if (person.miniBio != null) ...[
              const SizedBox(height: 12),
              Text(
                person.miniBio!,
                maxLines: 3,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(height: 1.4),
              ),
            ],
            if (person.featuredSkills.isNotEmpty) ...[
              const SizedBox(height: 12),
              Wrap(
                spacing: 6,
                runSpacing: 6,
                children: person.featuredSkills
                    .take(4)
                    .map(
                      (item) => Chip(
                        label: Text(item),
                        visualDensity: VisualDensity.compact,
                      ),
                    )
                    .toList(),
              ),
            ],
            const SizedBox(height: 10),
            const Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                Text(
                  'Ver perfil',
                  style: TextStyle(
                    color: brandGreen,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                SizedBox(width: 4),
                Icon(Icons.arrow_forward, size: 18, color: brandGreen),
              ],
            ),
          ],
        ),
      ),
    ),
  );
}
