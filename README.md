# VenteFacile 📱

Une application Android de gestion des ventes développée en Java avec Firebase Realtime Database.

## 📋 Description

VenteFacile est une application mobile intuitive permettant aux commerçants de gérer leurs ventes, clients, produits et historique de transactions. L'application offre une interface moderne et une synchronisation en temps réel grâce à Firebase.

## ✨ Fonctionnalités

### 🔐 Authentification
- **Inscription** : Création de compte utilisateur
- **Connexion** : Authentification sécurisée
- **Déconnexion** : Gestion de session utilisateur

### 🏠 Accueil
- Affichage du nom de l'utilisateur connecté
- Navigation rapide vers tous les modules
- Interface intuitive avec boutons d'accès

### 👥 Gestion des Clients
- **Liste des clients** : Affichage en temps réel
- **Ajout de client** : Dialog personnalisé avec validation
- **Modification** : Édition des informations client
- **Suppression** : Gestion des clients existants
- **Synchronisation Firebase** : Données persistantes

### 📦 Gestion des Produits
- **Liste des produits** : Affichage en temps réel
- **Ajout de produit** : Dialog personnalisé avec validation
- **Synchronisation Firebase** : Stockage sécurisé

### 💰 Gestion des Ventes
- **Nouvelle vente** : Interface d'ajout de transaction
- **Sélection client** : Choix dans la liste des clients
- **Sélection produit** : Choix dans la liste des produits
- **Quantité et prix** : Saisie des détails de vente
- **Calcul automatique** : Total calculé automatiquement
- **Synchronisation Firebase** : Historique des ventes

### 📊 Historique des Ventes
- **Consultation** : Affichage de toutes les ventes
- **Tri chronologique** : Organisation par date
- **Navigation** : Retour à l'accueil

## 🛠️ Technologies Utilisées

- **Langage** : Java
- **Plateforme** : Android
- **Base de données** : Firebase Realtime Database
- **Authentification** : Firebase Authentication
- **Interface** : Material Design
- **Architecture** : MVC (Model-View-Controller)

## 📱 Prérequis

- Android Studio (version récente)
- SDK Android (API 21+)
- Compte Google pour Firebase
- Connexion Internet pour la synchronisation

## 🚀 Installation

### 1. Cloner le projet
```bash
git clone [URL_DU_REPO]
cd VenteFacile
```

### 2. Configuration Firebase
1. Créer un projet Firebase sur [console.firebase.google.com](https://console.firebase.google.com)
2. Ajouter une application Android
3. Télécharger le fichier `google-services.json`
4. Placer le fichier dans `app/` du projet
5. Activer l'authentification et la Realtime Database dans Firebase

### 3. Configuration Gradle
Les dépendances Firebase sont déjà configurées dans `build.gradle` :
```gradle
implementation 'com.google.firebase:firebase-auth:22.3.0'
implementation 'com.google.firebase:firebase-database:20.3.0'
```

### 4. Compilation
```bash
./gradlew build
```

## 📁 Structure du Projet

```
app/
├── src/main/
│   ├── java/com/example/ventefacile/
│   │   ├── LoginActivity.java          # Écran de connexion
│   │   ├── RegisterActivity.java       # Écran d'inscription
│   │   ├── MainActivity.java           # Écran d'accueil
│   │   ├── ClientManagementActivity.java # Gestion des clients
│   │   ├── ProductManagementActivity.java # Gestion des produits
│   │   ├── SaleActivity.java           # Nouvelle vente
│   │   └── SalesHistoryActivity.java   # Historique des ventes
│   └── res/
│       ├── layout/                     # Layouts XML
│       ├── values/                     # Ressources (strings, colors)
│       └── drawable/                   # Images et icônes
├── google-services.json               # Configuration Firebase
└── build.gradle                       # Configuration Gradle
```

## 🔧 Configuration Firebase

### Structure de la base de données
```json
{
  "users": {
    "USER_UID": {
      "clients": {
        "client_id": {
          "nom": "Nom du client",
          "telephone": "Numéro de téléphone"
        }
      },
      "produits": {
        "produit_id": {
          "nom": "Nom du produit",
          "prix": 10.50,
          "description": "Description du produit"
        }
      },
      "ventes": {
        "vente_id": {
          "clientId": "client_id",
          "produitId": "produit_id",
          "quantite": 2,
          "prixUnitaire": 10.50,
          "total": 21.00,
          "date": "2024-01-15"
        }
      }
    }
  }
}
```

### Règles de sécurité (pour le développement)
```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    }
  }
}
```

## 🎯 Utilisation

### Première utilisation
1. **Lancer l'application**
2. **Créer un compte** via l'écran d'inscription
3. **Se connecter** avec les identifiants créés
4. **Commencer à utiliser** les différents modules

### Workflow typique
1. **Ajouter des clients** dans "Gestion des clients"
2. **Ajouter des produits** dans "Gestion des produits"
3. **Effectuer des ventes** dans "Nouvelle vente"
4. **Consulter l'historique** dans "Historique des ventes"

## 🔍 Fonctionnalités Avancées

### Synchronisation en temps réel
- Toutes les données sont synchronisées automatiquement avec Firebase
- Les modifications sont visibles instantanément sur tous les appareils
- Gestion des connexions hors ligne

### Validation des données
- Validation des champs obligatoires
- Vérification des formats (email, téléphone)
- Messages d'erreur explicites

### Interface utilisateur
- Design Material Design
- Dialogs personnalisés pour l'ajout/modification
- Navigation intuitive entre les écrans
- Feedback visuel pour les actions utilisateur

## 🐛 Dépannage

### Problèmes courants

**Erreur de connexion Firebase :**
- Vérifier que `google-services.json` est présent
- Vérifier la configuration du projet Firebase
- Vérifier les règles de sécurité de la base

**Données non synchronisées :**
- Vérifier la connexion Internet
- Vérifier l'authentification utilisateur
- Vérifier les chemins Firebase dans le code

**Erreurs de compilation :**
- Synchroniser le projet Gradle
- Nettoyer et reconstruire le projet
- Vérifier les versions des dépendances

## 🚀 Améliorations Futures

- [ ] Géolocalisation des ventes
- [ ] Génération de factures PDF
- [ ] Statistiques et rapports
- [ ] Mode hors ligne avancé
- [ ] Synchronisation avec d'autres plateformes
- [ ] Notifications push
- [ ] Mode multi-utilisateur
- [ ] Export des données

## 📞 Support

Pour toute question ou problème :
1. Vérifier la section dépannage
2. Consulter la documentation Firebase
3. Créer une issue sur le repository

## 📄 Licence

Ce projet est développé à des fins éducatives et commerciales.

---

**Développé avec ❤️ en Java pour Android**
