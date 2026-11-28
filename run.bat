@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src src/overcooked/Main.java || (pause & exit /b 1)
java -cp out overcooked.Main
