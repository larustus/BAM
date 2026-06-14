# Building Access Management

A learning project that models a Building Access Management system with simple local microservices.

## Applications

| Application | Type | Port | Database |
| --- | --- | --- | --- |
| `api-gateway` | Spring Cloud Gateway | `8080` | none |
| `user-manager` | Spring Boot REST API | `8081` | `Usermanager` |
| `building-manager` | Spring Boot REST API | `8082` | `Buildingmanager` |
| `access-control` | Spring Boot REST API | `8083` | `Accesscontrol` |
| `bam-ui` | React + Vite frontend | `5173` local, `3000` Docker | none |

The frontend calls only the API Gateway through `/api`.

## Requirements

- Java 21
- Gradle
- Node.js and npm
- MySQL
- Docker or Docker Desktop

## Run With Docker Compose

Start the full stack:

```bash
docker compose up --build
```

Docker Compose starts:

- MySQL 8
- ActiveMQ
- `user-manager`
- `building-manager`
- `access-control`
- `api-gateway`
- `bam-ui`

Access points:

- UI: `http://localhost:3000`
- API Gateway: `http://localhost:8080`
- ActiveMQ console: `http://localhost:8161`
- ActiveMQ login: `admin/admin`
- MySQL: `localhost:3306`, user `root`, password `password`

Stop containers:

```bash
docker compose down
```

Stop containers and remove the MySQL volume:

```bash
docker compose down -v
```

Check logs:

```bash
docker compose logs -f
```

Check one service:

```bash
docker compose logs -f access-control
```

## Run Locally With Gradle And npm

For local development without Dockerized services, start MySQL yourself and create the databases:

```sql
CREATE DATABASE Usermanager;
CREATE DATABASE Buildingmanager;
CREATE DATABASE Accesscontrol;
```

Start ActiveMQ locally. You can use this Compose service and leave the rest of the stack stopped:

```bash
docker compose up -d activemq
```

ActiveMQ is available locally at:

- Broker URL: `tcp://localhost:61616`
- Web console: `http://localhost:8161`
- Username/password: `admin/admin`

The Spring services use these messaging topics:

- `bam.user.created`
- `bam.locations.changed`

The service configuration currently uses:

```properties
spring.datasource.username=root
spring.datasource.password=password
```

Update each service's `src/main/resources/application.properties` file if your local MySQL credentials are different.

Run each command from the project root unless noted otherwise.

1. Start `user-manager`.

```bash
gradle :user-manager:bootRun
```

2. Start `building-manager`.

```bash
gradle :building-manager:bootRun
```

3. Start `access-control`.

```bash
gradle :access-control:bootRun
```

4. Start `api-gateway`.

```bash
gradle :api-gateway:bootRun
```

5. Start `bam-ui`.

```bash
cd bam-ui
npm install
npm run dev
```

Open the UI at `http://localhost:5173`.

The Vite dev server proxies `/api` to `http://localhost:8080`.

## Useful Gateway Routes

- `GET /api/users`
- `POST /api/users`
- `POST /api/users/import-from-hr`
- `POST /api/users/{id}/badges`
- `GET /api/badges/{badgeNumber}`
- `GET /api/buildings`
- `POST /api/buildings`
- `PUT /api/buildings/{id}`
- `POST /api/buildings/{id}/locations`
- `PUT /api/locations/{id}`
- `POST /api/buildings/{id}/turnstiles`
- `GET /api/turnstiles/{id}`
- `PUT /api/turnstiles/{id}`
- `POST /api/permissions`
- `GET /api/permissions/user/{userId}`
- `POST /api/access/check`
- `GET /api/access-attempts`

## Test Messaging

After ActiveMQ and the services are running, either locally or with Docker Compose:

1. Create a user or import users from HR.

```bash
curl -X POST http://localhost:8080/api/users/import-from-hr
```

`user-manager` publishes a JSON event to `bam.user.created`, and `access-control` should log:

```text
Received user event in access-control: ...
```

2. Create or update building data.

```bash
curl -X POST http://localhost:8080/api/buildings \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"HQ\",\"address\":\"1 Main Street\"}"
```

```bash
curl -X PUT http://localhost:8080/api/buildings/1 \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"HQ North\",\"address\":\"1 Main Street\"}"
```

`building-manager` publishes a JSON event to `bam.locations.changed`, and `access-control` should log:

```text
Received location data changed event in access-control: ...
```

## Access Check Flow

`POST /api/access/check` accepts:

```json
{
  "badgeNumber": "BADGE-1001",
  "buildingId": 1,
  "locationId": 1,
  "turnstileId": 1
}
```

The `access-control` service then:

1. Calls `user-manager` to verify the badge exists and is active.
2. Calls `building-manager` to verify the turnstile exists, is active, and matches the building/location.
3. Checks for an active permission for the user, building, and location.
4. Saves an `AccessAttempt`.
5. Returns a granted/denied result with a reason.

## Later Additions

Kubernetes, Jenkins, Keycloak, and application security are intentionally left out for now so this version stays focused on local development, Docker Compose, REST boundaries, databases, messaging, and API Gateway routing.
