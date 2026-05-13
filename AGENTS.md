# Repository Guidelines

## Project Structure & Module Organization

This is a Java 21 Spring Boot Maven project. Application code lives under `src/main/java/org/example/audio`, with `AudioApplication.java` as the Spring Boot entry point. Runtime configuration belongs in `src/main/resources`, currently `application.properties`. Tests mirror the main package structure under `src/test/java/org/example/audio`. Keep new packages below `org.example.audio` unless the project group ID changes.

## Build, Test, and Development Commands

Use the Maven wrapper so contributors run the same Maven version without a local install:

- `.\mvnw.cmd spring-boot:run` starts the application locally on Windows.
- `./mvnw spring-boot:run` starts the application on Unix-like shells.
- `.\mvnw.cmd test` runs the test suite.
- `.\mvnw.cmd clean package` compiles, tests, and builds the runnable artifact in `target/`.

If a command downloads dependencies, expect the first run to take longer.

## Coding Style & Naming Conventions

Use standard Java conventions: 4-space indentation, `PascalCase` for classes, `camelCase` for methods and fields, and uppercase underscore names for constants. Keep Spring components focused by role, for example `AudioService`, `AudioController`, and `AudioRepository`. Prefer constructor injection over field injection. Store environment-specific values in configuration rather than hard-coding them.

## Testing Guidelines

The project uses `spring-boot-starter-test`, which includes JUnit support. Place tests in `src/test/java` with the same package path as the code under test. Name test classes with the `*Tests` suffix, matching the existing `AudioApplicationTests` pattern. Run `.\mvnw.cmd test` before opening a pull request. Add focused unit or slice tests for new behavior; use full Spring context tests only when integration wiring is being verified.

## Commit & Pull Request Guidelines

No Git history is available in this workspace, so use concise, imperative commit messages such as `Add audio upload endpoint` or `Fix application startup config`. Keep commits scoped to one logical change. Pull requests should include a short summary, test results, linked issues when applicable, and screenshots or sample requests for user-facing API changes.

## Security & Configuration Tips

Do not commit secrets, tokens, or machine-specific paths. Keep local overrides outside version control or use environment variables referenced from `application.properties`. Review `.gitignore` before adding generated files; build output under `target/` should remain untracked.
