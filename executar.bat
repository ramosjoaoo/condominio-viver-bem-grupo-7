@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0" || exit /b 1
if /I "%~1"=="compilar" goto compilar
if /I "%~1"=="teste" goto teste
if /I "%~1"=="demo" goto demo
java -Dfile.encoding=UTF-8 -jar ViverBem-E4.jar %*
goto fim

:demo
java -Dfile.encoding=UTF-8 -jar ViverBem-E4.jar --demo
goto fim

:teste
java -Dfile.encoding=UTF-8 -cp ViverBem-E4.jar testes.TestesDominio
if errorlevel 1 goto fim
java -Dfile.encoding=UTF-8 -cp ViverBem-E4.jar testes.TestesPersistencia
goto fim

:compilar
set "build=compilacao-%RANDOM%-%RANDOM%"
if exist "%build%" exit /b 1
mkdir "%build%\classes" || exit /b 1
javac --release 17 -encoding UTF-8 -d "%build%\classes" -sourcepath "src\main\java;src\test\java" src\main\java\app\Principal.java src\test\java\testes\TestesDominio.java src\test\java\testes\TestesPersistencia.java
if errorlevel 1 goto falha
jar --create --file "%build%\ViverBem-E4.jar" --main-class app.Principal -C "%build%\classes" .
if errorlevel 1 goto falha
move /Y "%build%\ViverBem-E4.jar" "ViverBem-E4.jar" >nul
if errorlevel 1 goto falha
rmdir /s /q "%build%"
echo ViverBem-E4.jar compilado.
goto fim

:falha
rmdir /s /q "%build%"
popd
exit /b 1

:fim
set "resultado=%errorlevel%"
popd
exit /b %resultado%
