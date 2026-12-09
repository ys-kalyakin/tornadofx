# Политика поддержки

Эта страница фиксирует, на чём фреймворк собирается и тестируется, и как
потребители могут выбрать линию JavaFX. Она служит источником истины для
матрицы совместимости; изменения по релизам записаны в
[change log](https://github.com/ys-kalyakin/tornadofx/blob/master/CHANGELOG.md).

## Поддерживаемый стек

| Компонент | Поддерживается | Тестируется в CI |
|---|---|---|
| JDK runtime | 17+ | 17, 21, 25 |
| JavaFX | 21 LTS и 25 LTS | 21 на JDK 17/21; 25 на JDK 25 |
| Kotlin (сборка потребителя) | 2.3+ с `jvmTarget` 17 | текущий Kotlin 2.x |
| Toolchain сборки фреймворка | JDK 21 | JDK 21 |

Jar-файлы JavaFX 25 — это class-файлы Java 23, поэтому **JavaFX 25 требует
JDK 23 или новее**. JavaFX 21 остаётся минимальной базовой линией и работает
на JDK 17+; сам фреймворк по-прежнему публикует Java 17 bytecode.

## Выбор линии JavaFX

TornadoFX объявляет JavaFX 21 транзитивной зависимостью, чтобы обычное
подключение работало из коробки. Если приложение уже использует JavaFX 25,
объявите нужные модули OpenJFX напрямую с версией 25 — прямая зависимость
побеждает транзитивную. Менять API TornadoFX не нужно.

Пример Maven для Linux:

```xml
<dependencies>
    <dependency>
        <groupId>io.github.ys-kalyakin</groupId>
        <artifactId>tornadofx</artifactId>
        <version>2.1.3</version>
    </dependency>

    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-controls</artifactId>
        <version>25</version>
        <classifier>linux</classifier>
    </dependency>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-fxml</artifactId>
        <version>25</version>
        <classifier>linux</classifier>
    </dependency>
</dependencies>
```

Gradle: используйте OpenJFX Gradle plugin или объявите модули `org.openjfx` с
той же версией и платформенным классификатором. В POM самого фреймворка есть
свойство `javafx.version` для переопределения линии при сборке TornadoFX; оно
не наследуется потребителями.

## Имя JPMS-модуля

Опубликованный jar объявляет стабильное имя JPMS-модуля **`tornadofx`** через
`Automatic-Module-Name`:

```text
$ jar --describe-module --file tornadofx-2.1.3.jar
tornadofx@2.1.3 automatic
...
```

Модульное приложение может положить jar на module path и объявить:

```java
module my.app {
    requires tornadofx;
    requires javafx.controls;
    requires kotlin.stdlib;
}
```

Использование через classpath полностью поддерживается. Имя модуля останется
`tornadofx`, если в будущем автоматическое имя заменит полный дескриптор
`module-info`. Отдельный рецепт jlink/jpackage оформляется как отдельное
изменение; jlink требует явного дескриптора модуля, поэтому стабильное имя
модуля — его предпосылка, а не завершение.

## Совместимость публичного API

Каждый релиз-кандидат сравнивается с последним опубликованным релизом через
`japicmp` на этапе `mvn verify`. Удаление или изменение дескриптора публичного
класса, метода или поля ломает сборку. Kotlin-internal члены и сгенерированные
lambda-классы исключены, потому что не являются публичным API.

Намеренный breaking change допускается только в major-релизе, после записи в
change log как breaking и публикации миграционных указаний. Тогда релизная
сборка может использовать:

```bash
./mvnw -B verify -Djapicmp.breakBuild=false
```

В minor- и patch-релизах гейт остаётся включённым, и бинарная совместимость
обязательна.

## Deprecation и удаление

- Публичный API, который планируется удалить, сначала помечается deprecated,
  а при наличии замены — с указанием замены.
- Удаление происходит в major-релизе, с записью в change log и миграционными
  указаниями.
- Гейт совместимости запускается на каждом релиз-кандидате, а не после
  релиза.
