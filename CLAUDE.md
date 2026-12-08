# CLAUDE.md

Kotlin examples for AI frameworks (Spring AI, LangChain4j, MCP).

- `projects/` — independent Gradle (Kotlin DSL) projects, each with its own wrapper. There is no root build:
  run `./gradlew build`, `bootRun` or `test` from the project's directory.
- `notebooks/` — Kotlin notebooks.

## Rules

- Don't write versions (Kotlin, JDK, Gradle, Spring Boot, frameworks) into this file or READMEs. They live only in
  each project's build files and are updated by Dependabot.
- API keys come from environment variables (e.g. `${OPENAI_API_KEY}` in `application.properties`). Never commit keys.
- CI (`.github/workflows/build.yml`) runs `./gradlew build`, which only compiles a project without tests.
  Spring Boot projects need at least a test that starts the application context.
- A new project must be added to the CI matrix and to `.github/dependabot.yml`, and needs a README with setup
  instructions and usage.
