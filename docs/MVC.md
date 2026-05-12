# Architecture MVC du projet

L’application suit une organisation **MVC pragmatique** adaptée à JavaFX, **sans changer le comportement** : mêmes écrans, mêmes services, mêmes données.

## Rôles

| Couche MVC | Réalisation dans le code |
|------------|---------------------------|
| **Modèle (M)** | Package **`model`** : classes `Medecin`, `Patient`, `RendezVous` (données métier / alignement tables SQL). Package **`services`** : accès base, règles et orchestration (équivalent *repository* + logique applicative souvent rattachée au modèle dans les cours). **`utils`** : session, JDBC, hash, stockage fichiers — infrastructure au service du modèle. |
| **Vue (V)** | Fichiers **`.fxml`** et **`app.css`** sous `src/ui/` : structure et style de l’interface. |
| **Contrôleur (C)** | Classes **`*Controller.java`** dans `src/ui/` + `Navigator`, `MedicalOfficeApp` : réaction aux actions utilisateur, appel des services, mise à jour des champs et tableaux. |

## Flux typique

1. L’utilisateur interagit avec la **Vue** (bouton, champ).  
2. Le **Contrôleur** FXML (`onAction="#handle…"`) exécute la méthode correspondante.  
3. Le contrôleur appelle un **Service**, qui utilise **`MyConnection`**, manipule des objets **`model`**, et renvoie résultat ou exception.  
4. Le contrôleur met à jour la vue (labels, `TableView`, alertes).

Ce découpage permet de présenter le projet comme **MVC en trois grandes parties** : *Modèle* (`model` + `services` + persistance), *Vue* (FXML/CSS), *Contrôleur* (classes UI Java).
