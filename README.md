# TP 10 — Projet Intégré : Système de Gestion Académique Supdeco Dakar

Application web complète (Spring Boot + Thymeleaf + Spring Data JPA + Spring
Security) réunissant tout ce qui a été vu pendant le cours : gestion des
étudiants, des cours, des inscriptions et des notes, avec authentification
et deux rôles utilisateurs.

## Structure du projet

```
tp10-projet-final/
├── pom.xml
├── sql/
│   └── donnees_test.sql
└── src/main/
    ├── java/sn/supdeco/tp10/
    │   ├── ProjetFinalApplication.java
    │   ├── entity/        -> Filiere, Etudiant, Cours, Inscription, Note, Utilisateur
    │   ├── repository/    -> 6 repositories Spring Data JPA
    │   ├── service/       -> EtudiantService, CoursService, InscriptionService, NoteService,
    │   │                     BulletinPdfService
    │   ├── controller/    -> PagesController, EtudiantController, CoursController,
    │   │                     InscriptionController, NoteController
    │   ├── security/      -> SecurityConfig, UtilisateurDetailsService
    │   └── config/        -> InitialisationDonnees (cree les comptes de test)
    └── resources/
        ├── application.properties
        └── templates/
            ├── connexion.html
            ├── tableau-de-bord.html
            ├── acces-refuse.html
            ├── common/header.html
            ├── etudiants/liste.html, formulaire.html, detail.html
            ├── cours/liste.html, formulaire.html
            ├── inscriptions/liste.html, formulaire.html
            └── notes/liste.html, formulaire.html
```

## Correspondance avec le barème (20 pts)

| Fonctionnalité | Points | Implémentation |
|---|---|---|
| Structure du projet (architecture MVC) | 2 | Packages entity/repository/service/controller/security |
| Entités JPA + relations (Étudiant, Cours, Inscription, Note) | 3 | `entity/*.java` — `Etudiant→Filiere`, `Inscription→Etudiant+Cours`, `Note→Inscription` |
| CRUD complet Étudiants | 3 | `EtudiantController` (liste/ajout/modif/suppression/détail) |
| CRUD complet Cours et gestion des inscriptions | 2 | `CoursController` + `InscriptionController` |
| Saisie et affichage des notes avec calcul de moyennes | 2 | `NoteController` + `NoteService` (moyenne générale et par étudiant) |
| Interface web moderne avec Bootstrap (responsive) | 2 | Bootstrap 5 (CDN) partout, navbar responsive |
| Authentification + 2 rôles | 3 | Spring Security : `ADMIN` et `ENSEIGNANT`, page de connexion, déconnexion |
| Documentation du code + rapport technique | 3 | Javadoc dans le code + rapport PDF fourni séparément |

## Comptes de test (créés automatiquement au démarrage)

La connexion se fait exclusivement par **adresse e-mail** (voir `UtilisateurDetailsService`
et le champ `email` du formulaire de connexion), pas par nom d'utilisateur.

| Email | Mot de passe | Rôle |
|---|---|---|
| `admin@supdeco.sn` | `admin123` | ADMIN (accès complet, y compris suppression d'étudiants et téléchargement du bulletin PDF) |
| `prof@supdeco.sn` | `prof123` | ENSEIGNANT (gestion cours/inscriptions/notes, mais pas de suppression d'étudiants ni de téléchargement du bulletin PDF) |

## Comment lancer le projet

### Prérequis
- JDK 17+, Apache Maven
- MySQL démarré (XAMPP), base `supdeco_db` déjà créée (TP06)

### Lancer l'application

```bash
mvn spring-boot:run
```

Attendez `Started ProjetFinalApplication`, puis ouvrez :
```
http://localhost:8080/connexion
```

Connectez-vous avec un des deux comptes de test ci-dessus. Vous arrivez sur
le tableau de bord.

### (Optionnel) Charger des données de démonstration supplémentaires

Dans phpMyAdmin, onglet SQL, exécuter le contenu de `sql/donnees_test.sql`.

## Parcours de test suggéré

1. Se connecter avec `admin@supdeco.sn` / `admin123`
2. Aller dans **Étudiants** → constater la liste, ajouter un nouvel étudiant
3. Aller dans **Cours** → ajouter un cours
4. Aller dans **Inscriptions** → inscrire l'étudiant créé au cours créé
5. Aller dans **Notes** → saisir une note pour cette inscription
6. Retourner au **Tableau de bord** → vérifier que les statistiques (nombre
   d'étudiants, de cours, d'inscriptions, moyenne générale) sont à jour
7. Sur la fiche de l'étudiant, télécharger son bulletin PDF
8. Se déconnecter, se reconnecter avec `prof@supdeco.sn` / `prof123`
9. Constater que les boutons "Supprimer" et "Télécharger le bulletin" ont
   disparu de l'interface, et qu'un accès direct à `/etudiants/supprimer/{id}`
   ou `/etudiants/{id}/bulletin` redirige vers une page "Accès refusé" — ces
   deux actions restent réservées au rôle ADMIN

## Limites connues / pistes d'amélioration (bonus non traités)

Pour rester réalisable dans le temps imparti, les bonus suivants du TP10
n'ont pas été implémentés. Ils sont documentés ici pour montrer qu'ils ont
été identifiés :
- Documentation API REST avec Swagger/OpenAPI (le TP09 fournit déjà une API REST séparée)
- Envoi d'email de confirmation (Spring Mail)
- Déploiement Docker

En revanche, deux bonus initialement prévus ici ont finalement été
implémentés :
- **Export PDF des bulletins de notes** (`BulletinPdfService`, route
  `/etudiants/{id}/bulletin`, réservée au rôle ADMIN)
- **Tests unitaires JUnit 5** (11 classes de test côté service/contrôleur/
  sécurité, couverture minimale de 60 % imposée par Jacoco dans le `pom.xml`)

## Rapport technique et présentation

Le rapport technique (PDF) et la présentation (PowerPoint) demandés en
livrables sont fournis en fichiers séparés à côté de ce projet.
