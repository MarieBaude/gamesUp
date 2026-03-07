# GamesUP 
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white) ![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=Swagger&logoColor=white) ![Python](https://img.shields.io/badge/Python-FFD43B?style=for-the-badge&logo=python&logoColor=blue) ![FastAPI](https://img.shields.io/badge/fastapi-109989?style=for-the-badge&logo=FASTAPI&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)


## Présentation

GamesUP est une API REST permettant de gérer un catalogue de jeux de société, des utilisateurs, des commandes et des notations. Elle intègre un système de recommandation personnalisé basé sur un algorithme **KNN (K-Nearest Neighbors)**, exposé via une API Python FastAPI distincte.

Le projet est composé de trois services :

- **API Spring Boot** — API REST principale (catalogue, utilisateurs, commandes, notations, sécurité JWT)
- **API Python FastAPI** — Système de recommandation ML (KNN)
- **MySQL** — Base de données relationnelle

---

## Prérequis

- [Docker](https://www.docker.com/) et Docker Compose installés
- Ports disponibles : `8080` (Spring), `8000` (Python), `3306` (MySQL)

---

## Installation et lancement

### 1. Cloner le projet

```bash
git clone <url-du-repo>
cd GamesUp
```

### 2. Configurer l'environnement

Copier le fichier d'exemple et remplir les valeurs :

```bash
cp .env.example .env
```

Ouvrir `.env` et renseigner chaque variable (voir section [Configuration](#configuration) ci-dessous).

### 3. Lancer les services

```bash
docker-compose up --build
```

L'option `--build` est nécessaire au premier lancement ou après toute modification du code.

Une fois démarré :
- API Spring + Swagger : [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- API Python + docs : [http://localhost:8000/docs](http://localhost:8000/docs)

### 4. Comptes de test disponibles

Au démarrage, des données de test sont automatiquement créées :

| Utilisateur | Mot de passe | Rôle |
|-------------|-------------|------|
| `admin` | *(défini dans `.env`)* | ADMIN |
| `IrisDubois0` | `client123` | CLIENT |
| `GraceRichard1` | `client123` | CLIENT |
| `GraceRobert2` | `client123` | CLIENT |
| `BobBernard3` | `client123` | CLIENT |
| `BobRobert4` | `client123` | CLIENT |

> Les clients `IrisDubois0` à `BobRobert4` ont des notes en base cohérentes avec le modèle KNN. Se connecter avec l'un d'eux pour tester les recommandations.

---

## Configuration

Le fichier `.env` contient toutes les variables d'environnement nécessaires. Voici leur description :

```env
# ── Base de données ──────────────────────────────────────
MYSQL_ROOT_PASSWORD=changeme_root_password      # Mot de passe root MySQL
MYSQL_DATABASE=gamesUP                          # Nom de la base de données
MYSQL_USER=changeme_user                        # Utilisateur MySQL
MYSQL_PASSWORD=changeme_user_password           # Mot de passe utilisateur MySQL
MYSQL_HOST=mysql                                # Nom du service MySQL (ne pas modifier)
MYSQL_PORT=3306                                 # Port MySQL

# ── API Spring ───────────────────────────────────────────
SERVER_PORT=8080                                # Port de l'API Spring

# ── Sécurité JWT ─────────────────────────────────────────
JWT_SECRET=changeme_jwt_secret_here             # Secret JWT (générer avec : openssl rand -base64 64)
JWT_EXPIRATION=2592000000                       # Durée de validité du token en ms (30 jours)

# ── API Python ───────────────────────────────────────────
PYTHON_API_URL=http://gamesup-python:8000       # URL interne Docker — NE PAS mettre localhost
PYTHON_API_PORT=8000                            # Port de l'API Python

# ── Compte admin par défaut ──────────────────────────────
ADMIN_DEFAULT_PASSWORD=change_me_before_start   # Mot de passe du compte admin créé au démarrage
```

> ⚠️ **Important** : `PYTHON_API_URL` doit obligatoirement utiliser le nom du conteneur Docker (`http://gamesup-python:8000`) et **non** `http://localhost:8000`. Dans le réseau Docker interne, les conteneurs communiquent par leur nom de service. Utiliser `localhost` depuis le conteneur Spring pointerait vers lui-même et non vers l'API Python.

> ⚠️ **Sécurité** : Ne jamais committer le fichier `.env` en production. Le fichier `.env.example` est fourni à titre d'exemple uniquement.

---

## Structure du projet

```
GamesUp/
├── docker-compose.yml          # Orchestration des services
├── .env.example                # Template de configuration
├── gamesUP/                    # API Spring Boot
│   ├── src/
│   │   ├── main/java/com/gamesUP/
│   │   │   ├── config/         # Configuration (Security, OpenAPI, DataInitializer)
│   │   │   ├── controller/     # Contrôleurs REST
│   │   │   ├── dto/            # Objets de transfert de données
│   │   │   ├── model/          # Entités JPA
│   │   │   ├── repository/     # Repositories Spring Data
│   │   │   └── service/        # Logique métier
│   │   └── test/               # Tests unitaires et d'intégration
│   └── Dockerfile
└── ApiPython/                  # API Python FastAPI
    ├── main.py                 # Routes FastAPI
    ├── recommendation.py       # Logique de recommandation
    ├── ml_model.py             # Modèle KNN
    ├── data_loader.py          # Chargement des données CSV
    ├── models.py               # Modèles Pydantic
    ├── generate_data.py        # Génération de données synthétiques
    ├── data/                   # Données CSV d'entraînement
    └── Dockerfile
```

---

## Fonctionnalités principales

- Gestion du catalogue de jeux (CRUD) avec catégories, éditeurs et auteurs
- Inscription et authentification via JWT
- Deux rôles : `CLIENT` et `ADMIN`
- Gestion des commandes et des lignes de commande
- Système de notation des jeux (1 note par utilisateur par jeu)
- Recherche de jeux
- Recommandations personnalisées via KNN (algorithme de filtrage collaboratif)

---

## Authentification

L'API utilise des tokens JWT. Pour accéder aux routes protégées :

1. Appeler `POST /api/auth/login` avec `username` et `password`
2. Récupérer le `token` dans la réponse
3. L'inclure dans le header de chaque requête : `Authorization: Bearer <token>`

Dans Swagger, cliquer sur le bouton **Authorize** en haut à droite et coller le token.

---

## Relancer sans rebuild

Si seule la configuration `.env` a changé (pas de modification de code) :

```bash
docker-compose up
```

Si du code a été modifié :

```bash
docker-compose up --build
```

Pour tout arrêter et supprimer les conteneurs :

```bash
docker-compose down
```

Pour également supprimer les données MySQL :

```bash
docker-compose down -v
```

---

## Tests
![](tests/rapportTest.png)

Pour le rapport complet, aller dans tests et ouvrir le index.html dans un navigateur