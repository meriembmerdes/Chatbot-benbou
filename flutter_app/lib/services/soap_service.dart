
import 'package:firebase_auth/firebase_auth.dart';
import 'package:http/http.dart' as http;
import 'package:xml/xml.dart';

class SoapService {
  static const String baseUrl = 'http://10.0.2.2:8081';

  static const String namespace = 'http://chatbot.com/soap';

  Future<List<Map<String, dynamic>>> getConversationHistory(
    int conversationId,
  ) async {
    final user = FirebaseAuth.instance.currentUser;

    if (user == null) {
      throw Exception('Utilisateur non connecté.');
    }

    final token = await user.getIdToken();

    if (token == null || token.isEmpty) {
      throw Exception('Impossible de récupérer le token Firebase.');
    }

    final envelope = '''
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:chat="$namespace">
    <soapenv:Header/>
    <soapenv:Body>
        <chat:ConversationHistoryRequest>
            <chat:firebaseIdToken>${_escapeXml(token)}</chat:firebaseIdToken>
            <chat:conversationId>$conversationId</chat:conversationId>
        </chat:ConversationHistoryRequest>
    </soapenv:Body>
</soapenv:Envelope>
''';

    final response = await http.post(
      Uri.parse('$baseUrl/ws'),
      headers: {
        'Content-Type': 'text/xml; charset=utf-8',
        'Accept': 'text/xml',
      },
      body: envelope,
    ).timeout(const Duration(seconds: 30));

    final document = XmlDocument.parse(response.body);

    final faultElements = document.descendants
        .whereType<XmlElement>()
        .where((element) => element.name.local == 'Fault')
        .toList();

    if (faultElements.isNotEmpty) {
      final fault = faultElements.first;

      final faultTexts = fault.descendants
          .whereType<XmlElement>()
          .where((element) =>
              element.name.local == 'faultstring' ||
              element.name.local == 'Text')
          .toList();

      final message = faultTexts.isNotEmpty
          ? faultTexts.first.innerText
          : 'Le serveur SOAP a retourné une erreur.';

      throw Exception(message);
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw Exception('Erreur SOAP : HTTP ${response.statusCode}');
    }

    final messageElements = document.descendants
        .whereType<XmlElement>()
        .where((element) => element.name.local == 'messages');

    return messageElements.map((element) {
      String readValue(String name) {
        final elements = element.children
            .whereType<XmlElement>()
            .where((child) => child.name.local == name)
            .toList();

        return elements.isNotEmpty ? elements.first.innerText : '';
      }

      return {
        'id': int.tryParse(readValue('id')),
        'role': readValue('role'),
        'content': readValue('content'),
        'createdAt': readValue('createdAt'),
      };
    }).toList();
  }

  String _escapeXml(String value) {
    return value
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&apos;');
  }
}
