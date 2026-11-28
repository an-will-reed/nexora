@echo off
REM Requires JDK 17+ and lib\mysql-connector-j-*.jar
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (echo Build failed & pause & exit /b 1)
del sources.txt
java -cp "out;lib\*" smartappliance.Main
