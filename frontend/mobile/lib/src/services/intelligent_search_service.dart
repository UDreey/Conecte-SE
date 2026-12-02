import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

import '../core/api_client.dart';
import '../core/models.dart';

class IntelligentSearchResult {
  const IntelligentSearchResult({
    required this.id,
    required this.query,
    required this.answer,
    required this.matches,
    required this.createdAt,
  });

  final String id;
  final String query;
  final String answer;
  final List<UserCardModel> matches;
  final DateTime createdAt;

  factory IntelligentSearchResult.fromJson(Json json) =>
      IntelligentSearchResult(
        id: json['id'] as String,
        query: json['query'] as String,
        answer: json['answer'] as String,
        matches: modelList(json['matches'], UserCardModel.fromJson),
        createdAt: DateTime.parse(json['createdAt'] as String),
      );

  Json toJson() => {
    'id': id,
    'query': query,
    'answer': answer,
    'matches': matches.map((item) => item.toJson()).toList(),
    'createdAt': createdAt.toIso8601String(),
  };
}

class IntelligentSearchService {
  IntelligentSearchService(this.api);
  final ApiClient api;

  static const _ignored = {
    'quero',
    'encontrar',
    'alguem',
    'ajude',
    'ajudar',
    'preciso',
    'pessoa',
    'pessoas',
    'profissional',
    'profissionais',
    'para',
    'com',
    'uma',
    'sobre',
    'tenha',
    'possa',
    'fazer',
    'gostaria',
    'servico',
  };

  Future<IntelligentSearchResult> search(String query) async {
    final terms = _termsFrom(query);
    final requests = <Future<dynamic>>[
      api.get('/recommendations?page=0&size=100'),
      for (final term in terms.take(4))
        api.get('/users?q=${Uri.encodeQueryComponent(term)}&page=0&size=100'),
    ];
    final pages = await Future.wait(requests);
    final candidates = <String, UserCardModel>{};
    for (final value in pages) {
      final page = value as Json;
      for (final person in modelList(page['content'], UserCardModel.fromJson)) {
        candidates[person.id] = person;
      }
    }

    int score(UserCardModel person) {
      final searchable = _normalize(
        [
          person.displayName,
          person.headline,
          person.miniBio,
          person.city,
          ...person.featuredSkills,
        ].whereType<String>().join(' '),
      );
      return terms.where(searchable.contains).length;
    }

    final ranked =
        candidates.values
            .where((person) => terms.isEmpty || score(person) > 0)
            .toList()
          ..sort((a, b) {
            final byTerm = score(b).compareTo(score(a));
            return byTerm != 0
                ? byTerm
                : b.compatibility.compareTo(a.compatibility);
          });
    final matches = ranked.take(3).toList();
    var answer = matches.isEmpty
        ? 'Ainda não encontrei um profissional para esse pedido. Tente mencionar uma habilidade, área ou nome específico.'
        : 'Encontrei ${matches.length} ${matches.length == 1 ? 'profissional que pode' : 'profissionais que podem'} ajudar. Veja os perfis e escolha com quem deseja se conectar.';

    if (matches.isNotEmpty) {
      try {
        final explanation = await api.get(
          '/ai/compatibility-explanation/${matches.first.id}',
        ) as Json;
        final text = explanation['explanation']?.toString().trim() ?? '';
        if (text.isNotEmpty) {
          answer =
              '$answer\n\nPor que ${matches.first.displayName} combina com você: $text';
        }
      } catch (_) {
        // A busca permanece disponível quando o provedor de IA está offline.
      }
    }

    final now = DateTime.now();
    return IntelligentSearchResult(
      id: '${now.microsecondsSinceEpoch}',
      query: query,
      answer: answer,
      matches: matches,
      createdAt: now,
    );
  }

  Future<List<String>> connectionSuggestions(String userId) async {
    try {
      final value = await api.post('/ai/connection-message-suggestion', {
        'targetUserId': userId,
      }) as Json;
      return stringList(value['suggestions']);
    } catch (_) {
      return const [];
    }
  }

  Future<List<IntelligentSearchResult>> loadHistory(String userId) async {
    final raw = (await SharedPreferences.getInstance()).getString(
      _storageKey(userId),
    );
    if (raw == null) return const [];
    try {
      final values = jsonDecode(raw) as List<dynamic>;
      return values
          .map((item) => IntelligentSearchResult.fromJson(item as Json))
          .take(20)
          .toList();
    } catch (_) {
      return const [];
    }
  }

  Future<void> saveHistory(
    String userId,
    List<IntelligentSearchResult> values,
  ) async {
    final limited = values.take(20).map((item) => item.toJson()).toList();
    await (await SharedPreferences.getInstance()).setString(
      _storageKey(userId),
      jsonEncode(limited),
    );
  }

  String _storageKey(String userId) => 'conecte-se-ai-search:$userId';

  static List<String> _termsFrom(String query) =>
      _normalize(query)
          .split(RegExp(r'[^a-z0-9]+'))
          .where((word) => word.length >= 4 && !_ignored.contains(word))
          .toSet()
          .take(6)
          .toList();

  static String _normalize(String value) => value
      .toLowerCase()
      .replaceAll(RegExp('[áàãâä]'), 'a')
      .replaceAll(RegExp('[éèêë]'), 'e')
      .replaceAll(RegExp('[íìîï]'), 'i')
      .replaceAll(RegExp('[óòõôö]'), 'o')
      .replaceAll(RegExp('[úùûü]'), 'u')
      .replaceAll('ç', 'c');
}
