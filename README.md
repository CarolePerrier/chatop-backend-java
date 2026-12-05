# ChaTop — API REST

## 1. Présentation du projet

ChaTop est un portail de location saisonnière permettant de mettre en relation des propriétaires et des locataires potentiels.

Ce projet est réalisé dans le cadre de la formation Lead Developer Java Angular d'OpenClassrooms.

L'objectif est de développer une API REST sécurisée, maintenable et documentée, connectée à une base de données MySQL et consommée par une application frontend Angular.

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
| JUnit | Tests automatisés |
| Postman | Tests fonctionnels de l'API |
| Git / GitHub | Gestion de versions |

## 4. Architecture du projet

Le backend repose sur une architecture en couches permettant la séparation des responsabilités et facilitant la maintenance du code.

```text
chatop/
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

## 5. Prérequis

- Git.
- JDK 21 LTS.
- MySQL Server 8.
- MySQL Workbench ou un autre client SQL.
- Node.js 22 et npm pour le frontend Angular.

L'environnement de développement utilisé repose sur Eclipse Temurin OpenJDK 21.0.13 LTS.

Maven Wrapper est fourni dans le projet. Une installation indépendante de Maven n'est donc pas nécessaire.

## 6. Installation du backend

### 6.1. Cloner le dépôt

```bash
git clone https://github.com/CarolePerrier/chatop-backend-java.git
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

## 8. Démarrage de l'application

### 8.1. Backend Spring Boot

Vérifier que MySQL est démarré et que les variables d'environnement sont renseignées.

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS, après avoir configuré les mêmes variables d'environnement :

```bash
./mvnw spring-boot:run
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
- Validation des images lors du téléchargement.
- Accès aux images via `/uploads/`.

Le répertoire des images téléchargées est exclu du versionnement Git.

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

## 12. Tests et validation

### 12.1. Tests automatisés

Avant d'exécuter les tests, vérifier que MySQL est démarré et que les variables d'environnement sont configurées.

Sous Windows :

```powershell
.\mvnw.cmd test
```

Sous Linux ou macOS :

```bash
./mvnw test
```

Les tests automatisés couvrent :

- Le chargement du contexte Spring Boot.
- Le fonctionnement du hachage et de la vérification des mots de passe avec BCrypt.

Résultat de la dernière campagne de tests Maven :

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 12.2. Tests fonctionnels

Les endpoints ont été testés avec Postman et intégrés au frontend Angular.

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

## 13. Auteur

Projet réalisé par Carole Perrier dans le cadre de la formation Lead Developer Java Angular — OpenClassrooms.
