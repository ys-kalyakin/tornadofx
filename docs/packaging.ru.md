# Упаковка приложения TornadoFX

`samples/packaging` — небольшое модульное приложение для проверки рецепта
дистрибуции. В нём есть `module-info.java`, FXML-представление, type-safe
stylesheet и bundle с переводами. Gradle-сборка превращает его в
самодостаточный application image с помощью `jlink` и `jpackage`.

## Требования

- JDK 17 или новее с `jlink` и `jpackage` (рекомендуется JDK 21)
- Linux: для app image дополнительных инструментов не нужно; `fakeroot`/`dpkg`
  требуются только для установщиков `.deb`/`.rpm`
- Windows: инструменты JDK, а для будущего `.msi` — WiX Toolset
- macOS: инструменты JDK, а для будущего `.dmg` — Xcode command-line tools

Sample использует поддерживаемые версии JDK/JavaFX из
`samples/gradle.properties` и актуальный артефакт
`io.github.ys-kalyakin:tornadofx`.

## Сборка runtime image

Из корня репозитория:

```bash
cd samples
./gradlew :packaging:jlink
```

Задача создаёт самодостаточный дистрибутив:

```text
samples/packaging/build/image/
├── bin/packaging          # launcher (packaging.bat в Windows)
├── lib/                   # приложение, TornadoFX, Kotlin и другие jar
└── runtime/               # jlink runtime с модулями JavaFX
```

Запуск:

```bash
./packaging/build/image/bin/packaging
```

Launcher использует встроенный runtime, поэтому отдельные JDK и JavaFX не
нужны. Задача `verifyPackaging` проверяет, что в runtime есть
`javafx.controls` и `javafx.fxml`, а в jar приложения остались
`module-info.class`, `main.fxml` и `Messages.properties`.

## Сборка application image

```bash
./gradlew :packaging:jpackage
```

Результат — app image:

```text
samples/packaging/build/jpackage/TornadoFXPackaging/
├── bin/TornadoFXPackaging  # Linux
├── TornadoFXPackaging.exe  # Windows
└── lib/
```

В macOS результат — `TornadoFXPackaging.app`. Sample использует
`jpackage --type app-image` и не собирает native-установщики. Для установщика
добавьте формат платформы (`--type msi`, `--type deb`, `--type dmg` и т. п.) и
инструменты из списка выше.

Для локального snapshot передайте версию в любую из задач:

```bash
./gradlew :packaging:jlink :packaging:jpackage -PtornadofxVersion=2.1.3-SNAPSHOT
```

## Как устроен рецепт

`jlink` связывает модули JDK и JavaFX, перечисленные в `--add-modules`.
Сам TornadoFX — automatic module, а `jlink` не умеет связывать automatic
модули, поэтому приложение, TornadoFX, Kotlin и остальные runtime-jar
копируются в `lib/`, а встроенный launcher запускает их с classpath.
Модульный `module-info.java` при этом компилируется и поставляется для
потребителей, которые запускают приложение на module path.

Таким образом, app image содержит:

- модули JDK, нужные launcher'у и JavaFX
- модули JavaFX, которые использует приложение
- jar приложения с FXML, сообщениями и скомпилированными stylesheet'ами
- runtime-jar TornadoFX и Kotlin

## Ресурсы

Sample загружает `/com/example/packaging/main.fxml` через `FXMLLoader`,
читает `Messages.properties` и применяет type-safe `Stylesheet`. Задача
`verifyPackaging` падает, если удалить обязательный модуль или ресурс,
поэтому CI замечает сломанный рецепт до релиза.

## Подпись и нотаризация

Подпись и нотаризация — следующие шаги, а не часть этого рецепта:

- Windows: подпишите app image или MSI сертификатом code signing перед
  распространением.
- macOS: подпишите `.app` сертификатом Developer ID и нотаризуйте через
  `notarytool` перед распространением.
- Linux: упакуйте app image в формат дистрибутива и подпишите метаданные
  репозитория.

## CI

Задача samples в CI устанавливает core snapshot и собирает samples на Ubuntu,
Windows и macOS; Linux-задача также запускает UI-тесты. Задача packaging
собирает app image и запускает его с `--smoke`, поэтому отсутствующий модуль
или ресурс ломает job.
