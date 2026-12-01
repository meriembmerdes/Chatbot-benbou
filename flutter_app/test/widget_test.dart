
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_app/main.dart';

void main() {
  testWidgets('Affichage de la page de connexion', (WidgetTester tester) async {
    await tester.pumpWidget(const ChatbotApp());

    expect(find.text('Bienvenue !'), findsOneWidget);
    expect(find.text('Adresse e-mail'), findsOneWidget);
    expect(find.text('Mot de passe'), findsOneWidget);
    expect(find.text('Se connecter'), findsOneWidget);
    expect(find.text('S’inscrire'), findsOneWidget);
  });

  testWidgets('Navigation vers la page inscription', (WidgetTester tester) async {
    await tester.pumpWidget(const ChatbotApp());

    await tester.tap(find.text('S’inscrire'));
    await tester.pumpAndSettle();

    expect(find.text('Rejoignez-nous'), findsOneWidget);
    expect(find.text('Créer mon compte'), findsOneWidget);
  });
}
