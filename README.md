# Lista Smart

App Android nativo para montar listas de compras, comparar preços entre mercados e
colaborar com a comunidade. Integrado a uma API .NET para catálogo, preços e autenticação.

## Funcionalidades

- Busca de produtos no catálogo (com busca sem acento)
- Leitura de código de barras com ML Kit (câmera ao vivo ou imagem da galeria)
- Montagem de listas de compras com quantidades e favoritos
- Comparação de preços entre mercados e melhor divisão de compra
- Cadastro colaborativo de preços, ranking e histórico
- Autenticação de usuário

## Stack

- Android nativo, **Kotlin** + Views clássicas (AppCompat + Material) — não é Compose
- `applicationId`: `com.example.listasmart` · minSdk 24 · target/compileSdk 36
- Java 11 (source/target compatibility)
- Persistência local: SQLite
- Rede: Retrofit + coroutines · imagens com Coil
- Testes: JUnit (unitários) + Espresso (instrumentados)

## Como rodar

```bash
./gradlew assembleDebug        # build debug
./gradlew installDebug         # instala no device/emulador
./gradlew test                 # testes unitários
./gradlew connectedAndroidTest # testes instrumentados (precisa de device/emulador)
./gradlew lint                 # lint do Android
```

## Estrutura

- `app/src/main/` — código, layouts e recursos
- `app/src/test/` — testes unitários
- `app/src/androidTest/` — testes instrumentados
