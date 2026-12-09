# Showcase-приложение

`samples/showcase` — справочное приложение, которое демонстрирует актуальный
API TornadoFX. Его удобно читать, когда нужен работающий пример функции, а не
отдельный фрагмент кода.

## Запуск

```bash
cd samples
./gradlew :showcase:run
```

Для локально опубликованного snapshot:

```bash
./gradlew :showcase:run -PtornadofxVersion=2.1.3-SNAPSHOT
```

## Что демонстрируется

- **Views и dependency injection** — `ShowcaseView` внедряет `Controller` и
  клиент `Rest`.
- **Type-safe builders и CSS** — интерфейс собран из `vbox`, `hbox`, `label`,
  `textfield` и `button`; `Stylesheet` добавляет переиспользуемый класс карточки.
- **Async** — кнопка «Run async task» использует `runAsync` и callback `ui`,
  поэтому FX-поток остаётся отзывчивым.
- **REST и сериализация** — секция REST настраивает `baseURI` у `Rest`,
  показывает модель `JsonModelAuto` и сериализует `@Serializable` DTO через
  kotlinx.serialization.
- **Workspace и Wizard** — приложение использует `WorkspaceApp`; кнопка
  «Open wizard» открывает двухстраничный `Wizard` с проверкой готовности
  каждой страницы.
- **Кастомные контролы** — контрол `SqueezeBox` собран через `squeezebox` и
  `titledpane`.

## Тесты

```bash
./gradlew :showcase:test
```

`ShowcaseSmokeTest` открывает начальный экран через TestFX и headless-тулкит
Monocle. В CI Windows и macOS только собирают samples; Linux-задача запускает
UI-тесты headless.

## Поддержка актуальности

Showcase компилируется и тестируется в CI при каждом изменении. Если API
фреймворка меняется, обновляйте пример здесь, чтобы документация не устаревала.
Примеры используют актуальные координаты `io.github.ys-kalyakin:tornadofx` и
поддерживаемые версии Kotlin/JavaFX из `samples/gradle.properties`.
