@echo off
REM Compile and run FitPlan (Windows)
cd /d "%~dp0backend"
if not exist out mkdir out
javac -d out src\com\fitplan\*.java src\com\fitplan\interfaces\*.java src\com\fitplan\model\*.java src\com\fitplan\service\*.java src\com\fitplan\server\*.java
if errorlevel 1 goto end
java -cp out com.fitplan.Main
:end
pause
