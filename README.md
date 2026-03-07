# GamesUP 
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white) ![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=Swagger&logoColor=white) ![Python](https://img.shields.io/badge/Python-FFD43B?style=for-the-badge&logo=python&logoColor=blue) ![FastAPI](https://img.shields.io/badge/fastapi-109989?style=for-the-badge&logo=FASTAPI&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)


## Présentation

GamesUP est une API REST permettant de gérer un catalogue de jeux de société, des utilisateurs, des commandes et des notations. Elle intègre un système de recommandation personnalisé basé sur un algorithme **KNN**, exposé via une API Python FastAPI distincte.


## Prérequis

- Docker


## Installation et lancement

### 1. Cloner le projet

HTTPS
```bash
git clone https://github.com/MarieBaude/gamesUp.git
```
SSH
```bash
git clone git@github.com:MarieBaude/gamesUp.git
```

### 2. Configurer l'environnement

Créer un fichier .env et copier le contenu de .env.example et le remplir.

- ADMIN_DEFAULT_PASSWORD vous permet de configuer un mot de passe sécurisé pour le compte admin créer par défaut. Les comptes utilisateur voient leur mot de passe en clair dans DataInitializer par gain de temps.

PYTHON_API_URL doit utiliser le nom du service Docker (http://python-api:8000) et non http://localhost:8000 sinon les recommandations ne fonctionneront plus.

### 3. Lancer les services

```bash
docker-compose up --build
```

L'option `--build` est nécessaire au premier lancement.


### 4. Comptes de test disponibles

Au démarrage, des données de test sont automatiquement créées :

| Utilisateur | Mot de passe | Rôle |
|-------------|-------------|------|
| `admin` | *(défini dans `.env`)* | ADMIN |
| `IrisDubois0` | `client123` | CLIENT AVEC RECOMMENDATION |

## Swagger
Une fois démarré : [Swagger de l'API Spring](http://localhost:9090/swagger-ui.html)

## Documentation
Dans le dossier documentaions retrouver :
- Principes SOLID et bonne pratique
- Système de recommandation

### UML
Dans le dossier UML retrouver : 
- Diagramme de classe
- Diagramme d'architecture
- Diagramme de composant
- Diagramme de séquence d'authentification
- Diagramme de séquence de recommendation


## Couverture de test
![](tests/rapportTest.png)

Lancer les tests
```bash
mvn test
```

Généré le rapport de test
```bash
mvn verify
```

Pour le rapport complet, aller dans tests et ouvrir le index.html dans un navigateur.