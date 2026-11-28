@echo off
cd /d "%~dp0"
chcp 65001 >nul
javac -encoding UTF-8 -d out -sourcepath src test/overcooked/GameTests.java || exit /b 1
java -Dstdout.encoding=UTF-8 -cp out overcooked.GameTests
