@echo off
rem Compila (si hace falta) y ejecuta el juego. Solo requiere un JDK 21 o posterior.
setlocal
cd /d "%~dp0"
where java >nul 2>nul || (
    echo No se encuentra Java. Instala un JDK 21 o posterior: https://adoptium.net
    exit /b 1
)
rem Usa los certificados de Windows: evita fallos de descarga con antivirus que inspeccionan HTTPS
set "MAVEN_OPTS=%MAVEN_OPTS% -Djavax.net.ssl.trustStoreType=Windows-ROOT"
call "%~dp0mvnw.cmd" -q -DskipTests package || exit /b 1
java -jar target\froggy.jar
