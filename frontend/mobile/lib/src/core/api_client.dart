import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';

import 'models.dart';

class ApiException implements Exception {
  const ApiException(this.message, [this.status = 0]);
  final String message;
  final int status;
  @override
  String toString() => message;
}

class ApiClient {
  ApiClient({http.Client? client}) : _client = client ?? http.Client();
  static const _sessionKey = 'conecte-se-session';
  static const baseUrl = String.fromEnvironment(
    'API_URL',
    defaultValue: 'http://192.168.10.212:8080/api/v1',
  );
  final http.Client _client;
  Session? session;
  Future<Session>? _refreshInFlight;

  Uri _uri(String path) => Uri.parse('$baseUrl$path');

  Future<Session?> restoreSession() async {
    final raw = (await SharedPreferences.getInstance()).getString(_sessionKey);
    if (raw == null) return null;
    try {
      session = Session.fromJson(jsonDecode(raw) as Json);
      return session;
    } catch (_) {
      await clearSession();
      return null;
    }
  }

  Future<void> saveSession(Session next) async {
    session = next;
    await (await SharedPreferences.getInstance()).setString(
      _sessionKey,
      jsonEncode(next.toJson()),
    );
  }

  Future<void> clearSession() async {
    session = null;
    await (await SharedPreferences.getInstance()).remove(_sessionKey);
  }

  Future<dynamic> get(String path) => _request('GET', path);
  Future<dynamic> post(String path, [Object? body]) =>
      _request('POST', path, body);
  Future<dynamic> put(String path, [Object? body]) =>
      _request('PUT', path, body);
  Future<dynamic> patch(String path, [Object? body]) =>
      _request('PATCH', path, body);
  Future<dynamic> delete(String path) => _request('DELETE', path);

  Future<dynamic> _request(
    String method,
    String path, [
    Object? body,
    bool retry = true,
  ]) async {
    try {
      final request = http.Request(method, _uri(path));
      request.headers.addAll({
        'Accept': 'application/json',
        if (body != null) 'Content-Type': 'application/json',
        if (session != null) 'Authorization': 'Bearer ${session!.accessToken}',
      });
      if (body != null) request.body = jsonEncode(body);
      final streamed = await _client
          .send(request)
          .timeout(const Duration(seconds: 20));
      final response = await http.Response.fromStream(streamed);
      if (response.statusCode == 401 &&
          retry &&
          session != null &&
          !path.startsWith('/auth/')) {
        await _refresh();
        return await _request(method, path, body, false);
      }
      final decoded = response.body.isEmpty
          ? null
          : jsonDecode(utf8.decode(response.bodyBytes));
      if (response.statusCode < 200 || response.statusCode >= 300) {
        throw ApiException(
          decoded is Json && decoded['message'] != null
              ? decoded['message'].toString()
              : 'Não foi possível concluir. Tente novamente.',
          response.statusCode,
        );
      }
      return decoded;
    } on ApiException {
      rethrow;
    } catch (_) {
      throw const ApiException(
        'Não foi possível conectar à API. Verifique sua conexão e o servidor.',
      );
    }
  }

  Future<Session> _refresh() {
    return _refreshInFlight ??= (() async {
      try {
        final response = await _client.post(
          _uri('/auth/refresh'),
          headers: {'Content-Type': 'application/json'},
          body: jsonEncode({'refreshToken': session!.refreshToken}),
        );
        if (response.statusCode < 200 || response.statusCode >= 300) {
          throw const ApiException('Sua sessão expirou. Entre novamente.', 401);
        }
        final next = Session.fromJson(
          jsonDecode(utf8.decode(response.bodyBytes)) as Json,
        );
        await saveSession(next);
        return next;
      } catch (_) {
        await clearSession();
        throw const ApiException('Sua sessão expirou. Entre novamente.', 401);
      } finally {
        _refreshInFlight = null;
      }
    })();
  }
}
