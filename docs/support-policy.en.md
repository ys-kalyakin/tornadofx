# Support policy

This page records what the framework is built and tested against, and how
consumers can choose a JavaFX line. It is the source of truth for the
compatibility matrix; the [change log](https://github.com/ys-kalyakin/tornadofx/blob/master/CHANGELOG.md)
records what changed in each release.

## Supported stack

| Component | Supported | Tested in CI |
|---|---|---|
| JDK runtime | 17+ | 17, 21, 25 |
| JavaFX | 21 LTS and 25 LTS | 21 on JDK 17/21; 25 on JDK 25 |
| Kotlin (consumer build) | 2.3+ with `jvmTarget` 17 | current Kotlin 2.x |
| Framework build toolchain | JDK 21 | JDK 21 |

JavaFX 25 jars are Java 23 class files, so **JavaFX 25 requires JDK 23 or
newer**. JavaFX 21 remains the minimum baseline and runs on JDK 17+; the
framework itself keeps publishing Java 17 bytecode.

## Choosing the JavaFX line

TornadoFX declares JavaFX 21 as a transitive dependency so a plain dependency
works out of the box. If your application already targets JavaFX 25, declare
the OpenJFX modules you use directly with version 25; your direct dependency
wins over the transitive one. No TornadoFX API changes are required.

Maven example for a Linux build:

```xml
<dependencies>
    <dependency>
        <groupId>io.github.ys-kalyakin</groupId>
        <artifactId>tornadofx</artifactId>
        <version>2.1.2</version>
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

Gradle: use the OpenJFX Gradle plugin or declare the `org.openjfx` modules with
the same version and platform classifier. The framework's own POM exposes a
`javafx.version` property for overriding the line when building TornadoFX
itself; that property is not inherited by consumers.

## JPMS module name

The published jar declares the stable JPMS module name **`tornadofx`** via
`Automatic-Module-Name`:

```text
$ jar --describe-module --file tornadofx-2.1.2.jar
tornadofx@2.1.2 automatic
...
```

A modular application can place the jar on the module path and declare:

```java
module my.app {
    requires tornadofx;
    requires javafx.controls;
    requires kotlin.stdlib;
}
```

Classpath consumption remains fully supported. The module name will stay
`tornadofx` if a full `module-info` descriptor replaces the automatic name in a
later release. A dedicated jlink/jpackage recipe is tracked as a separate
change; jlink requires an explicit module descriptor, so the stable module name
is its prerequisite, not its completion.

## Public API compatibility

Every release candidate is compared with the latest published release by
`japicmp` during `mvn verify`. Removing or changing a public class, method, or
field descriptor fails the build. Kotlin-internal members and generated lambda
classes are excluded because they are not public API.

An intentional break is allowed only in a major release, after the change is
recorded in the change log as breaking and migration guidance is published.
The release build may then use:

```bash
./mvnw -B verify -Djapicmp.breakBuild=false
```

Minor and patch releases keep the gate enabled and must stay binary
compatible.

## Deprecation and removal

- A public API intended for removal is first deprecated with a replacement
  where one exists.
- Removal happens in a major release, with a change-log entry and migration
  guidance.
- The compatibility gate runs on every release candidate; it is not a
  post-release audit.
