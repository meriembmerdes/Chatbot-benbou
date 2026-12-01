
import 'dart:convert';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:http/http.dart' as http;

class ApiService {
  // Adresse du backend pour l'émulateur Android.
  static const String baseUrl = 'http://10.0.2.2:8081';

  Future<Map<String, String>> _headers() async {
    final user = FirebaseAuth.instance.currentUser;

    if (user == null) {
      throw Exception('Utilisateur non connecté.');
    }

    final token = await user.getIdToken();

    return {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      'Authorization': 'Bearer $token',
    };
  }

  dynamic _decodeResponse(http.Response response) {
    final body = response.body.isNotEmpty
        ? jsonDecode(response.body)
        : null;

    if (response.statusCode >= 200 &&
        response.statusCode < 300) {
      return body;
    }

    if (response.statusCode == 401) {
      throw Exception('Session expirée. Reconnectez-vous.');
    }

    if (body is Map && body['error'] != null) {
      throw Exception(body['error'].toString());
    }

    throw Exception(
      'Erreur serveur : ${response.statusCode}',
    );
  }

  Future<dynamic> get(String path) async {
    final response = await http.get(
      Uri.parse('$baseUrl$path'),
      headers: await _headers(),
    ).timeout(const Duration(seconds: 30));

    return _decodeResponse(response);
  }

  Future<dynamic> post(
    String path,
    Map<String, dynamic> data,
  ) async {
    final response = await http.post(
      Uri.parse('$baseUrl$path'),
      headers: await _headers(),
      body: jsonEncode(data),
    ).timeout(const Duration(seconds: 90));

    return _decodeResponse(response);
  }

  Future<dynamic> delete(String path) async {
    final response = await http.delete(
      Uri.parse('$baseUrl$path'),
      headers: await _headers(),
    ).timeout(const Duration(seconds: 30));

    return _decodeResponse(response);
  }
}
