#!/bin/sh
# Compila (si hace falta) y ejecuta el juego. Solo requiere un JDK 21 o posterior.
cd "$(dirname "$0")" || exit 1
if ! command -v java >/dev/null 2>&1; then
    echo "No se encuentra Java. Instala un JDK 21 o posterior: https://adoptium.net" >&2
    exit 1
fi
./mvnw -q -DskipTests package && exec java -jar target/froggy.jar
