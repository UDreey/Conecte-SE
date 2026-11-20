import 'package:flutter/foundation.dart';

import 'api_client.dart';
import 'models.dart';

class AppController extends ChangeNotifier {
  AppController(this.api);
  final ApiClient api;
  Session? session;
  Me? me;
  bool loading = true;

  Future<void> bootstrap() async {
    session = await api.restoreSession();
    if (session != null) {
      try {
        await reloadMe();
      } catch (_) {
        await api.clearSession();
        session = null;
      }
    }
    loading = false;
    notifyListeners();
  }

  Future<void> login(String email, String password) async {
    final data = await api.post('/auth/login', {
      'email': email.trim(),
      'password': password,
    }) as Json;
    await api.saveSession(Session.fromJson(data));
    session = api.session;
    await reloadMe();
  }

  Future<void> register({
    required String fullName,
    required String email,
    required String password,
    required UserRole role,
  }) async {
    final data = await api.post('/auth/register', {
      'fullName': fullName.trim(),
      'email': email.trim(),
      'password': password,
      'passwordConfirmation': password,
      'termsAccepted': true,
      'termsVersion': '2026-01',
      'role': role.apiValue,
    }) as Json;
    await api.saveSession(Session.fromJson(data));
    session = api.session;
    await reloadMe();
  }

  Future<void> reloadMe() async {
    me = Me.fromJson(await api.get('/me') as Json);
    notifyListeners();
  }

  Future<void> logout() async {
    final token = session?.refreshToken;
    try {
      if (token != null)
        await api.post('/auth/logout', {'refreshToken': token});
    } finally {
      await api.clearSession();
      session = null;
      me = null;
      notifyListeners();
    }
  }
}
