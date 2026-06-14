# Building Access Management

A learning project that models a Building Access Management system with simple local microservices.

## Applications

| Application | Type | Port | Database |
| --- | --- | --- | --- |
| `api-gateway` | Spring Cloud Gateway | `8080` | none |
| `user-manager` | Spring Boot REST API | `8081` | `Usermanager` |
| `building-manager` | Spring Boot REST API | `8082` | `Buildingmanager` |
| `access-control` | Spring Boot REST API | `8083` | `Accesscontrol` |
| `bam-ui` | React + Vite frontend | `5173` | none |

The frontend calls only the API Gateway at `http://localhost:8080/api`.

## Requirements

- Java 21
- Gradle
- Node.js and npm
- MySQL

## Create MySQL Databases

```sql
CREATE DATABASE Usermanager;
CREATE DATABASE Buildingmanager;
CREATE DATABASE Accesscontrol;
```

The service configuration currently uses:

```properties
spring.datasource.username=root
spring.datasource.password=password
```

Update each service's `src/main/resources/application.properties` file if your local MySQL credentials are different.

## Startup Order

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

## Useful Gateway Routes

- `GET /api/users`
- `POST /api/users`
- `POST /api/users/import-from-hr`
- `POST /api/users/{id}/badges`
- `GET /api/badges/{badgeNumber}`
- `GET /api/buildings`
- `POST /api/buildings`
- `POST /api/buildings/{id}/locations`
- `POST /api/buildings/{id}/turnstiles`
- `GET /api/turnstiles/{id}`
- `POST /api/permissions`
- `GET /api/permissions/user/{userId}`
- `POST /api/access/check`
- `GET /api/access-attempts`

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

Docker, Kubernetes, Jenkins, Keycloak, and ActiveMQ are intentionally left out for now so the first version stays focused on local development, REST boundaries, databases, and API Gateway routing.
