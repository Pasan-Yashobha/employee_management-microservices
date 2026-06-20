# Employee Management Microservices

A Spring Boot microservices project built to learn and demonstrate core microservices architecture patterns: service discovery, centralized configuration, API gateway routing, inter-service communication, fault tolerance, and distributed tracing.

> 🎓 **Learning Project** : This project was built to practice Spring Cloud and microservices concepts. It is not production-hardened, but it demonstrates real, working implementations of the patterns below.

---

## Architecture

```
                              ┌─────────────────────┐
                              │   Client / Postman   │
                              └──────────┬───────────┘
                                         │
                                         ▼
                              ┌─────────────────────┐
                              │     API Gateway      │   :9191
                              │  (Spring Cloud GW)   │
                              └──────────┬───────────┘
                                         │  routes by path
                  ┌──────────────────────┼──────────────────────┐
                  ▼                      ▼                      ▼
        ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
        │ Employee Service │  │Department Service │  │Organization Svc  │
        │  /api/employees  │─▶│ /api/departments  │  │ /api/organizations│
        └────────┬─────────┘  └──────────┬────────┘  └────────┬─────────┘
                  │  WebClient calls               │                    │
                  └─────────────────────────────────┼────────────────────┘
                                                      ▼
                              ┌─────────────────────────────────┐
                              │      Eureka Service Registry      │  :8761
                              └─────────────────────────────────┘
                              ┌─────────────────────────────────┐
                              │         Config Server             │  :8888
                              │   (reads config from GitHub)      │
                              └─────────────────────────────────┘
                              ┌──────────────┐   ┌──────────────┐
                              │   RabbitMQ    │   │    Zipkin     │
                              │  (config bus) │   │  (tracing)    │
                              └──────────────┘   └──────────────┘
```

Every business service registers with **Eureka**, fetches its configuration from the **Config Server**, and is reachable only through the **API Gateway**. Configuration changes are pushed live to all services via **Spring Cloud Bus** over **RabbitMQ**, and every request is traced end-to-end with **Zipkin**.

---

## Services

| Service | Port | Responsibility                                                                |
|---|---|-------------------------------------------------------------------------------|
| **service-registry** | `8761` | Eureka server - service discovery for all other services                      |
| **config-server** | `8888` | Centralized configuration, sourced from a Git repository                      |
| **api-gateway** | `9191` | Single entry point; routes requests to the correct backend service            |
| **department-service** | dynamic | Manages Department data (own MySQL database)                                  |
| **organization-service** | dynamic | Manages Organization data (own MySQL database)                                |
| **employee-service** | dynamic | Manages Employee data; aggregates Department + Organization data per employee |

---

## Tech Stack

- **Java 25**
- **Spring Boot 4** / **Spring Cloud 2025.1.1**
- **Spring Cloud Netflix Eureka** - service discovery
- **Spring Cloud Config Server** - centralized configuration (Git-backed)
- **Spring Cloud Gateway (WebMVC)** - API gateway & routing
- **Spring Cloud OpenFeign** / **WebClient** - inter-service communication
- **Resilience4j** - circuit breaker & retry (fault tolerance)
- **Spring Cloud Bus + RabbitMQ** - dynamic configuration refresh
- **Micrometer + Zipkin (Brave)** - distributed tracing
- **Spring Data JPA + MySQL** - persistence (one database per service)
- **Lombok**

---

## Prerequisites

Before running this project, make sure you have:

- **Java 25 JDK**
- **Maven 3.9+**
- **MySQL** running locally (`localhost:3306`)
- **RabbitMQ** running locally (`localhost:5672`) - used for dynamic config refresh
- **Zipkin** running locally (`localhost:9411`) - used for distributed tracing
  ```bash
  docker run -d -p 9411:9411 openzipkin/zipkin
  ```
- A **GitHub config repository** containing the `.properties` files for each service (referenced by `config-server`)

> Each business service creates its own MySQL database automatically on first run via `createDatabaseIfNotExist=true`.

---

## Project Structure

```
EmployeeManagementMicroservices/
├── service-registry/         # Eureka server
├── config-server/            # Centralized config server
├── api-gateway/              # Spring Cloud Gateway
├── department-service/       # Department CRUD + own DB
├── organization-service/     # Organization CRUD + own DB
└── employee-service/         # Employee CRUD + aggregates other services
```

