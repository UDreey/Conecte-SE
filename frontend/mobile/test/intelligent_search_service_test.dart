import 'package:conecte_se_mobile/src/core/api_client.dart';
import 'package:conecte_se_mobile/src/core/models.dart';
import 'package:conecte_se_mobile/src/services/intelligent_search_service.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test(
    'busca por linguagem natural ranqueia e explica profissionais',
    () async {
      final api = _SearchApi();
      final result = await IntelligentSearchService(api)
          .search('Quero encontrar alguém que me ajude com jardinagem');

      expect(result.matches, hasLength(1));
      expect(result.matches.first.displayName, 'Ana Ribeiro');
      expect(result.answer, contains('Encontrei 1 profissional'));
      expect(result.answer, contains('interesse em jardinagem'));
      expect(
        api.paths,
        contains('/ai/compatibility-explanation/profissional-1'),
      );
    },
  );

  test('carrega sugestões de mensagem da IA', () async {
    final suggestions = await IntelligentSearchService(_SearchApi())
        .connectionSuggestions('profissional-1');

    expect(
      suggestions,
      contains('Olá, gostaria de conversar sobre jardinagem.'),
    );
  });
}

class _SearchApi extends ApiClient {
  final List<String> paths = [];

  @override
  Future<dynamic> get(String path) async {
    paths.add(path);
    if (path.startsWith('/ai/compatibility-explanation/')) {
      return <String, dynamic>{
        'compatibility': 92,
        'commonInterests': ['Jardinagem'],
        'explanation': 'Vocês compartilham interesse em jardinagem.',
      };
    }
    final people =
        path.contains('jardinagem') || path.startsWith('/recommendations')
        ? [
            <String, dynamic>{
              'id': 'profissional-1',
              'displayName': 'Ana Ribeiro',
              'headline': 'Especialista em jardins',
              'city': 'Aracaju',
              'miniBio': 'Cultivo hortas e jardins.',
              'compatibility': 92,
              'featuredSkills': ['Jardinagem'],
              'favorited': false,
            },
          ]
        : <Json>[];
    return <String, dynamic>{
      'content': people,
      'totalElements': people.length,
      'page': 0,
      'size': 100,
    };
  }

  @override
  Future<dynamic> post(String path, [Object? body]) async => <String, dynamic>{
    'suggestions': ['Olá, gostaria de conversar sobre jardinagem.'],
  };
}
