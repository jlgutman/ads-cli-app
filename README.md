# ADS Dental Surgery Management System

Command-line application for managing appointments at Adventist Dental Surgeries (ADS), LLC.

## Runtime Requirement

**Java 25** (or later)

Verify your version:
```bash
java -version
```

## Build

```bash
mvn package
```

This produces `target/ads-cli-app-1.0.0.jar` (fat JAR with all dependencies bundled).

## Run

```bash
java -jar target/ads-cli-app-1.0.0.jar
```

On startup the application automatically prints:
1. All appointments in JSON format, sorted by date/time **descending**
2. Quarterly upcoming appointments in JSON format, sorted by date/time **ascending**

It then presents an interactive menu for Office Clerks, Dentists, Patients, and Directors.

## Docker

```bash
docker build -t ads-cli-app .
docker run -it ads-cli-app
```

## Public Source code and Image Repositories

GitHub: [https://github.com/jlgutman/ads-cli-app](https://github.com/jlgutman/ads-cli-app)

Docker Hub: [https://hub.docker.com/r/jlgutman/ads-cli-app](https://hub.docker.com/r/jlgutman/ads-cli-app)

## Diagrams
![System Context Diagram](diagrams/systemcontextdiagram.webp)

![Use Case Diagram](diagrams/usecasediagram.webp)

![User Stories](diagrams/userstories.webp)

![Class Diagram](diagrams/classdiagram.webp)

![Solution Architecture Diagram](diagrams/solutionarchitecturediagram.webp)