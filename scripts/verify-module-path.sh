#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
fixture="$root/src/test/module-smoke"
out="$root/target/module-smoke"
cp_file="$(mktemp)"
trap 'rm -f "$cp_file"' EXIT

if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/javac" ]]; then
    java_home="$JAVA_HOME"
elif [[ -x "$HOME/.jdks/liberica-full-21.0.8/bin/javac" ]]; then
    java_home="$HOME/.jdks/liberica-full-21.0.8"
else
    java_home="$(dirname "$(dirname "$(command -v javac)")")"
fi

tfx_jar="$(ls -t "$root"/target/tornadofx-*.jar | grep -v -- '-sources.jar$' | grep -v -- '-javadoc.jar$' | head -n 1)"
module_path="$tfx_jar"

(cd "$root" && ./mvnw -q dependency:build-classpath \
    -Dmdep.outputFile="$cp_file" \
    -Dmdep.includeScope=runtime)

while IFS= read -r -d ':' entry; do
    case "$entry" in
        */org/openjfx/javafx-*.jar)
            case "$entry" in
                *-linux.jar) module_path="$module_path:$entry" ;;
            esac
            ;;
        */kotlin-stdlib-*.jar|*/kotlin-reflect-*.jar|*/javax.json-api-*.jar)
            module_path="$module_path:$entry"
            ;;
    esac
done < "$cp_file"

rm -rf "$out"
mkdir -p "$out"
"$java_home/bin/javac" --module-path "$module_path" -d "$out" \
    $(find "$fixture" -name '*.java' -print)

timeout 30 "$java_home/bin/java" --module-path "$module_path:$out" \
    -m tornadofx.smoke/smoke.SmokeApp
