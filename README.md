# PingWatch

A website and API uptime monitor built with Spring Boot. PingWatch checks URLs on a schedule, stores response
times and status codes, shows uptime history in a dashboard and sends an email when a site goes down or recovers.

![CI/CD](https://github.com/AntoniaGeorgia/PingWatch/actions/workflows/ci.yml/badge.svg)

## Features

- Scheduled HTTP checks for each monitor, with a configurable interval (30 s to 1 h)
- Stored check history: status code, response time and error message
- Uptime percentage and average response time for the last 24 hours
- Web dashboard with a response time chart for every monitor
- Email alerts after 3 failed checks in a row, and when the site recovers
- REST API with validation and RFC 7807 error responses
- Database migrations with Flyway
- Unit and web layer tests, CI/CD with GitHub Actions, Docker image and deployment to Azure Container Apps

## Tech stack

Java 21, Spring Boot 3, Spring Data JPA, Thymeleaf, Chart.js, PostgreSQL, Flyway, Docker,
JUnit 5, Mockito, GitHub Actions, Azure Container Apps

## How it works

```
Scheduler (every 10 s)
   └─ CheckRunner: finds monitors whose interval has passed
        ├─ HttpUrlChecker: sends the HTTP request and measures the response time
        ├─ CheckRecorder: saves the result and updates the monitor status
        └─ AlertService: sends an email when the status changes to DOWN or back to UP
```

A monitor is marked **DOWN** after 3 failed checks in a row, so a single slow response does not trigger an alert.
Any response with a status code from 200 to 399 counts as up.

## Running locally

Requirements: Java 21 and Docker.

```bash
docker compose up -d      # starts PostgreSQL on port 5440
./gradlew bootRun         # on Windows: .\gradlew.bat bootRun
```

- Dashboard: http://localhost:8090
- API examples: [requests.http](requests.http)
- Tests: `./gradlew test`

## API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/monitors` | List monitors |
| GET | `/api/monitors/{id}` | Get a monitor |
| POST | `/api/monitors` | Create a monitor (`name`, `url`, optional `intervalSeconds`, default 60) |
| DELETE | `/api/monitors/{id}` | Delete a monitor and its history |
| GET | `/api/monitors/{id}/checks?limit=50` | Latest check results |
| GET | `/api/monitors/{id}/stats?hours=24` | Uptime and average response time |
| GET | `/actuator/health` | Service health |

## Configuration

All settings can be overridden with environment variables.

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5440/pingwatch` | Database URL |
| `DB_USER` / `DB_PASSWORD` | `pingwatch` / `pingwatch` | Database credentials |
| `PORT` | `8090` | HTTP port |
| `ALERT_EMAIL_TO` | empty (alerts only logged) | Address that receives alerts |
| `ALERT_EMAIL_FROM` | `pingwatch@localhost` | Sender address |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT` | not set | SMTP server, for example `smtp.gmail.com` and `587` |
| `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | not set | SMTP credentials (for Gmail, use an app password) |
| `PINGWATCH_TIMEZONE` | `Europe/Bucharest` | Time zone used in the dashboard and emails |

## Deployment

The CI/CD pipeline runs the tests on every push, publishes a Docker image to GitHub Container Registry and,
once Azure is configured, deploys it to Azure Container Apps. See [DEPLOY.md](DEPLOY.md).
