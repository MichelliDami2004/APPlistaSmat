# ListaSmart

App Android nativo ("Lista Smart") — projeto recém-criado a partir do template **No Activity** do Android Studio; ainda não há código fonte em `app/src/main/java`.

## Idioma

**Sempre responda em português brasileiro (pt-BR).** Todos os artefatos gerados (PRD, TechSpec, tasks, reviews, commits, comentários de código e documentação em `.compozy/tasks/`) devem ser escritos em português. Termos técnicos consagrados (commit, build, branch, etc.) podem permanecer em inglês.

## Stack

- Android Gradle Plugin via version catalog (`gradle/libs.versions.toml`)
- `applicationId`: `com.example.listasmart` | minSdk 24 | target/compileSdk 36
- Views clássicas (AppCompat + Material) — **não** é Compose
- Java 11 (source/target compatibility)
- Testes: JUnit (unit) + Espresso (instrumented)

## Comandos

```bash
./gradlew assembleDebug        # build debug
./gradlew test                 # testes unitários
./gradlew connectedAndroidTest # testes instrumentados (precisa de device/emulador)
./gradlew lint                 # lint do Android
```

## Estrutura

- `app/` — módulo único do aplicativo
- `app/src/main/` — código e recursos (manifest, res/)
- `app/src/test/` — testes unitários
- `app/src/androidTest/` — testes instrumentados

## Workflow Compozy

O projeto usa Compozy para o ciclo de desenvolvimento assistido por IA:

- Artefatos de planejamento em `.compozy/tasks/<slug>/` (PRD, TechSpec, tasks)
- Pipeline: `/cy-create-prd` → `/cy-create-techspec` → `/cy-create-tasks` → `compozy tasks run <slug>`
- Config do workspace em `.compozy/config.toml`

## Convenções

- Dependências sempre via version catalog (`libs.versions.toml`), não hardcoded
- Strings de UI em `res/values/strings.xml`, nunca hardcoded no layout/código
