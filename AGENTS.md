# Agent Instructions

## Project Overview
This is an Android application built with Kotlin and Jetpack Compose using Gradle.

## Development Commands
- **Build Project**: `./gradlew assembleDebug`
- **Run Unit Tests**: `./gradlew test`
- **Run Instrumented Tests**: `./gradlew connectedAndroidTest`
- **Clean Build**: `./gradlew clean`

## Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Build System**: Gradle (Kotlin DSL)
- **Dependency Management**: Version Catalogs (`gradle/libs.versions.toml`)

## Architecture & Structure
- `app/`: Main application module.
- `app/src/main/java/com/example/myapplication/`: Source code.
- `app/src/main/res/`: Android resources (layouts, drawables, etc.).

## Important Notes
- **Java Requirement**: A JDK must be installed and available in the `PATH` or `JAVA_HOME` to run Gradle commands.
- **Dependency Management**: Use `gradle/libs.versions.toml` for adding or updating dependencies.
