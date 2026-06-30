#!/bin/bash
echo "=== JoinNotifier Builder ==="
if ! command -v java &> /dev/null; then
  echo "Java 21 fehlt. Installiere: sudo apt install openjdk-21-jdk"
  exit 1
fi
if ! command -v mvn &> /dev/null; then
  echo "Maven wird installiert..."
  sudo apt update && sudo apt install -y maven
fi
mvn clean package
if [ $? -eq 0 ]; then
  echo "BUILD ERFOLGREICH! JAR in target/"
  ls -lh target/*.jar
else
  echo "BUILD FEHLER"
fi
