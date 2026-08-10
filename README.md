# 🇫🇷 Le Marché Français — Application Android Native (APK & AAB)

[![Build Android APK & AAB](https://github.com/YOUR_USERNAME/LeMarcheFrancais/actions/workflows/build-apk.yml/badge.svg)](https://github.com/YOUR_USERNAME/LeMarcheFrancais/actions)

Application Android officielle native pour la boutique en ligne **Le Marché Français** (https://lemarchefrancais.com/).

---

## 📌 Présentation du Projet

Cette application transforme le site e-commerce Shopify **Le Marché Français** en une véritable application Android native, rapide, sécurisée et fluide.

- **Nom de l'application** : Le Marché Français
- **Application ID / Package** : `com.lemarchefrancais.app`
- **Site web officiel** : [https://lemarchefrancais.com/](https://lemarchefrancais.com/)
- **Version** : `1.0.0` (Code: `1`)
- **Min SDK** : API 24 (Android 7.0+)
- **Target SDK** : API 36 (Android 15+)

---

## ⭐ Fonctionnalités Clés

1. **Intégration Shopify Intégrale & Sécurisée**
   - Synchronisation en temps réel du catalogue, des stocks, des prix et des promotions.
   - Conserves les cookies de session et le panier d'achat sans interruption.
   - Support complet du checkout et des passerelles de paiement 3D Secure / Stripe / PayPal / Crédit.

2. **Détection Automatique de la Langue du Téléphone**
   - Détecte la langue système du smartphone (Français, Hébreu, Anglais).
   - **Support Hébreu & RTL (Right-To-Left)** parfait pour les utilisateurs en Israël.
   - Sélecteur manuelle de langue dans la barre supérieure (Automatique, Français, עברית, English).
   - Repli automatique (fallback) vers le français.

3. **Gestion Intelligente des Liens & WhatsApp**
   - Redirection automatique vers l'application WhatsApp si installée (ou version Web).
   - Prise en charge native des numéros de téléphone (`tel:`), emails (`mailto:`), et SMS.
   - Navigation externe en Chrome Custom Tabs pour préserver la sécurité.

4. **Expérience Utilisateur Soignée**
   - Écran de démarrage (Splash Screen) animé avec le logo officiel.
   - Écran hors-ligne et de gestion des erreurs réseau avec bouton **Réessayer**.
   - Dialogue de confirmation personnalisé à la fermeture de l'application.

---

## 🛠️ Architecture du Projet

```
LeMarcheFrancais/
├── .github/
│   └── workflows/
│       ├── build-apk.yml       # Compilation automatique APK / AAB
│       └── release.yml         # Publication de versions sous GitHub Releases
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── config/AppConfig.kt         # Configuration centralisée
│   │   │   │   ├── utils/
│   │   │   │   │   ├── LocaleHelper.kt         # Gestion des langues & RTL
│   │   │   │   │   ├── NetworkMonitor.kt       # Surveillance réseau
│   │   │   │   │   └── UrlHandler.kt           # Routage des URLs & WhatsApp
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/             # WebView, Splash, Erreurs
│   │   │   │   │   ├── screens/MainScreen.kt   # Écran principal
│   │   │   │   │   └── theme/                  # Couleurs M3 (Bleu Marine, Rouge, Or)
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/
│   │   │   │   ├── drawable/app_logo.jpg       # Logo officiel
│   │   │   │   └── values/strings.xml
│   │   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradlew
├── settings.gradle.kts
└── README.md
```

---

## 🚀 Guide pour Générer l'APK via GitHub Actions (Sans PC puissant)

Vous pouvez compiler l'application et télécharger directement le fichier `.apk` utilisable sur smartphone via **GitHub Actions** en quelques clics :

### Étape 1 : Créer ou importer le dépôt sur GitHub
1. Créez un nouveau dépôt sur [GitHub](https://github.com/).
2. Envoyez l'ensemble du code source dans votre dépôt (`git push origin main`).

### Étape 2 : Lancer la compilation automatique
1. Sur votre dépôt GitHub, cliquez sur l'onglet **Actions**.
2. Sélectionnez le workflow **Build Android APK & AAB - Le Marché Français**.
3. Cliquez sur **Run workflow** -> **Run workflow**.

### Étape 3 : Télécharger l'APK
1. Une fois le build vert (SUCCESS), cliquez sur l'exécution.
2. En bas de la page, dans la section **Artifacts**, téléchargez **LeMarcheFrancais-Android-Builds**.
3. Décompressez le fichier zip : vous y trouverez `LeMarcheFrancais-v1.0.0-release.apk` !

---

## 🔐 Signature de l'APK Release (Optionnel pour Google Play)

Pour signer l'APK ou générer l'AAB pour le Google Play Store :

1. Allez dans les paramètres de votre dépôt GitHub : **Settings** > **Secrets and variables** > **Actions**.
2. Ajoutez les secrets suivants :
   - `KEYSTORE_BASE64` : Le fichier de clé `.jks` encodé en base64 (`base64 -w 0 upload-key.jks`).
   - `KEYSTORE_PASSWORD` : Le mot de passe du fichier keystore.
   - `KEY_ALIAS` : L'alias de votre clé.
   - `KEY_PASSWORD` : Le mot de passe de la clé.

Si ces secrets sont absents, le système génère automatiquement un APK compilé fonctionnel.

---

## 🛠️ Compilation en Ligne de Commande

Si vous utilisez Android Studio ou un terminal local :

- **Compiler l'APK Debug** :
  ```bash
  ./gradlew assembleDebug
  ```
- **Compiler l'APK Release** :
  ```bash
  ./gradlew assembleRelease
  ```
- **Compiler l'AAB pour Google Play** :
  ```bash
  ./gradlew bundleRelease
  ```

---

## ⚙️ Modifications Rapides

- **Modifier l'URL ou les configurations** : Éditez `app/src/main/java/com/example/config/AppConfig.kt`.
- **Modifier le nom ou les textes** : Éditez `app/src/main/res/values/strings.xml`.
- **Changer la version** : Mettez à jour `versionCode` et `versionName` dans `app/build.gradle.kts`.

---

## 📄 Licence

Tous droits réservés © **Le Marché Français** (https://lemarchefrancais.com/).
