# JobBoard — Communication synchrone avec Eureka et OpenFeign

**Atelier 3 — Architecture Web Distribuée**


## Architecture

| Service | Port | Rôle |
|---|---:|---|
| Eureka Server | `8761` | Registre de découverte des services |
| CANDIDAT | `8081` | Gestion et consultation des candidats |
| JOB | `8082` | Gestion et consultation des offres d'emploi |
| CANDITATURE | `8085` | Gestion des candidatures et orchestration des appels Feign |



## Fonctionnalités et endpoints

**URL de base :** `http://localhost:8085`

| Méthode | Endpoint | Fonction | Succès |
|---|---|---|---|
| `POST` | `/candidature/applications` | Créer une candidature | `201 Created` |
| `GET` | `/candidature/applications` | Lister les candidatures | `200 OK` |
| `GET` | `/candidature/applications/{id}` | Consulter une candidature enrichie avec CANDIDAT et JOB | `200 OK` |
| `GET` | `/candidature/applications?candidateId=1` | Filtrer par candidat | `200 OK` |
| `GET` | `/candidature/applications?jobId=1` | Filtrer par offre | `200 OK` |
| `PUT` | `/candidature/applications/{id}` | Modifier la motivation ou la date | `200 OK` |
| `DELETE` | `/candidature/applications/{id}` | Supprimer une candidature | `204 No Content` |







## Captures d'écran demandées

Les images sont conservées dans le répertoire [`images/`](images/).

### 1. Dashboard Eureka — CANDIDAT, JOB et CANDITATURE

**À ajouter :** placer la capture du dashboard montrant les trois services **UP** dans `screenshots/eureka-dashboard.png`.

<p align="center">
  <img src="images/eureka-dashboard.png" alt="Dashboard Eureka - JobBoard" width="900">
</p>

### 2. POST réussi — 201 Created

**À ajouter :** placer la capture Postman montrant le `POST /candidature/applications` avec le statut **201 Created** dans `screenshots/post-201.png`.

<p align="center">
  <img src="images/post-application.png" alt="POST " width="900">
</p>

### 3. POST en doublon — 409 Conflict

Capture réelle de Postman montrant `POST /candidature/applications` et la réponse **409 Conflict** :


<p align="center">
  <img src="images/post-conflit.png" alt="POST " width="900">
</p>

