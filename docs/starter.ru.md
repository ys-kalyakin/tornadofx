# Стартовое приложение

Проект `samples/starter` — небольшое приложение TornadoFX, которое можно
скопировать как основу своего проекта. Оно использует актуальные координаты
`io.github.ys-kalyakin:tornadofx`, Kotlin и Gradle-плагин OpenJFX, а также
содержит headless UI-тест.

## Требования

- JDK 17 или новее (рекомендуется JDK 21)
- Отдельно устанавливать Gradle не нужно: в проекте есть закреплённый wrapper

## Запуск

Из корня репозитория:

```bash
cd samples
./gradlew :starter:run
```

В Windows используйте `gradlew.bat`:

```bat
cd samples
gradlew.bat :starter:run
```

По умолчанию стартер берёт TornadoFX `2.1.3` из Maven Central. Чтобы запустить
его против локально опубликованного snapshot, переопределите версию:

```bash
./gradlew :starter:run -PtornadofxVersion=2.1.4-SNAPSHOT
```

Версия задана в `samples/gradle.properties`; её же можно изменить после
копирования проекта.

## Тесты

```bash
./gradlew :starter:test
```

Тест использует TestFX и headless-тулкит Monocle, поэтому работает на машине
без дисплея. Linux CI запускает этот тест с теми же настройками; Windows и
macOS CI только собирают samples.

## Использование как шаблона

Скопируйте `samples/starter` в свой каталог, сохраните `src/main/kotlin` и
`src/test/kotlin`, затем измените:

- `application.mainClass` в `build.gradle.kts`
- имена пакетов
- `tornadofxVersion` в `gradle.properties`

Проект использует стандартный Gradle-плагин `application`, поэтому доступны
задачи `installDist`, `distZip` и `run`. Для native runtime image и установщика
см. [руководство по упаковке](packaging.md).

## Структура

```text
samples/starter/
├── build.gradle.kts
├── gradle.properties       # общие свойства samples
└── src/
    ├── main/kotlin/com/example/starter/StarterApp.kt
    ├── main/resources/Messages.properties
    └── test/kotlin/com/example/starter/StarterViewTest.kt
```

Общий `samples/build.gradle.kts` применяет Kotlin, OpenJFX и плагин
`application` ко всем sample-проектам. Стартер добавляет только свой main class.
