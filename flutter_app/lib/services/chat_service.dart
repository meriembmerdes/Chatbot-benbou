
import 'api_service.dart';
import 'soap_service.dart';

class ChatService {
  final ApiService _api = ApiService();
  final SoapService _soap = SoapService();

  Future<Map<String, dynamic>> sendMessage({
    required String message,
    int? conversationId,
  }) async {
    final data = await _api.post('/api/chat', {
      'message': message,
      if (conversationId != null)
        'conversationId': conversationId,
    });

    return Map<String, dynamic>.from(data);
  }

  Future<List<Map<String, dynamic>>> getConversations() async {
    final data = await _api.get('/api/conversations');

    if (data is! List) {
      return [];
    }

    return data
        .map((item) => Map<String, dynamic>.from(item))
        .toList();
  }

  Future<void> deleteConversation(int id) async {
    await _api.delete('/api/conversations/$id');
  }

  // SOAP : récupération de l'historique
  Future<List<Map<String, dynamic>>> getMessages(
    int conversationId,
  ) async {
    return await _soap.getConversationHistory(conversationId);
  }
}
