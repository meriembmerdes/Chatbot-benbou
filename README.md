# Chatbot Intelligent – Flutter & SOA
# DSI 31 : Meriem Ben Merdes et Meriem Bouchiba
## 1. Présentation du projet

Ce projet consiste à développer une application mobile de chatbot intelligent permettant aux utilisateurs de communiquer avec une intelligence artificielle.

L'application permet de :
- Créer un compte et se connecter.
- Discuter avec un chatbot intelligent.
- Créer plusieurs conversations.
- Consulter l'historique des conversations.
- Supprimer des conversations.
- Sauvegarder les messages dans une base de données.

Le projet utilise une architecture client-serveur basée sur Flutter et Spring Boot, avec une communication REST et SOAP.

## 2. Technologies utilisées

### Frontend
- Flutter
- Dart
- Firebase Authentication

### Backend
- Java 17
- Spring Boot
- Spring Web Services (SOAP)
- REST API
- Maven
- Hibernate / JPA

### Base de données
- MySQL

### Intelligence artificielle
- Google Gemini API

### Outils
- Android Studio
- Visual Studio Code
- Git / GitHub

## 3. Architecture du projet

Le projet est organisé en deux parties principales :

```text
chatbot/
│
├── flutter_app/
│   └── Application mobile Flutter
│
└── chatbot-backend/
    └── Backend Spring Boot
```

### Architecture Flutter

L'application mobile utilise une architecture en couches :

- **Presentation :** affichage des écrans et interaction avec l'utilisateur.
- **Services :** gestion des appels API et de l'authentification.
- **Data :** gestion des données reçues et envoyées.

### Architecture Backend

Le backend utilise une architecture multicouche :

- **Controller / Endpoint :** réception des requêtes REST et SOAP.
- **Service :** traitement de la logique métier.
- **Repository :** communication avec la base de données.
- **Entity :** représentation des données.

### Communication

Flutter joue le rôle du client et Spring Boot celui du serveur.

- REST : échange des données au format JSON.
- SOAP : échange des données au format XML.
- MySQL : stockage des utilisateurs, conversations et messages.

## 4. Fonctionnalités principales

### Authentification
- Inscription avec Firebase.
- Connexion avec Firebase.
- Vérification du token Firebase côté backend.

### Gestion des conversations
- Création de conversations.
- Envoi de messages au chatbot.
- Sauvegarde des messages.
- Consultation de l'historique.
- Suppression des conversations.

### Intelligence artificielle
- Intégration de l'API Google Gemini.
- Génération de réponses automatiques.

### Services SOAP
Le backend contient un service SOAP permettant notamment de consulter l'historique des conversations.

## 5. Installation et configuration

### Prérequis

- Java 17
- Flutter SDK
- Android SDK
- MySQL
- Maven (ou Maven Wrapper)

### Configuration de la base de données

Créer une base de données MySQL :

```sql
CREATE DATABASE chatbot_db;
```

Configurer les informations de connexion dans :

`chatbot-backend/src/main/resources/application.properties`

Les informations sensibles doivent être définies dans des variables d'environnement.

### Configuration des variables d'environnement

Définir les variables nécessaires :

```text
DB_PASSWORD=your_database_password
GEMINI_API_KEY=your_gemini_api_key
```

Ne jamais publier les mots de passe ou les clés API sur GitHub.

## 6. Exécution du Backend

Ouvrir un terminal dans le dossier :

```bash
cd chatbot-backend
```

Sous Windows, activer Java 17 si nécessaire, puis lancer :

```bash
.\mvnw.cmd spring-boot:run
```

Le backend sera accessible à l'adresse :

```text
http://localhost:8081
```

## 7. Exécution du Frontend

Ouvrir un deuxième terminal :

```bash
cd flutter_app
```

Installer les dépendances :

```bash
flutter pub get
```

Lancer l'application :

```bash
flutter run
```

Pour un émulateur Android, l'adresse utilisée pour accéder au backend local est :

```text
http://10.0.2.2:8081
```

## 8. API REST

Les principaux endpoints disponibles sont :

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/chat` | Envoyer un message au chatbot |
| GET | `/api/conversations` | Consulter les conversations |
| DELETE | `/api/conversations/{id}` | Supprimer une conversation |

Les endpoints protégés nécessitent un token Firebase dans l'en-tête Authorization.

## 11. Conclusion

Ce projet met en pratique le développement mobile avec Flutter, la création d'un backend avec Spring Boot, l'intégration d'une intelligence artificielle et la communication entre applications à travers les architectures REST et SOAP.


<img width="282" height="631" alt="Capture d&#39;écran 2026-12-01 004453" src="https://github.com/user-attachments/assets/1639ee74-72e1-43e9-a5ef-7feedee2a3bb" />

<img width="275" height="613" alt="Capture d&#39;écran 2026-12-01 004513" src="https://github.com/user-attachments/assets/747086e7-a7fc-4cda-8b63-823767d51c64" />

<img width="280" height="627" alt="Capture d&#39;écran 2026-12-02 210450" src="https://github.com/user-attachments/assets/5991103d-1f87-4441-89cb-00a0e096cf0a" />

<img width="278" height="617" alt="Capture d&#39;écran 2026-12-02 210503" src="https://github.com/user-attachments/assets/f0bd7451-acf0-431f-bfc5-35d36b0c3e79" />


