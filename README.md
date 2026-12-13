# ChaTop — API REST

## 1. Présentation du projet

ChaTop est un portail de location saisonnière permettant de mettre en relation des propriétaires et des locataires potentiels.

Ce projet est réalisé dans le cadre de la formation Lead Developer Java Angular d'OpenClassrooms.

L'objectif est de développer une API REST sécurisée, maintenable et documentée, connectée à une base de données MySQL et consommée par une application frontend Angular.

**Dépôts :** [Backend Java — branche release](https://github.com/CarolePerrier/chatop-backend-java/tree/release) · [Frontend Angular](https://github.com/CarolePerrier/chatop-frontend-angular)

## 2. Fonctionnalités

- Inscription et connexion des utilisateurs.
- Authentification sécurisée par JWT.
- Consultation du profil utilisateur.
- Consultation des locations disponibles.
- Consultation des détails d'une location.
- Création d'une location avec téléchargement d'une image.
- Modification d'une location par son propriétaire.
- Consultation des informations d'un propriétaire.
- Envoi de messages concernant une location.

## 3. Stack technique

| Technologie | Utilisation |
|---|---|
| Java 21 LTS | Langage de développement |
| Spring Boot 4.0.9 | Framework backend |
| Spring Web MVC | Développement de l'API REST |
| Spring Security | Sécurisation de l'application |
| JWT — HS256 | Authentification |
| BCrypt | Hachage des mots de passe |
| Spring Data JPA | Accès aux données |
| Hibernate | Mapping objet-relationnel |
| MySQL 8 | Base de données relationnelle |
| Maven | Gestion des dépendances et du build |
| Swagger / OpenAPI | Documentation interactive de l'API |
| Jakarta Validation | Validation des données |
| JUnit 5 | Tests automatisés |
| Mockito | Simulation des dépendances pour les tests unitaires |
| Postman | Tests fonctionnels de l'API |
| cURL | Tests fonctionnels de l'API en ligne de commande |
| Git / GitHub | Gestion de versions |
| Angular 20 / TypeScript | Interface cliente fournie par OpenClassrooms |
| MapStruct 1.6.3 | Conversion entre entités et DTO |
| SLF4J / Logback | Journalisation applicative |
| JaCoCo | Mesure de la couverture des tests |
| SonarQube Cloud | Analyse statique et suivi de la qualité |
| GitHub Actions | Intégration continue |

## 4. Architecture du projet

Le backend repose sur une architecture en couches permettant la séparation des responsabilités et facilitant la maintenance du code.

```text
chatop-backend-java/
├── .github/
│   └── workflows/
│       └── ci.yml
├── database/
│   └── schema.sql
├── src/
│   ├── main/
│   │   ├── java/com/chatop/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── ChatopApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Responsabilités des packages

| Package | Responsabilité |
|---|---|
| `config` | Configuration de Spring, de la sécurité, de Swagger et des ressources statiques |
| `controller` | Réception des requêtes HTTP et exposition des endpoints REST |
| `dto` | Transfert, validation et documentation des données échangées |
| `entity` | Représentation des entités persistées en base de données |
| `exception` | Gestion centralisée des exceptions applicatives |
| `mapper` | Conversion Entity / DTO avec MapStruct |
| `repository` | Accès aux données via Spring Data JPA |
| `security` | Gestion des tokens JWT |
| `service` | Logique métier et gestion des transactions |

### Flux de communication

```text
Utilisateur
     │
     ▼
Frontend Angular
     │
     │ HTTP / JSON / Multipart
     ▼
API REST Spring Boot
     │
     ▼
Spring Security / JWT
     │
     ▼
Controller
     │
     ▼
Service
     │
     ▼
Repository
     │
     ▼
MySQL
```

### Principes de conception

- Injection des dépendances par constructeur et séparation des responsabilités (MVC, SOLID).
- Controllers chargés des échanges HTTP, services chargés des règles métier, repositories chargés de la persistance.
- Réponses HTTP explicites avec `ResponseEntity` et exceptions métier centralisées dans `GlobalExceptionHandler`.
- Transactions Spring au niveau des services, avec `readOnly = true` pour les opérations de lecture concernées.
- Mappers MapStruct pour les conversions utilisateur et location ; les champs sensibles et les relations métier restent contrôlés par les services.
- Séparation du stockage des fichiers (`FileStorageService`) et du traitement des images (`ImageProcessingService`).

- Harmonisation des imports Java explicites et documentation des constructeurs sans argument requis par JPA.
- Utilisation explicite du fuseau horaire UTC pour la génération des dates de création et de modification des entités.
- Distinction entre le nom des attributs Java et celui des colonnes SQL grâce aux annotations JPA, afin de préserver la lisibilité du code et la compatibilité avec le schéma existant.

### Modèle de données

```text
USERS (1) ────── (N) RENTALS
USERS (1) ────── (N) MESSAGES
RENTALS (1) ──── (N) MESSAGES
```

Une location appartient à un propriétaire. Un message référence un utilisateur et une location. Les clés étrangères garantissent l'intégrité référentielle ; l'index unique sur l'e-mail empêche les doublons.

## 5. Prérequis

- Git.
- JDK 21 LTS.
- MySQL Server 8 (version 8.0.46 utilisée).
- MySQL Workbench ou un autre client SQL.
- Node.js 22 et npm pour le frontend Angular.

L'environnement de développement utilisé repose sur Eclipse Temurin OpenJDK 21.0.13 LTS.

Maven Wrapper est fourni dans le projet. Une installation indépendante de Maven n'est donc pas nécessaire.

## 6. Installation du backend

### 6.1. Cloner le dépôt

```bash
git clone --branch release https://github.com/CarolePerrier/chatop-backend-java.git
cd chatop-backend-java
```

### 6.2. Initialiser la base de données

Se connecter à MySQL avec un compte administrateur, puis ouvrir et
exécuter intégralement le script SQL fourni dans :

```text
database/schema.sql
```

Ce script réalise automatiquement les opérations suivantes :

- Création de la base de données `chatop_db` avec l'encodage utf8mb4.
- Création des trois tables USERS, RENTALS et MESSAGES.
- Création des clés primaires et des clés étrangères.
- Création de l'index unique sur l'adresse e-mail des utilisateurs.
- Création d'un compte MySQL dédié à l'application.
- Attribution des privilèges nécessaires.
- Vérification des tables, des privilèges et des relations.

Ce script est destiné à une installation neuve.
Il ne doit pas être exécuté sur une base déjà initialisée.

L'installation locale a été vérifiée sous Windows. Sur un serveur MySQL sensible à la casse (notamment sous Linux), adapter les noms des tables et leurs références en minuscules pour correspondre au mapping Hibernate. Le workflow CI effectue cette adaptation sur son instance de test.

La base initialisée est vide : créer un compte puis des locations depuis Angular ou Swagger. Les données et images de démonstration locales ne sont pas incluses dans le dépôt.

### 6.3. Récupérer les identifiants MySQL

Le script SQL crée automatiquement le compte applicatif
`chatop_user`@`localhost` avec un mot de passe généré
aléatoirement par MySQL.

Récupérer le mot de passe affiché dans le résultat de la commande
CREATE USER et le conserver de manière sécurisée.

Ce mot de passe sera utilisé pour renseigner la variable
d'environnement `DB_PASSWORD` lors de l'étape suivante.

Le compte applicatif dispose uniquement des privilèges SELECT,
INSERT, UPDATE et DELETE sur la base `chatop_db`.

L'application n'utilise pas le compte administrateur root.

Hibernate est configuré avec `ddl-auto=validate` afin de vérifier
la conformité du schéma sans modifier automatiquement sa structure.

## 7. Configuration des variables d'environnement

Les informations sensibles ne sont pas stockées dans le code source.

| Variable | Description | Obligatoire |
|---|---|---|
| `DB_URL` | URL JDBC de la base MySQL | Oui |
| `DB_USERNAME` | Utilisateur MySQL | Oui |
| `DB_PASSWORD` | Mot de passe MySQL | Oui |
| `JWT_SECRET` | Clé secrète JWT encodée en Base64 | Oui |
| `UPLOAD_DIR` | Répertoire de stockage des images | Non |
| `LOG_LEVEL` | Niveau des logs applicatifs (INFO par défaut) | Non |

Le répertoire de stockage des images est `uploads` par défaut.

### 7.1. Configuration sous Windows PowerShell

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/chatop_db"
$env:DB_USERNAME = "chatop_user"

$securePassword = Read-Host "Mot de passe MySQL" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
Remove-Variable securePassword
```

### 7.2. Génération d'une clé JWT

L'application utilise l'algorithme HS256 avec une clé secrète encodée en Base64.

Pour générer une clé aléatoire sécurisée de 512 bits :

```powershell
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
Remove-Variable bytes, rng
```

Pour réutiliser une clé existante :

```powershell
$secureSecret = Read-Host "Secret JWT Base64" -AsSecureString
$env:JWT_SECRET = [System.Net.NetworkCredential]::new("", $secureSecret).Password
Remove-Variable secureSecret
```

Les tokens JWT ont une durée de validité de 24 heures.

Les variables définies dans PowerShell sont disponibles pour la session courante. Elles doivent être configurées avant le démarrage de l'application ou l'exécution des tests.

La modification du secret JWT invalide les tokens précédemment générés.

### 7.3. Configuration locale persistante (facultative)

Pour le développement sous Windows, les variables peuvent être conservées dans un fichier externe au dépôt, par exemple `$HOME\.chatop\.env`, au format `NOM=valeur` (une variable par ligne, sans guillemets). Renseigner les quatre variables obligatoires avec les valeurs de son propre environnement. Ne jamais publier ce fichier ni son contenu.

Pour charger ce fichier dans la session PowerShell courante :

```powershell
Get-Content "$HOME\.chatop\.env" -Encoding UTF8 | ForEach-Object {
    if ($_ -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1], $matches[2].Trim(), "Process")
    }
}
```

Ce chargement est explicite : Spring Boot ne lit pas automatiquement ce fichier externe. Restreindre son accès au compte local.

## 8. Démarrage de l'application

### 8.1. Backend Spring Boot

Vérifier que MySQL est démarré et que les variables d'environnement sont renseignées.

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS, après avoir configuré les mêmes variables d'environnement dans le shell et adapté le schéma MySQL si nécessaire :

```bash
bash mvnw spring-boot:run
```

Le backend est accessible à l'adresse :

```text
http://localhost:8080
```

### 8.2. Frontend Angular

Cloner le dépôt frontend dans un répertoire distinct :

```bash
git clone https://github.com/CarolePerrier/chatop-frontend-angular.git
cd chatop-frontend-angular
npm ci
npm start
```

Le frontend est accessible à l'adresse :

```text
http://localhost:4200
```

Le proxy Angular est configuré pour rediriger les requêtes `/api` et `/uploads` vers le backend Spring Boot sur le port 8080.

Mockoon n'est pas nécessaire lorsque le backend Java est utilisé.

## 9. Documentation de l'API REST

La documentation interactive Swagger est accessible sans authentification :

```text
http://localhost:8080/swagger-ui/index.html
```

La spécification OpenAPI au format JSON est disponible à l'adresse :

```text
http://localhost:8080/v3/api-docs
```

### Liste des endpoints

| Méthode | Endpoint | Description | JWT requis |
|---|---|---|---|
| POST | `/api/auth/register` | Création d'un compte | Non |
| POST | `/api/auth/login` | Connexion | Non |
| GET | `/api/auth/me` | Consultation du profil | Oui |
| GET | `/api/rentals` | Liste des locations | Oui |
| GET | `/api/rentals/{id}` | Détails d'une location | Oui |
| POST | `/api/rentals` | Création d'une location | Oui |
| PUT | `/api/rentals/{id}` | Modification d'une location | Oui |
| GET | `/api/user/{id}` | Consultation d'un utilisateur | Oui |
| POST | `/api/messages` | Envoi d'un message | Oui |

### Codes HTTP

| Code | Signification |
|---|---|
| 200 | Lecture, connexion, modification ou envoi de message réussi |
| 201 | Compte ou location créé |
| 400 | Requête invalide |
| 401 | Authentification absente ou invalide |
| 403 | Action interdite pour l'utilisateur authentifié |
| 404 | Ressource inexistante |
| 500 | Erreur technique interne |

Les exceptions métier sont converties en réponses JSON contenant un champ `message`. Les réponses produites directement par Spring Security ou par le framework peuvent avoir un format différent.

La création d'une location utilise `multipart/form-data` avec les champs `name`, `surface`, `price`, `description` et `picture`. La modification utilise les quatre champs métier, sans remplacement de l'image.

### Tester les endpoints sécurisés dans Swagger

1. Exécuter la route `/api/auth/register` ou `/api/auth/login`.
2. Récupérer le token JWT retourné.
3. Cliquer sur le bouton **Authorize** dans Swagger.
4. Renseigner le token sans ajouter manuellement le préfixe `Bearer`.
5. Exécuter les endpoints nécessitant une authentification.

Les schémas des requêtes, des réponses et des erreurs HTTP sont documentés dans Swagger.

## 10. Gestion des images

Les images des locations sont stockées dans le système de fichiers du serveur.

La base de données conserve leur chemin d'accès.

- Taille maximale d'un fichier : 5 Mo.
- Taille maximale d'une requête multipart : 6 Mo.
- Génération de noms de fichiers uniques.
- Validation du contenu des images et rejet des fichiers illisibles.
- Limite de 25 millions de pixels avant traitement.
- Redimensionnement à 1 200 pixels maximum sur le plus grand côté et encodage JPEG (qualité 0,85).
- Nettoyage des fichiers partiels en cas d'erreur de stockage.
- Tentative de suppression de l'image créée lorsque la transaction de création de location est annulée.
- Accès aux images via `/uploads/`.

Le répertoire des images téléchargées est exclu du versionnement Git. Il doit être accessible en écriture au processus Java. En cas de sauvegarde ou de migration, conserver ensemble la base de données et les fichiers associés.

La compensation sur rollback ne constitue pas une transaction atomique entre MySQL et le système de fichiers : une interruption du processus ou un échec de suppression peut laisser un fichier orphelin.

## 11. Sécurité

Les mécanismes de sécurité suivants sont mis en place :

- Authentification avec Spring Security et JWT.
- Signature des tokens avec l'algorithme HS256.
- Authentification sans état (*stateless*).
- Hachage des mots de passe avec BCrypt.
- Externalisation des identifiants MySQL et du secret JWT.
- Validation des données entrantes.
- Vérification des droits du propriétaire avant la modification d'une location.
- Vérification de l'identité de l'expéditeur lors de l'envoi d'un message.
- Utilisation d'un compte MySQL disposant de privilèges limités.
- Gestion centralisée des exceptions applicatives.
- Non-exposition des mots de passe dans les réponses de l'API.
- Désactivation de l'exposition des stack traces et des détails internes des exceptions dans les réponses d'erreur Spring Boot.

Les routes d'inscription, de connexion, de documentation Swagger et de consultation des images sont accessibles sans JWT.

Les autres endpoints nécessitent une authentification.

### Journalisation applicative

La journalisation repose sur SLF4J et Logback et intervient à plusieurs niveaux de l'application :

- Controllers : traçabilité de la réception des requêtes HTTP sur les neuf endpoints au niveau `INFO`.
- Services : suivi des opérations métier, des authentifications et des anomalies.
- Stockage des fichiers : suivi du traitement des images et des erreurs techniques.
- Gestion des exceptions : journalisation des anomalies applicatives.

Les niveaux `DEBUG`, `INFO`, `WARN` et `ERROR` permettent de distinguer les informations de diagnostic, les opérations courantes, les anomalies et les erreurs techniques.

Les mots de passe, les tokens JWT et le contenu des messages ne sont pas volontairement journalisés.

Le niveau de journalisation applicative peut être modifié avec la variable d'environnement `LOG_LEVEL` (`INFO` par défaut).

## 12. Tests et validation

### 12.1. Tests automatisés

Les tests automatisés reposent sur JUnit 5 et Mockito.

Les tests unitaires permettent de vérifier le comportement des classes
de manière isolée, notamment en simulant leurs dépendances avec Mockito.

Avant d'exécuter l'ensemble des tests, vérifier que MySQL est démarré
et que les variables d'environnement sont configurées.

Sous Windows :

```powershell
.\mvnw.cmd test
```

Sous Linux ou macOS :

```bash
bash mvnw test
```

Les tests automatisés couvrent :

- Le chargement du contexte Spring Boot.
- Le fonctionnement du hachage et de la vérification des mots de passe avec BCrypt.
- Les quatre controllers REST et leurs neuf endpoints.
- La transmission des paramètres aux services.
- L'extraction de l'identifiant utilisateur depuis le JWT dans les controllers concernés.
- Les codes de statut HTTP et les corps des réponses dans les scénarios nominaux.
- Le fonctionnement des entités JPA et de leurs méthodes testées.

Les tests unitaires suivent le principe Arrange / Act / Assert (AAA) :

- Arrange : préparation des données et des dépendances simulées.
- Act : exécution de la méthode testée.
- Assert : vérification des résultats et des interactions attendues.

Résultat de la dernière campagne de tests Maven du 13 décembre 2026 :

```text
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Les tests unitaires des controllers ne remplacent pas les tests
fonctionnels de l'API, notamment pour la validation des requêtes HTTP,
la sécurité Spring Security et la persistance des données.

### 12.2. Tests fonctionnels

Les neuf endpoints ont été testés avec Postman et cURL, et intégrés au frontend Angular.

Les vérifications portent notamment sur :

- Les requêtes nominales.
- L'authentification JWT.
- Les données invalides.
- Les accès non authentifiés.
- Les actions non autorisées.
- Les ressources inexistantes.
- Le téléchargement des images.
- La communication entre Angular, Spring Boot et MySQL.

La documentation et des requêtes représentatives ont également été vérifiées dans Swagger.

#### Tests en ligne de commande avec cURL

Une campagne de tests fonctionnels a été réalisée le 13 décembre 2026 avec cURL sous Windows PowerShell.

Elle a permis de vérifier les neuf endpoints de l'API, les codes de statut HTTP, l'authentification JWT, les requêtes JSON et multipart, ainsi que la journalisation des requêtes dans les controllers.

Exemple de requête sans authentification :

```powershell
curl.exe -i http://localhost:8080/api/rentals
```

Résultat attendu : HTTP 401.

Pour obtenir un token JWT sans inscrire directement le mot de passe dans la commande :

```powershell
$email = Read-Host "Email"
$password = Read-Host "Mot de passe" -AsSecureString

$body = @{
    email = $email
    password = [System.Net.NetworkCredential]::new("", $password).Password
} | ConvertTo-Json -Compress

$response = $body | curl.exe -sS -X POST `
    -H "Content-Type: application/json" `
    --data-binary "@-" `
    http://localhost:8080/api/auth/login

$token = ($response | ConvertFrom-Json).token

Remove-Variable password, body, response
```

Exemple de requête authentifiée :

```powershell
curl.exe -i -H "Authorization: Bearer $token" http://localhost:8080/api/rentals
```

Résultat attendu : HTTP 200.

Résultats de la campagne de tests :

| Méthode | Endpoint | Statut obtenu |
|---|---|---|
| POST | `/api/auth/register` | 201 |
| POST | `/api/auth/login` | 200 |
| GET | `/api/auth/me` | 200 |
| GET | `/api/rentals` | 200 |
| GET | `/api/rentals/{id}` | 200 |
| POST | `/api/rentals` | 201 |
| PUT | `/api/rentals/{id}` | 200 |
| GET | `/api/user/{id}` | 200 |
| POST | `/api/messages` | 200 |

La consultation des logs applicatifs et des données persistées dans MySQL complète ces vérifications.

À la fin des tests, supprimer le token de la session PowerShell :

```powershell
Remove-Variable token
```

### 12.3. Couverture et qualité du code

Pour compiler, exécuter les tests et générer le rapport JaCoCo :

```powershell
.\mvnw.cmd clean verify
```

Le rapport HTML est disponible dans `target/site/jacoco/index.html` et le rapport XML dans `target/site/jacoco/jacoco.xml`.

SonarQube Cloud exploite notamment ce rapport pour mesurer la couverture et analyser la maintenabilité, la fiabilité, la sécurité et les duplications.

[Tableau de bord SonarQube Cloud](https://sonarcloud.io/dashboard?id=CarolePerrier_chatop-backend-java)

#### Résultats de la couverture JaCoCo

La campagne de tests automatisés du 13 décembre 2026 a permis
d'améliorer la couverture du code, notamment au niveau des controllers
et des entités JPA.

| Indicateur | Couverture |
|---|---:|
| Instructions — ensemble du projet | 34 % |
| Branches — ensemble du projet | 1 % |
| Controllers | 100 % |
| Configuration | 98 % |
| DTO | 82 % |
| Entités | 42 % |
| Sécurité | 23 % |
| Services | 9 % |
| Exceptions | 6 % |
| Mappers | 3 % |

La couverture des instructions des quatre controllers atteint 100 %.

#### Résultats SonarQube Cloud

Dernière analyse validée le 13 décembre 2026, à la suite de
l'enrichissement des tests automatisés avec JUnit et Mockito.

| Indicateur | Résultat |
|---|---|
| Quality Gate | Passed |
| Couverture globale | 34,9 % |
| Anomalies détectées | 0 |
| Duplication du code | 0,0 % |
| Sécurité | A |
| Revue de sécurité | A |
| Security Hotspots | 0 |
| Fiabilité | A |
| Maintenabilité | A |

La couverture globale SonarQube Cloud est passée de 23,3 %
à 34,9 %, soit une progression de 11,6 points de pourcentage.

La dernière exécution du workflow GitHub Actions a également
été validée avec succès, confirmant la réussite du build,
des 17 tests automatisés et de l'analyse SonarQube Cloud.

Les indicateurs JaCoCo et SonarQube reposent sur des métriques
différentes et ne sont donc pas directement comparables.

Ces résultats constituent un instantané de la qualité du projet,
et non une garantie d'absence de défauts.

L'augmentation de la couverture des tests de la logique métier,
des exceptions et des branches conditionnelles reste un axe
d'amélioration identifié.

### 12.4. Intégration continue

Le workflow `.github/workflows/ci.yml` est déclenché lors des pushes et pull requests vers `main`, ainsi que manuellement. Il utilise Java 21 et une instance MySQL 8 temporaire, initialise le schéma, génère un secret JWT de test, exécute `clean verify` puis lance l'analyse SonarQube Cloud lorsque le contexte permet l'accès au secret.

Le token SonarQube est fourni par le secret GitHub Actions `SONAR_TOKEN`. Il n'est pas nécessaire pour installer ou exécuter l'application localement. Les identifiants de la base CI sont réservés à l'instance temporaire de test.

[Historique des exécutions GitHub Actions](https://github.com/CarolePerrier/chatop-backend-java/actions)

Il s'agit d'intégration continue (CI), sans déploiement automatique (CD).

### 12.5. Reproductibilité et scénario de démonstration

Une installation à partir de nouveaux clones et d'une base MySQL distincte a été réalisée sous Windows le 5 décembre 2026, avant les derniers refactorings. Les tests de non-régression complètent cette validation.

Pour reproduire le parcours fonctionnel :

1. Démarrer MySQL, le backend et le frontend.
2. Créer un compte et se connecter.
3. Créer une location avec une image JPEG ou PNG.
4. Vérifier la liste, les détails et l'affichage de l'image.
5. Modifier la location avec le compte propriétaire.
6. Envoyer un message depuis la page de détail.
7. Vérifier les réponses HTTP et les données persistées dans MySQL.

## 13. Dépannage et limites connues

| Symptôme | Vérification |
|---|---|
| Échec de connexion MySQL | Serveur démarré, URL JDBC, compte applicatif et mot de passe |
| Échec de validation Hibernate | Schéma initialisé et casse des noms de tables |
| HTTP 401 | JWT absent, expiré ou invalidé par un changement de secret |
| HTTP 403 | Propriétaire de la location ou identité de l'expéditeur |
| Image inaccessible | Chemin en base, fichier présent, répertoire de stockage et proxy Angular |
| Port 8080 ou 4200 occupé | Arrêter l'ancienne instance avant de redémarrer |
| Liste des locations vide | Créer des données depuis l'interface ou Swagger |

Le frontend fourni a fait l'objet d'adaptations ciblées : proxy vers le backend, installation des dépendances, présentation homogène des images et des cartes, accessibilité et recommandations de maintenabilité. Les fonctionnalités métier restent celles du projet initial.

Le dernier audit npm documenté avant ces adaptations signalait neuf vulnérabilités dans les dépendances du frontend (dont huit de sévérité élevée). Une mise à niveau majeure non maîtrisée n'a pas été imposée au frontend fourni ; un nouvel audit et une mise à jour contrôlée sont nécessaires avant une mise en production.

Depuis la version v1.1.1, les dates de création et de modification générées par les entités Java utilisent explicitement le fuseau horaire UTC. Les dates antérieures, enregistrées selon le fuseau horaire local, n'ont pas fait l'objet d'une migration rétroactive. Cette différence doit être prise en compte lors de la consultation des anciennes données de démonstration.

Ce projet est destiné à un environnement pédagogique local. Une mise en production nécessiterait notamment HTTPS, une gestion opérationnelle des secrets et des sauvegardes, un audit des dépendances et une couverture de tests plus complète.

## 14. Versionnement et livraison

- `main` : branche principale de développement et d'intégration continue.
- `release` : branche backend destinée à la livraison pédagogique.
- Le dépôt frontend est distinct et sa branche `main` contient les adaptations nécessaires à l'intégration.

### Historique des versions

| Version | Description |
|---|---|
| `v1.0.0` | Première version fonctionnelle du backend |
| `v1.1.0` | Refactorisation, sécurisation, amélioration de la maintenabilité et intégration des outils de qualité logicielle |
| `v1.1.1` | Journalisation des controllers, validation des endpoints avec cURL, corrections SonarQube locales, harmonisation des dates en UTC, enrichissement des tests automatisés avec JUnit et Mockito et amélioration de la couverture JaCoCo |

## 15. Auteur

Projet réalisé par Carole Perrier dans le cadre de la formation Lead Developer Java Angular — OpenClassrooms.
