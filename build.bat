@echo off
cd /d "%~dp0"
echo Gerando o Schulz_Calibracao.jar...

if exist build rmdir /s /q build
mkdir build\classes

javac --release 11 -encoding UTF-8 -cp lib\sqlite-jdbc-3.54.1.0.jar -d build\classes src\*.java
if errorlevel 1 goto erro

cd build\classes
jar xf ..\..\lib\sqlite-jdbc-3.54.1.0.jar
del /q META-INF\MANIFEST.MF
cd ..\..

echo Main-Class: Main> build\manifest.txt
echo Enable-Native-Access: ALL-UNNAMED>> build\manifest.txt

if not exist Schulz_Calibracao mkdir Schulz_Calibracao
jar cfm Schulz_Calibracao\Schulz_Calibracao.jar build\manifest.txt -C build\classes .
if errorlevel 1 goto erro

rmdir /s /q build
echo Pronto! O executavel esta em Schulz_Calibracao\Schulz_Calibracao.jar
goto fim

:erro
echo Deu erro na geracao do executavel. Confira se o JDK 11 ou mais novo esta instalado.

:fim
pause
