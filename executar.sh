#!/bin/sh
set -eu
cd "$(dirname "$0")"
case "${1:-}" in
    compilar)
        build=$(mktemp -d "./compilacao.XXXXXX")
        trap 'rm -rf "$build"' EXIT
        mkdir "$build/classes"
        javac --release 17 -encoding UTF-8 -d "$build/classes" \
          -sourcepath "src/main/java:src/test/java" src/main/java/app/Principal.java \
          src/test/java/testes/TestesDominio.java src/test/java/testes/TestesPersistencia.java
        jar --create --file "$build/ViverBem-E4.jar" --main-class app.Principal -C "$build/classes" .
        mv "$build/ViverBem-E4.jar" ViverBem-E4.jar
        echo "ViverBem-E4.jar compilado."
        ;;
    teste)
        java -Dfile.encoding=UTF-8 -cp ViverBem-E4.jar testes.TestesDominio
        exec java -Dfile.encoding=UTF-8 -cp ViverBem-E4.jar testes.TestesPersistencia
        ;;
    demo) exec java -Dfile.encoding=UTF-8 -jar ViverBem-E4.jar --demo ;;
    *) exec java -Dfile.encoding=UTF-8 -jar ViverBem-E4.jar "$@" ;;
esac
