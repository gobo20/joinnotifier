@echo off
echo === JoinNotifier Builder ===
where java >nul 2>nul
if %errorlevel% neq 0 (
  echo Java nicht gefunden. Bitte JDK 21 installieren.
  pause
  exit /b
)
where mvn >nul 2>nul
if %errorlevel% neq 0 (
  echo Maven wird heruntergeladen...
  powershell -Command "Invoke-WebRequest -Uri https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip -OutFile maven.zip"
  powershell -Command "Expand-Archive maven.zip -DestinationPath ."
  set PATH=%cd%\apache-maven-3.9.6\bin;%PATH%
)
mvn clean package
if %errorlevel% equ 0 (
  echo.
  echo BUILD ERFOLGREICH!
  explorer target
) else (
  echo BUILD FEHLER
)
pause
