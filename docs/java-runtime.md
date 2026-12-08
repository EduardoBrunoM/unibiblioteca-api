# Java runtime

The UniBiblioteca API targets Java 25 (LTS).

## Local development

Install a Java 25 JDK and select it as `JAVA_HOME`. The Maven Wrapper uses the
project's pinned Maven distribution:

```powershell
.\mvnw.cmd clean test
```

```sh
./mvnw clean test
```

## Container

The multi-stage `Dockerfile` builds and runs the API on Eclipse Temurin 25
(`25-jdk-alpine` for the build stage and `25-jre-alpine` for runtime). Build
and start the API with Docker Compose:

```sh
docker compose up --build
```
