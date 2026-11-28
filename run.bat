@echo off
REM Compiles the project into "out" and starts it. Usage: run.bat [visualize|benchmark-quick|benchmark-full|test|chart]
if exist out rmdir /s /q out
dir /s /b src\*.java test\*.java > sources.txt
javac -d out @sources.txt
set BUILD_RESULT=%ERRORLEVEL%
del sources.txt
if not "%BUILD_RESULT%"=="0" (
    echo Compilation failed.
    exit /b 1
)
java -cp out Main %*
