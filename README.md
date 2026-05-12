# Cabinet médical — application de bureau JavaFX

Application **Java** avec interface **JavaFX** pour la gestion d’un cabinet médical : authentification des médecins, fiches patients, rendez-vous, vue « rendez-vous du jour », rappels par e-mail optionnels, et profil médecin avec photo.

Le projet est conçu pour une exécution **sans Maven** : compilation avec `javac`, dépendances en JAR dans `lib/`, scripts Windows pour lancer l’UI.

---

## Sommaire

1. [Fonctionnalités](#fonctionnalités)  
2. [Architecture technique](#architecture-technique)  
3. [MVC (détail)](#mvc-détail)  
4. [Structure des dossiers](#structure-des-dossiers)  
5. [Base de données MySQL](#base-de-données-mysql)  
6. [Prérequis et installation](#prérequis-et-installation)  
7. [Lancer l’application](#lancer-lapplication)  
8. [Configuration JDBC](#configuration-jdbc)  
9. [Rappels e-mail (optionnel)](#rappels-e-mail-optionnel)  
10. [IntelliJ IDEA (résumé)](#intellij-idea-résumé)  
11. [Dépannage](#dépannage)

---

## Fonctionnalités

### Authentification

- **Connexion** médecin (e-mail + mot de passe).  
- **Inscription** avec validation (mot de passe ≥ 6 caractères, e-mail unique).  
- Mots de passe stockés sous forme de **hash** (bcrypt via `PasswordHasher`).  
- **Session** en mémoire (`Session`) pour l’identifiant médecin et le profil courant.  
- **Déconnexion** depuis la barre de navigation.

### Accueil médecin

- Affichage du **profil** (nom, spécialité, téléphone, e-mail).  
- **Photo de profil** : choix d’un fichier image, copie sous `data/photos/`, chemin enregistré en base.  
- Rappel sur la nécessité d’**e-mails valides** pour les rappels de rendez-vous.  
- Interface avec thème médical (dégradés, cartes).

### Patients

- CRUD patients **rattachés au médecin connecté** (`medecin_id`).  
- Champs : prénom, nom, âge, téléphone, adresse, e-mail, description maladie / suivi.  
- **Liste** avec tableau ; **Supprimer** et **Actualiser** à côté de la liste.  
- Suppression d’un patient : suppression en cascade des **rendez-vous** associés (transaction), puis du patient (évite les erreurs de clé étrangère).

### Rendez-vous (tableau de bord)

- Création / modification / suppression de rendez-vous pour le médecin connecté.  
- Choix du **patient**, **date**, **heure** (format `HH:mm`), **statut** (`planifie`, `realise`, `annule`).  
- Liste complète des RDV avec colonnes date, heure, patient, e-mail, statut, rappel envoyé ou non.  
- **Supprimer** et **Actualiser** près de la liste ; confirmation avant suppression.

### Rendez-vous du jour

- Page dédiée listant uniquement les RDV dont la **date** est **celle du jour** (fuseau horaire de la JVM).  
- Date affichée en **français** ; compteur du nombre de RDV.  
- Bouton **Actualiser** ; accès depuis la **navbar** (« Rendez-vous du jour »).

### Navigation

- **Barre supérieure** (navbar) : Accueil, Ajouter patient, Ajouter rendez-vous, Rendez-vous du jour, séparateur, Déconnexion.  
- Les onglets internes du `TabPane` sont **masqués** ; la navigation se fait par ces boutons.

### Rappels e-mail (arrière-plan)

- Tâche planifiée dans `MedicalOfficeApp` (environ **toutes les 30 minutes**) : recherche des RDV dans la fenêtre **~24 h** avant l’heure du RDV, avec e-mails patient et médecin renseignés, statut non annulé, rappel pas encore envoyé.  
- Envoi via **Jakarta Mail** si `config/email.properties` est présent et correctement rempli (voir plus bas).  
- Sinon, l’application fonctionne normalement sans envoi d’e-mails.

---

## Architecture technique

| Élément | Détail |
|--------|--------|
| Langage | Java (typiquement **17** ou **21**) |
| UI | **JavaFX** (FXML + CSS `app.css`) |
| Point d’entrée | `Main` → `Application.launch(MedicalOfficeApp.class)` |
| Persistance | **MySQL** via JDBC (`mysql-connector-j`) |
| Build | Scripts `compile-and-run.bat` / `run-ui.bat` (`javac` + `java`) |

Couches principales :

- **`model/`** : `Medecin`, `Patient`, `RendezVous` — **couche Modèle** (données métier alignées sur les tables SQL).  
- **`utils/`** : `MyConnection` (JDBC), `Session`, `PasswordHasher`, `PhotoStorage`.  
- **`services/`** : accès données et logique métier / persistance (souvent présentée avec le Modèle en MVC « large »).  
- **`ui/`** : FXML, CSS, **contrôleurs** FXML, `Navigator`, `MedicalOfficeApp` (**Vue** + **Contrôleur**).

---

## MVC (détail)

Le découpage **Modèle — Vue — Contrôleur** est décrit dans **[`docs/MVC.md`](docs/MVC.md)** (rôle de chaque package, flux Vue → Contrôleur → Service → base). L’interface et les fonctionnalités restent identiques ; seule l’organisation du code (package `model` au lieu de `entities`) clarifie le **M** du MVC.

---

## Structure des dossiers

```
projet-java/
├── src/
│   ├── Main.java                 # Lance JavaFX
│   ├── model/                    # Modèle MVC (entités métier)
│   ├── services/                 # Logique + SQL
│   ├── utils/                    # JDBC, session, hash, photos
│   └── ui/                       # FXML, CSS, contrôleurs
├── lib/                          # JARs (MySQL, JavaFX, Mail…)
│   └── javafx/                   # JARs *-win.jar + sous-dossier bin/ (natives)
├── bin/                          # Classes compilées + copie ui/*.fxml, *.css
├── config/
│   └── email.properties.example  # Modèle pour les rappels SMTP
├── data/photos/                  # Photos médecins (créé à l’usage)
├── schema.sql                    # Création base (schéma à jour)
├── schema_upgrade_v2.sql         # Migration anciennes bases v1 → v2
├── schema_upgrade_v3.sql         # Colonnes localisation + lien Google Maps (médecins)
├── compile-and-run.bat
├── run-ui.bat
├── docs/
│   └── MVC.md                    # Cartographie MVC du projet
└── README.md
```

---

## Base de données MySQL

- Base : **`medical_office`** (UTF-8).  
- Tables : **`medecins`** (dont `password_hash`, `photo_path`, `localisation`, `localisation_maps_url`), **`patients`**, **`rendez_vous`**.  

**Installation** : importer **`schema.sql`** dans MySQL (phpMyAdmin, ligne de commande `mysql`, etc.).

Si une ancienne base existe : **`schema_upgrade_v2.sql`** puis, pour l’accueil médecin (localisation / Maps), **`schema_upgrade_v3.sql`** (ou réimport complet depuis `schema.sql` sur une base de test).

---

## Prérequis et installation

1. **JDK** 17 ou 21 installé (`JAVA_HOME` recommandé).  
2. **MySQL** (ex. XAMPP) démarré, base `medical_office` créée via `schema.sql`.  
3. **`lib/mysql-connector-j-*.jar`** (driver MySQL).  
4. **JavaFX** : dans `lib/javafx/`, les modules Windows  
   `javafx-base-*-win.jar`, `javafx-controls-*-win.jar`, `javafx-fxml-*-win.jar`, `javafx-graphics-*-win.jar`  
   et le dossier **`lib/javafx/bin`** avec les DLL natives.  
   Éviter les doublons de JAR JavaFX « non-win » sur le même classpath/module path.  
5. Pour les **e-mails** : JARs **Jakarta Mail** (et dépendances) dans `lib/`, plus `config/email.properties` (voir exemple).

---

## Lancer l’application

Depuis la racine du projet (Windows) :

```bat
compile-and-run.bat
```

ou :

```bat
run-ui.bat
```

Les scripts :

- Compilent les sources vers **`bin/`**  
- Copient **`src/ui/*.fxml`** et **`*.css`** vers **`bin/ui/`**  
- Lancent **`Main`** avec `--module-path` sur `lib/javafx`, `--add-modules javafx.controls,javafx.fxml,javafx.graphics`,  
  **`-Djava.library.path=lib\javafx\bin`**, classpath = `bin` + tous les JAR de `lib/`.

Le **répertoire de travail** doit être la racine du projet (chemins relatifs pour photos et config).

---

## Configuration JDBC

Fichier : **`src/utils/MyConnection.java`**

Par défaut :

- URL : `jdbc:mysql://localhost:3306/medical_office?...`  
- Utilisateur : `root`  
- Mot de passe : vide  

À adapter si ton MySQL utilise un autre port, utilisateur ou mot de passe. Recompiler après modification.

La connexion est **paresseuse** : l’UI peut démarrer même si MySQL est momentanément indisponible ; la connexion s’établit à la première opération SQL.

---

## Rappels e-mail (optionnel)

1. Copier **`config/email.properties.example`** vers **`config/email.properties`**.  
2. Renseigner hôte SMTP, port, identifiants, `mail.from` (ex. compte Gmail avec **mot de passe d’application**).  
3. S’assurer que les JAR **Jakarta Mail** (Angus Mail, etc.) sont dans **`lib/`** et visibles au classpath au lancement (comme les autres JAR du dossier `lib` dans les scripts).

Sans ce fichier ou sans JARs mail, les rappels ne partent pas ; le reste de l’application reste utilisable.

---

## IntelliJ IDEA (résumé)

- Ouvrir le dossier du projet ; marquer **`src`** comme **Sources Root**.  
- Ajouter une bibliothèque avec tous les **`.jar`** de **`lib/`**.  
- **Run configuration** : classe principale **`Main`**, répertoire de travail = racine du projet.  
- **VM options** :  
  `--module-path "<chemin>/lib/javafx" --add-modules javafx.controls,javafx.fxml,javafx.graphics`  
  et **`-Djava.library.path=<chemin>/lib/javafx/bin`**.  
- S’assurer que les **`.fxml`** et **`.css`** sont copiés dans la sortie (patterns de ressources du compilateur IntelliJ, ou équivalent `bin/ui`).

---

## Dépannage

| Problème | Piste |
|----------|--------|
| `ClassNotFoundException` MySQL | Vérifier `mysql-connector-j` dans `lib/`. |
| Erreur JavaFX / modules | Module path sur `lib/javafx`, pas de doublons ; natives dans `lib/javafx/bin`. |
| FXML introuvable | Relancer le script (copie vers `bin/ui`) ou configurer les ressources dans l’IDE. |
| Connexion MySQL refusée | MySQL démarré, base importée, URL/user/mot de passe dans `MyConnection`. |
| Suppression patient refusée | Corrigé côté code : les RDV du patient sont supprimés avant le patient (transaction). |

---

## Licence et auteurs

Projet pédagogique / cabinet médical — préciser la licence si vous publiez le dépôt.

Pour toute évolution (export PDF, statistiques, multi-cabinets, etc.), repartir des services et contrôleurs existants pour garder une couche SQL centralisée.
