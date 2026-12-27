# E-commerce Application Deployment

This repository contains a small Vue/Spring Boot/MongoDB shopping-cart application and its Docker Compose and Jenkins configuration. This README focuses on how the application is built, tested, and run.

## Repository map

| Path | Purpose |
| --- | --- |
| [Jenkinsfile](./Jenkinsfile) | Declarative pipeline for frontend tests, backend tests, and Compose deployment |
| [dockcompose.yaml](./dockcompose.yaml) | Application services, ports, MongoDB credentials, and persistent database volume |
| [frontend/Dockerfile](./frontend/Dockerfile) | Builds the Vue app and packages the static output in Nginx |
| [frontend/default.conf](./frontend/default.conf) | Serves the frontend and proxies `/api/` requests to Spring |
| [frontend/package.json](./frontend/package.json) | Frontend scripts and dependencies, including Vitest |
| [frontend/src/views/ProductsView.spec.js](./frontend/src/views/ProductsView.spec.js) | Product-view tests |
| [frontend/src/views/CartView.spec.js](./frontend/src/views/CartView.spec.js) | Cart-view tests |
| [backend/Dockerfile](./backend/Dockerfile) | Builds and runs the Spring Boot application |
| [backend/pom.xml](./backend/pom.xml) | Java version, Spring dependencies, and Maven build configuration |
| [backend/src/main/resources/application.properties](./backend/src/main/resources/application.properties) | Spring application and MongoDB configuration |
| [backend/src/test/java/com/example/backend/controller/CartprodcontrollerTest.java](./backend/src/test/java/com/example/backend/controller/CartprodcontrollerTest.java) | MVC tests for the product and cart API |

## Runtime architecture

```mermaid
flowchart LR
    Browser -->|HTTP :8081| Nginx
    Nginx -->|static files| Vue
    Nginx -->|/api/* to spring:8080| Spring
    Spring -->|mongodb:27017| MongoDB
    MongoExpress -->|mongodb:27017| MongoDB
    Browser -->|HTTP :8082| MongoExpress
```

Compose creates a default private network. Services reach one another by Compose service name and the **container** port:

- Nginx reaches the backend at `spring:8080`.
- Spring and Mongo Express reach MongoDB at `mongodb:27017`.
- The browser visits the host-published Nginx port; it does not resolve Docker service names.

The Vue app uses the same-origin `/api` path by default. Nginx forwards those requests to Spring, so the browser does not need a direct Spring port mapping.

## Compose services

The Compose file is named `dockcompose.yaml`, rather than one of Docker Compose's default filenames. Pass it explicitly with `-f`.

| Service | Build/image | Host port | Role |
| --- | --- | --- | --- |
| `nginx` | Built from `frontend/`, image `shopcart` | `8081` → container `80` | Serves the Vue build and reverse-proxies `/api/` |
| `spring` | Built from `backend/`, image `shopcartspring` | Not published | Spring Boot API on container port `8080` |
| `mongodb` | `mongo` image | Not published | Database on the Compose network at `27017` |
| `mongo-express` | `mongo-express` image | `8082` → container `8081` | Browser-based MongoDB administration UI |

MongoDB stores its data in the named volume `mongodb_data`, mounted at `/data/db`. Recreating containers does not remove this volume. `docker compose down -v` **does** remove it and deletes the persisted database contents.

The Spring URI is configured with Spring Boot's `SPRING_MONGODB_URI` environment variable in Compose and defaults to the `mongodb` service. Keep the Compose service name and URI hostname aligned if either is changed.

The checked-in MongoDB root credentials (`root` / `example`) are development/demo values. Use managed secrets or environment-specific credentials for a real deployment; do not treat these values as production secrets.

## Build and run locally

Requirements: Docker Engine or Docker Desktop with the Compose plugin.

From the repository root:

```sh
docker compose -f dockcompose.yaml config
docker compose -f dockcompose.yaml up -d --build
docker compose -f dockcompose.yaml ps
```

Open:

- Frontend: <http://localhost:8081>
- Mongo Express: <http://localhost:8082>

Useful operations:

```sh
docker compose -f dockcompose.yaml logs -f nginx spring mongodb
docker compose -f dockcompose.yaml up -d --build spring
docker compose -f dockcompose.yaml down
```

Use the first command to inspect startup and database connectivity. MongoDB is not published to the host; connect to it from Compose services using `mongodb:27017`.

## Jenkins pipeline

The [Jenkinsfile](./Jenkinsfile) uses Declarative Pipeline with `agent none` at the pipeline level, assigning an agent per stage:

1. **`frontend-test`** — runs on a Docker agent using the `node` image. In `frontend/`, it runs `npm ci` and `npm test` (Vitest).
2. **`backend-test`** — runs on a Docker agent using `maven:3.9-eclipse-temurin-17`. It runs the Maven wrapper and backend tests. Maven's local repository is redirected to temporary storage for this stage.
3. **`deploy`** — runs with `agent any` and executes `docker compose -f dockcompose.yaml up -d --build`.

### How the Jenkins agents run

The test-stage agents are **Docker containers**, not separately provisioned EC2 worker instances. Jenkins uses the Docker Pipeline integration to run the Node and Maven stage environments as containers on a Jenkins node's Docker daemon. This repository does not define EC2 agent provisioning, EC2 labels, or a separate EC2 worker.

The Docker containers still need a Jenkins executor host underneath them. That host and its Docker daemon are Jenkins infrastructure configured outside this repository. The deployment stage is different: `agent any` selects a regular Jenkins executor, which must have the Docker CLI, the Compose plugin, and access to the Docker daemon used for deployment.

Jenkins must be configured outside this repository with:

- A Jenkins installation capable of running Declarative Pipelines.
- The [Docker Pipeline plugin](https://plugins.jenkins.io/docker-workflow/) for the stage-level Docker agents.
- A Docker-capable Jenkins node for those container agents.
- A deployment executor with Docker Compose access for the `deploy` stage.

The repository does not configure Jenkins job creation, source-control webhooks, credentials, Docker daemon access, image-registry publishing, or remote-host provisioning. The current pipeline builds and starts the Compose services on the deployment executor; it does not push images to a registry.

## Run tests and builds without Jenkins

### Frontend

```sh
cd frontend
npm ci
npm test
npm run build
```

`npm test` runs the Vitest component tests in jsdom. `npm run build` creates the static production bundle consumed by the Nginx image.

### Backend

On macOS/Linux:

```sh
cd backend
./mvnw test
```

On Windows PowerShell:

```powershell
Set-Location backend
.\mvnw.cmd test
```

The backend tests include a Spring MVC slice for the API routes; its service dependencies are mocked, so those route tests do not need a live MongoDB instance.

## Current deployment boundaries

- Compose has no health checks or database-readiness condition. Check Spring's logs if the database is unavailable during startup.
- Nginx serves the frontend and proxies `/api/`; the current Nginx config does not define an SPA history fallback for direct refreshes on client-side routes.
- The Compose deployment is a single-host setup. The file does not configure replicas, rolling releases, backups, TLS termination, or production secret management.

