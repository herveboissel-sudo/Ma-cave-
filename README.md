# Ma Cave — Gestion de cave à vin (Android)

Application Android (Kotlin + Jetpack Compose) pour gérer votre cave à vin : fiches détaillées
par bouteille, type de vin, **emplacement dans la cave** (cave / étagère / case), quantités et
statistiques. Compatible avec un import de votre cave **Vivino** au format CSV.

## Fonctionnalités

- **Liste des bouteilles** avec recherche (nom, domaine, région, cépage, emplacement) et filtres par type.
- **Fiche détaillée** par bouteille, comme sur Vivino :
  - Identification : nom, domaine/producteur, millésime, appellation, région, pays, cépage
  - Emplacement : cave, étagère/niveau, case/position
  - Dégustation : note /5, prix, fenêtre de consommation (« à boire entre… »), notes libres
  - Quantité ajustable (+/−) directement depuis la fiche
- **Statistiques** : nombre total de bouteilles et compteurs **par type** (rouge, blanc, rosé, champagne, moelleux), par région, par cépage et par cave/armoire.
- **Import CSV** : depuis un fichier (compatible export Vivino) ou en collant le texte directement.
- Données stockées localement (Room), sauvegardées avec les sauvegardes Android.

## Import CSV

Colonnes reconnues (ordre libre, noms en français ou en anglais, séparateur `,` `;` ou tabulation) :

| Champ | Exemples d'en-têtes acceptés |
|---|---|
| Nom | `Wine Name`, `Nom`, `Vin`, `Cuvée` |
| Domaine | `Producer`, `Winery`, `Producteur`, `Domaine` |
| Millésime | `Year`, `Vintage`, `Millésime` |
| Type | `Type`, `Couleur` (Red/Rouge, White/Blanc, Rosé, Champagne, Dessert/Doux…) |
| Appellation | `Appellation`, `AOC` |
| Région | `Region`, `Région`, `Sous-région` |
| Pays | `Country`, `Pays` |
| Cépage | `Grapes`, `Cépage` |
| Quantité | `Quantity`, `Quantité`, `Stock` |
| Prix | `Price`, `Prix` |
| Note | `Rating`, `Note` (sur 5 ou sur 20) |
| Cave / Étagère / Case | `Cellar`, `Cave`, `Shelf`, `Étagère`, `Slot`, `Case`… |
| Notes | `Notes`, `Commentaires` |

Un exemple de fichier est fourni : [`docs/exemple-import.csv`](docs/exemple-import.csv).
Si la première ligne n'est pas un en-tête reconnu, l'ordre de colonnes par défaut est :
`Nom, Domaine, Millésime, Type, Région, Pays, Quantité`.

> Vivino n'expose pas d'API publique : exportez votre cave (copier/coller les lignes depuis
> l'application ou via une feuille de calcul), puis utilisez « Importer un CSV » ou « Coller un CSV ».

## Compilation

Ouvrez le dossier dans **Android Studio** (Ladybug ou plus récent), puis :

```bash
gradle wrapper --gradle-version 8.7   # régénère gradlew (jar du wrapper non versionné)
./gradlew assembleDebug               # génère app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest           # lance les tests unitaires
```

Prérequis : JDK 17, Android SDK 35.

> Le fichier binaire `gradle/wrapper/gradle-wrapper.jar` n'est pas versionné : exécutez
> `gradle wrapper --gradle-version 8.7` une fois (ou laissez le workflow GitHub Actions
> `.github/workflows/android-ci.yml` le faire : il lance les tests et publie l'APK en artifact).

## Structure du code

```
app/src/main/java/com/macave/app/
├── MainActivity.kt          # Activity unique + navigation
├── MaCaveApp.kt             # Application (base de données)
├── MaCaveViewModel.kt       # ViewModel principal
├── data/                    # Room : Bottle, BottleDao, AppDatabase, WineType
├── importer/                # CsvParser + VivinoCsvImporter
├── stats/                   # Agrégation des compteurs
└── ui/                      # Écrans Compose : liste, détail, édition, statistiques
```
