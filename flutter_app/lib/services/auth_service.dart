
import 'package:firebase_auth/firebase_auth.dart';

class AuthService {
   FirebaseAuth get _auth => FirebaseAuth.instance;

  // Utilisateur actuellement connecté
  User? get currentUser => _auth.currentUser;

  // Écouter les changements de session
  Stream<User?> get authStateChanges => _auth.authStateChanges();

  // Inscription
  Future<UserCredential> register({
    required String name,
    required String email,
    required String password,
  }) async {
    final credential = await _auth.createUserWithEmailAndPassword(
      email: email.trim(),
      password: password,
    );

    await credential.user?.updateDisplayName(name.trim());

    return credential;
  }

  // Connexion
  Future<UserCredential> login({
    required String email,
    required String password,
  }) async {
    return await _auth.signInWithEmailAndPassword(
      email: email.trim(),
      password: password,
    );
  }

  // Récupérer le Firebase ID Token pour Spring Boot
  Future<String?> getIdToken() async {
    return await _auth.currentUser?.getIdToken();
  }

  // Déconnexion
  Future<void> logout() async {
    await _auth.signOut();
  }
}
