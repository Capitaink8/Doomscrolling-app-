# Doomscrolling App 🚫📱

Application Android native pour limiter le doomscrolling en combinant des tags NFC programmables et différents modes de restriction d'usage.

## Fonctionnalités

### Modes disponibles

1. **Verrouillage d'applications** 🔒
   - Bloque l'accès aux apps sélectionnées (réseaux sociaux, etc.)
   - Déclenché par scan de tag NFC ou activation manuelle

2. **Focus GPS** 📍
   - Active un mode focus quand le téléphone entre dans une zone géographique définie
   - Utile pour se concentrer au bureau ou à la maison

3. **Planning horaire** ⏰
   - Programme des plages horaires de restriction (ex: 22h-6h pour décrocher le soir)
   - Personnalisable par jour de la semaine

### NFC

- Programmez des tags NFC vierges avec l'application
- Chaque tag est associé à un mode et une configuration
- Scannez un tag pour activer instantanément le mode correspondant

## Architecture technique

- **Language** : Kotlin
- **MIN SDK** : 26 (Android 8.0)
- **Target SDK** : 34 (Android 14)
- **Base de données** : Room (locale, 100% hors-ligne)
- **NFC** : Host Card Emulation / NDEF writing
- **Localisation** : Google Play Services Location
- **Accessibilité** : Accessibility Service pour le verrouillage d'apps

## Structure du projet

```
app/
├── src/main/
│   ├── java/com/doomscrolling/app/
│   │   ├── MainActivity.kt           # Écran principal
│   │   ├── NfcProgrammingActivity.kt # Programmation des tags NFC
│   │   ├── ModeSelectionActivity.kt  # Sélection/config des modes
│   │   ├── LockScreenActivity.kt     # Écran de verrouillage
│   │   ├── models/                   # Modèles de données
│   │   ├── database/                 # Room database
│   │   ├── nfc/                      # Gestion NFC
│   │   ├── modes/                    # Gestion des modes
│   │   ├── services/                 # Services système
│   │   └── receivers/                # Broadcast receivers
│   ├── res/                          # Resources (layouts, values, etc.)
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

## Permissions requises

| Permission | Usage |
|------------|-------|
| `NFC` | Communication avec les tags NFC |
| `ACCESS_FINE_LOCATION` | Mode focus GPS |
| `PACKAGE_USAGE_STATS` | Surveillance des apps ouvertes |
| `SYSTEM_ALERT_WINDOW` | Affichage de l'écran de verrouillage |
| Accessibilité | Verrouillage automatique des apps |

## Compilation

```bash
# Clonez le repository
git clone https://github.com/Capitaink8/Doomscrolling-app-.git

# Ouvrez avec Android Studio ou compilez en ligne de commande
cd Doomscrolling-app-
./gradlew assembleDebug
```

L'APK sera généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Comment utiliser

1. **Installer l'app** sur un device Android avec NFC
2. **Accorder les permissions** (accessibilité, localisation, affichage par-dessus)
3. **Programmer un tag NFC** : ouvrez "Programmer un tag NFC", entrez un nom, Choisissez un mode, approchez un tag vierge
4. **Activer un mode** : via l'app ou en scannant un tag programmé
5. **Profiter** : les apps bloquées seront inaccessibles selon le mode actif

## Roadmap

- [ ] Interface de configuration avancée des packages bloqués
- [ ] Statistiques d'usage et rapports
- [ ] Mode "presque déverrouillé" avec compte à rebours
- [ ] Widgets et raccourcis
- [ ] Sauvegarde/restauration des configurations
- [ ] Partage de configurations de tags

## License

Private project - All rights reserved.
