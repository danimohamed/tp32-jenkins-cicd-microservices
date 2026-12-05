# TP 32 — CI/CD avec Jenkins : microservices Spring Boot

Chaîne CI/CD complète : **Jenkins** (pipeline déclaratif) → build **Maven** des microservices
`car` et `client` (Spring Boot + MySQL) → analyse **SonarQube** → déploiement **Docker Compose**
→ vérification via la **gateway nginx**.

## Runtime : microservices déployés

![Runtime](screenshots/01-docker-compose-runtime.png)

## Pipeline Jenkins (#26 — SUCCESS)

![Pipeline](screenshots/04-jenkins-pipeline-success.png)

## SonarQube — service car

![SonarQube car](screenshots/02-sonarqube-car.png)

## SonarQube — service client

![SonarQube client](screenshots/03-sonarqube-client.png)

## Job Jenkins

![Job](screenshots/05-jenkins-job.png)

## Contenu du projet

```text
tp32-jenkins-cicd-microservices
├── car/                     # microservice car (Spring Boot + MySQL, port 8082)
├── client/                  # microservice client (Spring Boot + MySQL, port 8083)
├── deploy/                  # docker-compose, gateway nginx, eureka, init SQL
├── .jenkins-init/           # image Jenkins préconfigurée (plugins, job, SonarQube)
├── Jenkinsfile              # pipeline déclaratif
└── jenkins-compose.yml      # Jenkins sous Docker
```

## Exécution

```bash
docker compose --project-name tp32jenkins -f jenkins-compose.yml up -d --build   # Jenkins : http://localhost:8090
docker compose -f deploy/docker-compose.yml up -d --build                        # microservices + gateway
curl http://localhost:8081/cars
curl http://localhost:8081/clients
```
