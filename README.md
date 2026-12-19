# TP 32 — CI/CD Jenkins, GitHub, SonarQube, Docker Compose et Ngrok

Mise en place d'une chaîne CI/CD complète pour deux microservices Spring Boot : le code est poussé sur GitHub, Jenkins récupère le dépôt, construit les services, les analyse avec SonarQube et les déploie via Docker Compose derrière une gateway Nginx. Ngrok expose Jenkins pour recevoir les webhooks GitHub.

## Aperçu

| Pipeline Jenkins (#26 — SUCCESS) | Gateway : API en direct |
| --- | --- |
| ![Pipeline](screenshots/01-jenkins-build.png) | ![Gateway](screenshots/02-gateway-api.png) |

![Docker Compose](screenshots/03-docker-compose-ps.png)

Analyse SonarQube (Quality Gate `Passed`, note A sur toutes les catégories) :

| Service Car | Service Client |
| --- | --- |
| ![SonarQube Car](screenshots/02-sonarqube-car.png) | ![SonarQube Client](screenshots/03-sonarqube-client.png) |

## Architecture

```mermaid
flowchart LR
    Dev[Developeur] -- git push --> GH[(GitHub)]
    GH -- webhook --> NG[Ngrok] --> J[Jenkins :8090]
    J -- Jenkinsfile --> Build[Build Maven car / client]
    Build --> SQ[SonarQube :9999]
    J --> DC[docker compose up]
    DC --> GW[Gateway Nginx :8081]
    GW --> Car[car :8082]
    GW --> Cli[client :8083]
    Car --> DB[(MySQL :3306)]
    Cli --> DB
    DC --> EU[Eureka UI :8762]
```

## Microservices et ports

| Composant | Image / Techno | Port hôte | Rôle |
| --- | --- | --- | --- |
| `tp32-car` | `tp32/car:1.0.0` — Spring Boot 3.3.5 / Java 21 | **8084** → 8082 | API `/cars` |
| `tp32-client` | `tp32/client:1.0.0` — Spring Boot 3.3.5 / Java 21 | **8086** → 8083 | API `/clients` |
| `tp32-gateway` | `nginx:alpine` | **8081** → 80 | Reverse proxy `/cars`, `/clients`, `/actuator/health` |
| `tp32-mysql` | `mysql:8.0` | **3311** → 3306 | Bases `car_db` et `client_db` |
| `tp32-eureka` | `nginx:alpine` (page statique) | **8762** → 80 | Registre Eureka |
| `tp32-sonarqube` | `sonarqube:lts-community` | **9999** → 9000 | Analyse qualité |
| `tp32-jenkins` | `tp32/jenkins:1.0.0` (LTS + JDK 21) | **8090** → 8080 | Serveur CI/CD |

## Pipeline Jenkins

Le `Jenkinsfile` (Pipeline déclarative, référencé depuis GitHub dans le job `tp32-cicd-microservices`) exécute :

1. **Checkout SCM** puis **Cloner le depot** — récupération explicite des sources depuis GitHub.
2. **Build and SonarQube Analysis** (en `parallel`) :
   - **Car Service** → `Build Car Service` + `SonarQube Analysis Car Service`
   - **Client Service** → `Build Client Service` + `SonarQube Analysis Client Service`
   - **Gateway Service** → validation de la configuration Nginx
   - **Eureka Server** → vérification du registre
3. **Docker Compose** — `docker compose up -d --build` puis `docker compose ps`.
4. **Verification** — appel de `/actuator/health`, `/cars` et `/clients` sur la gateway.
5. **Post Actions** — message de succès ou d'échec.

## Exécution

```bash
# 1. SonarQube
docker compose -f sonarqube/sonarqube-compose.yml up -d

# 2. Microservices, gateway et base de données
docker compose -f deploy/docker-compose.yml up -d --build

# 3. Jenkins
docker compose -f jenkins-compose.yml up -d --build
```

Accès :

- Gateway : <http://localhost:8081/cars> et <http://localhost:8081/clients>
- Jenkins : <http://localhost:8090> (utilisateur `mohameddani`)
- SonarQube : <http://localhost:9999>
- Eureka : <http://localhost:8762>

Exposer Jenkins à GitHub avec Ngrok pour déclencher la pipeline sur chaque push :

```bash
ngrok http 8090
# puis dans GitHub > Settings > Webhooks :
#   Payload URL : https://<sous-domaine-ngrok>/github-webhook/
#   Content type : application/json
#   Event        : Just the push event
```

## Vérification

```bash
docker compose -f deploy/docker-compose.yml ps
docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}"
curl http://localhost:8081/actuator/health
```


## Déclenchement automatique

Le job Jenkins 	p32-cicd-microservices est configuré avec **Poll SCM** (* * * * *) : à chaque git push sur main, Jenkins détecte le nouveau commit et lance automatiquement le pipeline.
