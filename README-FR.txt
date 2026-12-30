PUSHUPS - Projet Android natif

Ce dossier contient le code source Android natif de PUSHUPS.
Il n'est pas encore un APK compilé. La compilation nécessite Android SDK + Gradle.

Compilation avec Android Studio :
1. Ouvrir Android Studio sur un ordinateur.
2. Choisir Open et sélectionner ce dossier PUSHUPS-Android.
3. Laisser Gradle synchroniser et télécharger les dépendances.
4. Dans Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Le fichier debug APK sera dans app/build/outputs/apk/debug/app-debug.apk.

Compilation automatique via GitHub Actions :
1. Créer un dépôt GitHub vide.
2. Téléverser le contenu de ce dossier dans le dépôt et pousser sur main.
3. Ouvrir l'onglet Actions, puis Build PUSHUPS APK.
4. Télécharger l'artefact PUSHUPS-debug-apk contenant app-debug.apk.

Installation sur Pixel 9 :
1. Télécharger app-debug.apk sur le téléphone.
2. Ouvrir le fichier depuis Téléchargements.
3. Si Android le demande, autoriser temporairement l'installation depuis cette source.
4. Confirmer Installer.

Application locale, sans compte ni connexion requise. Les données sont conservées sur l'appareil.