---

## Running the Project

Services **must** be started in this order, since each depends on the one before it being available:

1. **service-registry** - start first; this is the discovery server every other service registers with
   ```bash
   cd service-registry
   mvn spring-boot:run
   ```
   Verify it's running: http://localhost:8761

2. **config-server** - start second; other services fetch their configuration from here at startup
   ```bash
   cd config-server
   mvn spring-boot:run
   ```

3. Start the remaining services (any order):
   ```bash
   cd department-service   && mvn spring-boot:run
   cd organization-service && mvn spring-boot:run
   cd employee-service     && mvn spring-boot:run
   cd api-gateway          && mvn spring-boot:run
   ```

4. Confirm all services appear in the **Eureka dashboard**: http://localhost:8761

All client requests should go through the **API Gateway** at `http://localhost:9191`.

---

## API Endpoints

All requests go through the gateway at `http://localhost:9191`.

### Department Service
| Method | Endpoint |
|---|---|
| `POST` | `/api/departments/save` |
| `GET`  | `/api/departments/get-department-by-id?department-id={id}` |
| `GET`  | `/api/departments/get-department-by-code/{department-code}` |

### Organization Service
| Method | Endpoint |
|---|---|
| `POST` | `/api/organizations` |
| `GET`  | `/api/organizations/{code}` |

### Employee Service
| Method | Endpoint                                                                                                                   |
|---|----------------------------------------------------------------------------------------------------------------------------|
| `POST` | `/api/employees/save`                                                                                                      |
| `GET`  | `/api/employees/{id}` - returns a composite response with employee, department, **and** organization data in a single call |

---

## Configuration Management

All service configuration (database URLs, ports, RabbitMQ/Zipkin settings) lives in a separate **GitHub repository** ( https://github.com/Pasan-Yashobha/Configuration-Server-SBA-Repo ) read by `config-server`. Each service only needs `spring.application.name` and the config server address locally:

```properties
spring.application.name=DEPARTMENT-SERVICE
spring.config.import=optional:configserver:http://localhost:8888
```

### Live config refresh (no restart required)

1. Update a property in the GitHub config repo (e.g. `spring.boot.message`)
2. Trigger a refresh on any one service:
   ```bash
   curl -X POST http://localhost:8888/actuator/busrefresh
   ```
3. Spring Cloud Bus broadcasts the change to all services over RabbitMQ
4. Beans annotated with `@RefreshScope` pick up the new value immediately

---

## Fault Tolerance

`employee-service` calls `department-service` and `organization-service` over HTTP. To prevent cascading failures, it uses **Resilience4j**:

- **Retry** - retries a failed call up to 5 times with a 10s wait between attempts
- **Circuit Breaker** *(configured, available as an alternative to Retry)* - opens the circuit after a 50% failure rate over the last 10 calls, then probes recovery automatically
- **Fallback method** - if all retries fail, employee-service still returns the employee's own data with a default placeholder department, rather than failing the entire request

---

## Distributed Tracing

Every request is tagged with a `traceId`/`spanId` that propagates across all services. View full request traces (gateway → employee-service → department-service / organization-service) in the **Zipkin UI**:

```
http://localhost:9411
```

---

## Notes / Known Limitations

This project was built for learning purposes, so a few things are intentionally left as-is to keep the focus on the microservices patterns themselves:

- Some inter-service calls use hardcoded URLs (`localhost:8080`, `localhost:8083`) instead of Eureka-resolved `lb://SERVICE-NAME` calls
- A couple of lookup methods don't null-check before use (e.g. `getDepartmentByCode`)
- Both **WebClient**, **RestTemplate**, and **OpenFeign** implementations exist side-by-side (commented in/out) to compare approaches
- No authentication/authorization layer is implemented yet

---

## Future Improvements

- [ ] Replace hardcoded service URLs with Eureka-based load balancing (`lb://`)
- [ ] Add JWT-based security across the gateway and services
- [ ] Switch fully to OpenFeign for inter-service calls
- [ ] Add centralized logging (ELK stack)
- [ ] Containerize all services with Docker Compose

---

