# 🎮 GamesUP - Plateforme E-Commerce de Jeux de Société

Projet réalisé dans le cadre de l'étude de cas GAMESUP - Expert Ingénierie du Logiciel
**Bloc de compétences :** 4 - Conception avancée de l'architecture de logiciel

---

## 📋 Table des matières

- [Vue d'ensemble](#vue-densemble)
- [Architecture](#architecture)
- [Technologies utilisées](#technologies-utilisées)
- [Installation et démarrage](#installation-et-démarrage)
- [Comptes par défaut](#comptes-par-défaut)
- [Tests](#tests)
- [Sécurité](#sécurité)
- [Système de recommandation](#système-de-recommandation)
- [API Endpoints](#api-endpoints)
- [Documentation technique](#documentation-technique)

---

## 🎯 Vue d'ensemble

![image](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white) ![image](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white) ![image](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=Swagger&logoColor=white) ![image](https://img.shields.io/badge/Python-FFD43B?style=for-the-badge&logo=python&logoColor=blue) ![image]( https://img.shields.io/badge/fastapi-109989?style=for-the-badge&logo=FASTAPI&logoColor=white) ![image]( https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)

GamesUP est une plateforme de vente en ligne de jeux de société comprenant :

- **API REST Spring Boot** : Gestion du catalogue de jeux, utilisateurs, commandes
- **API Python FastAPI** : Système de recommandations basé sur le Machine Learning (KNN)
- **Base de données MySQL** : Stockage des données
- **Spring Security** : Authentification JWT avec deux rôles (CLIENT / ADMIN)

Le système permet aux utilisateurs de parcourir un catalogue de jeux, d'effectuer des achats, et de recevoir des recommandations personnalisées basées sur leurs préférences.

---

## 🏗️ Architecture

### Vue globale

```
┌─────────────────────────────────────────────────────────────┐
│                    DOCKER COMPOSE                           │
│                                                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │    MySQL     │  │  Spring API  │  │  Python API  │     │
│  │   (port      │  │  (port       │  │  (port       │     │
│  │    3306)     │  │   9090)      │  │   8000)      │     │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘     │
│         │                 │                 │             │
│         │    Connexion    │   Appel HTTP    │             │
│         │◄────────────────┼────────────────►│             │
└─────────┴─────────────────┴─────────────────┴─────────────┘
```

### Principes de conception

- **Architecture REST** respectant les principes SOLID
- **Séparation des responsabilités** : Controller → Service → Repository
- **Injection de dépendances** via Spring
- **Modèle en couches** (Presentation, Business, Data Access)

---

## 💻 Technologies utilisées

### Backend Spring Boot
- **Java 21**
- **Spring Boot 3.x**
- **Spring Security** (JWT)
- **Spring Data JPA** / Hibernate
- **MySQL 8.0** (production)
- **H2** (tests)
- **Maven**

### API Python
- **Python 3.11**
- **FastAPI**
- **Uvicorn**
- **Scikit-learn** (Machine Learning KNN)
- **Pandas / Numpy**

### DevOps
- **Docker / Docker Compose**
- **Variables d'environnement** (.env)

---

## 🚀 Installation et démarrage

### Prérequis

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (version 20+)
- [Docker Compose](https://docs.docker.com/compose/install/) (version 2+)

**C'est tout !** Pas besoin d'installer Java, Maven, Python ou MySQL.

### Étapes d'installation

```bash
# 1. Cloner le repository
git clone 
cd 

# 2. Créer le fichier .env à partir du template
cp .env.example .env

# 3. (Optionnel) Éditer .env pour personnaliser les valeurs
# Par défaut, les valeurs du .env.example fonctionnent

# 4. Lancer l'application
docker compose up --build
```

### Premier lancement

Au premier démarrage, Docker va :
1. Télécharger les images de base (MySQL, Java, Python) - **~3 minutes**
2. Builder les applications Spring et Python - **~5 minutes**
3. Créer la base de données et les tables
4. Insérer des données de démonstration via `DataInitializer`

**Durée totale estimée :** 5-8 minutes selon votre connexion internet.

### Vérifier que tout fonctionne

Une fois les conteneurs démarrés, vous devriez voir dans les logs :

```
✅ Admin créé : username=admin, password=admin123
✅ Client créé : username=client, password=client123
✅ 3 catégories créées
✅ 2 éditeurs créés
✅ 2 auteurs créés
✅ 2 jeux créés
✅ 2 commandes créées
```

---

## 🌐 Accès aux services

| Service | URL | Description |
|---------|-----|-------------|
| **Spring API** | http://localhost:9090 | API REST principale |
| **Python API** | http://localhost:8000 | API de recommandations |
| **Python API Docs** | http://localhost:8000/docs | Documentation interactive FastAPI |
| **MySQL** | localhost:3306 | Base de données |

### Tests rapides

```bash
# Tester l'API Python
curl http://localhost:8000/
curl http://localhost:8000/health

# Tester l'API Spring (nécessite authentification)
# Voir section "API Endpoints" pour les exemples avec JWT
```

---

## 👥 Comptes par défaut

Des comptes de démonstration sont créés automatiquement au démarrage :

| Rôle | Username | Password | Email |
|------|----------|----------|-------|
| **Administrateur** | `admin` | `admin123` | admin@gamesup.com |
| **Client** | `client` | `client123` | client@gamesup.com |

### Données de démonstration

Le `DataInitializer` crée automatiquement :
- 2 utilisateurs (1 admin + 1 client)
- 3 catégories (Stratégie, Famille, Ambiance)
- 2 éditeurs (Asmodee, Gigamic)
- 2 auteurs (Reiner Knizia, Antoine Bauza)
- 2 jeux (7 Wonders, Azul)
- 2 commandes d'exemple

---

## 🧪 Tests

### Tests Spring Boot

Les tests utilisent **H2 en mémoire**, pas besoin de MySQL.

```bash
# Option 1 : Avec Maven local (si installé)
cd gamesUP
mvn test

# Option 2 : Via Docker (sans installer Maven)
docker run --rm -v $(pwd)/gamesUP:/app -w /app maven:3.9-eclipse-temurin-21 mvn test
```

### Configuration des tests

- **Profil** : `test` (activé automatiquement)
- **Base de données** : H2 en mémoire (`jdbc:h2:mem:testdb`)
- **Configuration** : `src/test/resources/application-test.properties`
- **DataInitializer** : Désactivé en mode test grâce à `@Profile("!test")`

### Rapports de couverture

Les rapports Jacoco sont générés dans : `gamesUP/target/site/jacoco/index.html`

**Note :** Conformément à l'énoncé, seule l'API Spring est testée. L'API Python n'a pas de tests.

---

## 🔐 Sécurité

### Variables d'environnement

**Tous les secrets sont externalisés** dans un fichier `.env` qui n'est **jamais commité** sur Git.

#### Fichiers de sécurité

| Fichier | Description | Git |
|---------|-------------|-----|
| `.env` | Contient les **vrais secrets** | ❌ Ignoré (dans `.gitignore`) |
| `.env.example` | Template avec valeurs fictives | ✅ Commité |
| `application.properties` | Utilise `${VARIABLES}` | ✅ Commité (pas de secrets) |

#### Variables sensibles gérées

- `MYSQL_ROOT_PASSWORD` : Mot de passe root MySQL
- `MYSQL_PASSWORD` : Mot de passe utilisateur MySQL
- `JWT_SECRET` : Clé secrète pour signer les tokens JWT
- `JWT_EXPIRATION` : Durée de validité des tokens

### Spring Security

- **Authentification** : JWT (JSON Web Token)
- **Deux rôles** :
  - `ROLE_CLIENT` : Accès aux jeux, commandes personnelles
  - `ROLE_ADMIN` : Accès complet (gestion utilisateurs, toutes les commandes)
- **Endpoints publics** : `/api/auth/login`, `/api/auth/register`
- **Endpoints protégés** : Tous les autres nécessitent un JWT valide

### Bonne pratiques appliquées

✅ Pas de secrets en dur dans le code  
✅ Utilisateurs non-root dans les conteneurs Docker  
✅ Images Docker multi-stages (optimisation + sécurité)  
✅ Mots de passe hashés avec BCrypt  
✅ Validation des entrées utilisateur avec Bean Validation  
✅ CORS configuré  

---

## 🤖 Système de recommandation

### Architecture

L'API Spring communique avec l'API Python pour obtenir des recommandations personnalisées.

```
Utilisateur → Spring API → Python API (KNN) → Recommandations
```

### Algorithme

**Modèle utilisé :** K-Nearest Neighbors (KNN)

Le système analyse :
- Les notes données par l'utilisateur
- Les notes des utilisateurs similaires
- Les caractéristiques des jeux (catégorie, auteur, éditeur)

### Communication inter-services

L'API Spring envoie les données utilisateur à l'API Python via HTTP :

```java
// Exemple de service Spring
@Service
public class RecommendationService {
    private final RestTemplate restTemplate;
    
    public List getRecommendations(Long userId) {
        String pythonApiUrl = env.getProperty("python.api.url");
        // Appel HTTP vers Python API
        return restTemplate.postForObject(
            pythonApiUrl + "/recommendations",
            userData,
            GameRecommendation[].class
        );
    }
}
```

### Endpoints Python

| Endpoint | Méthode | Description |
|----------|---------|-------------|
| `/` | GET | Informations sur l'API |
| `/health` | GET | Health check |
| `/recommendations` | POST | Génère des recommandations |
| `/retrain` | POST | Réentraîne le modèle |
| `/model/status` | GET | État du modèle ML |

---

## 📡 API Endpoints

### Authentification

```bash
# S'inscrire
POST /api/auth/register
Content-Type: application/json
{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123"
}

# Se connecter
POST /api/auth/login
Content-Type: application/json
{
  "username": "admin",
  "password": "admin123"
}

# Réponse
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "type": "Bearer",
  "username": "admin",
  "role": "ROLE_ADMIN"
}
```

### Jeux (exemples)

```bash
# Lister tous les jeux
GET /api/games
Authorization: Bearer 

# Rechercher des jeux
GET /api/games/search?name=7+Wonders
Authorization: Bearer 

# Créer un jeu (ADMIN uniquement)
POST /api/games
Authorization: Bearer 
Content-Type: application/json
{
  "name": "Catan",
  "description": "Jeu de colonisation",
  "price": 35.99,
  "minPlayers": 3,
  "maxPlayers": 4,
  "playingTime": 90
}
```

### Commandes

```bash
# Mes commandes (CLIENT)
GET /api/purchases/my-purchases
Authorization: Bearer 

# Toutes les commandes (ADMIN)
GET /api/purchases
Authorization: Bearer 
```

### Recommandations

```bash
# Obtenir des recommandations
GET /api/recommendations/{userId}
Authorization: Bearer 
```

---

## 📚 Documentation technique

### Structure du projet

```
gamesup/
├── docker-compose.yml          # Orchestration des services
├── .env.example                # Template des variables
├── .gitignore                  # Fichiers à ignorer
├── README.md                   # Ce fichier
│
├── gamesUP/                    # API Spring Boot
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/gamesUP/
│       │   │   ├── config/         # Configuration Spring
│       │   │   ├── controller/     # Contrôleurs REST
│       │   │   ├── service/        # Logique métier
│       │   │   ├── repository/     # Accès données (JPA)
│       │   │   ├── model/          # Entités JPA
│       │   │   ├── dto/            # Data Transfer Objects
│       │   │   └── security/       # JWT, Spring Security
│       │   └── resources/
│       │       ├── application.properties
│       │       └── application-test.properties
│       └── test/               # Tests unitaires et d'intégration
│
└── ApiPython/                  # API Python FastAPI
    ├── Dockerfile
    ├── requirements.txt
    ├── main.py                 # Point d'entrée FastAPI
    ├── recommendation.py       # Algorithmes ML (KNN)
    └── models.py               # Modèles Pydantic
```

### Principes SOLID appliqués

**S - Single Responsibility Principle**
- Chaque classe a une responsabilité unique
- Exemples : `GameService`, `UserRepository`, `JwtUtil`

**O - Open/Closed Principle**
- Classes ouvertes à l'extension, fermées à la modification
- Utilisation d'interfaces et d'héritage

**L - Liskov Substitution Principle**
- Les sous-classes peuvent remplacer leurs classes parentes
- Respect du contrat des interfaces

**I - Interface Segregation Principle**
- Interfaces spécifiques plutôt qu'une interface générale
- Exemples : `JpaRepository<Game, Long>`

**D - Dependency Inversion Principle**
- Dépendance aux abstractions, pas aux implémentations
- Injection de dépendances via `@Autowired`

### Modèle de données

**Entités principales :**
- `User` (utilisateurs)
- `Game` (jeux)
- `Category` (catégories)
- `Publisher` (éditeurs)
- `Author` (auteurs)
- `Purchase` (commandes)
- `PurchaseLine` (lignes de commande)

**Relations :**
- `Game` → `Category` (Many-to-One)
- `Game` → `Publisher` (Many-to-One)
- `Game` → `Author` (Many-to-Many)
- `Purchase` → `User` (Many-to-One)
- `Purchase` → `PurchaseLine` (One-to-Many)
- `PurchaseLine` → `Game` (Many-to-One)

---

## 🛠️ Commandes utiles

### Docker

```bash
# Démarrer les services
docker compose up

# Démarrer en arrière-plan
docker compose up -d

# Voir les logs
docker compose logs -f

# Voir les logs d'un service spécifique
docker compose logs -f spring-api

# Arrêter les services
docker compose down

# Arrêter ET supprimer les volumes (⚠️ efface la base de données)
docker compose down -v

# Reconstruire les images
docker compose build

# Redémarrer un service spécifique
docker compose restart spring-api
```

### Base de données

```bash
# Se connecter à MySQL
docker exec -it gamesup-mysql mysql -u gamesup_user -p
# Entrer le mot de passe depuis .env

# Une fois connecté
USE gamesUP;
SHOW TABLES;
SELECT * FROM user;
```

---

## 🐛 Dépannage

### Port déjà utilisé

**Erreur :** `address already in use`

**Solution :** Changez le port dans `.env` :
```bash
SERVER_PORT=9091  # Au lieu de 9090
```

### Spring démarre avant MySQL

**Symptôme :** Erreurs de connexion à la base

**Solution :** Attendez 30 secondes. Le healthcheck de MySQL doit passer avant que Spring démarre.

### Réinitialiser complètement

```bash
docker compose down -v  # Supprime tout
docker compose up --build  # Reconstruit et redémarre
```

---

## 📝 Notes pour l'évaluation

### Compétences couvertes

✅ **C.14 - Concevoir une architecture adéquate**
- Architecture REST modulaire
- Principes SOLID respectés
- Séparation des responsabilités

✅ **C.16 - Implémenter un logiciel de qualité**
- Code propre et maintenable
- Gestion des erreurs
- Validation des données

✅ **C.17 - Tester le logiciel et l'application**
- Tests unitaires et d'intégration (Spring)
- Couverture de code (Jacoco)
- Tests de non-régression

✅ **C.18 - Application d'analyse de données / Machine Learning**
- API Python avec algorithme KNN
- Communication Spring ↔ Python
- Système de recommandations fonctionnel

### Sécurité

- Variables d'environnement (pas de secrets dans Git)
- Spring Security + JWT
- Rôles CLIENT / ADMIN
- HTTPS (recommandé en production)

---

## 👨‍💻 Auteur

**Marie Baude**  
ESIEA - Expert Ingénierie du Logiciel (Niveau 7)

---

## 📄 Licence

Ce projet est réalisé dans un cadre pédagogique.