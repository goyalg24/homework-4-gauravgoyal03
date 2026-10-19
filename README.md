# homework-4 — Spring Boot services on Google App Engine

A Maven/Spring Boot project (Java 17) for an ECU cloud computing course (SENG 6285), deployed to Google App Engine. The source tree contains **two separate Spring Boot applications** that live side by side in the same Maven module:

1. **Quiz app** (`com.google.training.appdev`, entry point `QuizApplication`) — based on Google's "App Dev" training quiz application. It serves an AngularJS client (`src/main/resources/static/`), a Thymeleaf form for adding questions (`/questions/add`), REST endpoints for quizzes (`/api/quizzes`), questions, subjects and textbooks, stores data in Cloud Datastore, and publishes/subscribes to Cloud Pub/Sub via Spring Cloud GCP.
2. **RESTful bots** (`edu.ecu.cs.seng6285.restfulbots`, entry point `RestfulBotsApplication`) — a REST API with `/hello`, CRUD endpoints for `/courses`, `/subjects` and `/textbooks` (plus `/init` routes to seed data), and `/topics/setup` for Pub/Sub topics. It uses Cloud Datastore and Pub/Sub client libraries and exposes OpenAPI docs via springdoc.

The current `pom.xml` (`edu.ecu.cs.seng6285:restful-bots`) and the root `app.yaml` target the RESTful bots app.

## Project structure

```
.
├── pom.xml                     # Maven build (artifact restful-bots-0.0.1-SNAPSHOT)
├── mvnw, mvnw.cmd, .mvn/       # Maven wrapper
├── app.yaml                    # App Engine config (java17, runs target/restful-bots-0.0.1-SNAPSHOT.jar)
├── Dockerfile                  # Container build (see "Known issues")
├── prepare_environment.sh      # Cloud Shell setup script from the Google quiz lab
├── .gcloudignore
└── src
    ├── main
    │   ├── appengine/app.yaml  # Older App Engine config (java11) from the quiz lab
    │   ├── java
    │   │   ├── com/google/training/appdev/          # Quiz app
    │   │   │   ├── QuizApplication.java
    │   │   │   ├── api/  pubsub/  setup/  web/
    │   │   │   └── services/gcp/{datastore,domain}/
    │   │   └── edu/ecu/cs/seng6285/restfulbots/     # RESTful bots app
    │   │       ├── RestfulBotsApplication.java, HelloController.java, OpenAPIConfiguration.java
    │   │       └── api/  datastore/  models/  pubsub/
    │   └── resources
    │       ├── application.properties
    │       ├── logback.xml, logback-spring.xml
    │       ├── static/         # Quiz app AngularJS client
    │       └── templates/new_question.html
    └── test/java/edu/ecu/cs/seng6285/restfulbots/RestfulBotsApplicationTests.java
```

## Setup

Requirements: JDK 17, a Google Cloud project with Datastore and Pub/Sub enabled, and the `gcloud` CLI authenticated (`gcloud auth application-default login`).

Set your project ID in `src/main/resources/application.properties` (`spring.cloud.gcp.project-id`) and, if needed, export it:

```bash
export GOOGLE_CLOUD_PROJECT=<your-project-id>
```

## Usage

Build and run locally (port 8080, or `$PORT`):

```bash
./mvnw clean package
java -jar target/restful-bots-0.0.1-SNAPSHOT.jar
```

Because two `@SpringBootApplication` classes exist, you may need to tell the Spring Boot plugin which one to start, e.g.:

```bash
./mvnw spring-boot:run -Dspring-boot.run.main-class=edu.ecu.cs.seng6285.restfulbots.RestfulBotsApplication
```

Deploy to App Engine (uses the root `app.yaml`):

```bash
./mvnw clean package
gcloud app deploy app.yaml
```

## Known issues

- `Dockerfile` still contains unresolved Git merge-conflict markers: one side runs `target/appdev-0.0.1.jar` (quiz app, Java 8), the other runs `target/*.jar` on Java 17. Pick one before building the image.
- The quiz app imports `org.springframework.cloud.gcp.*` (Spring Cloud GCP Pub/Sub), which is not declared in the current `pom.xml`, so a build of the full source tree may fail until that dependency is added or the quiz app is split out.
- With two main classes, `spring-boot-maven-plugin` repackaging needs an explicit `mainClass`.
