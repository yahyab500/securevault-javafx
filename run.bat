@echo off
setlocal
set "JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo ========================================================
echo Demarrage du Gestionnaire de Mots de Passe JavaFX...
echo ========================================================
"C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" javafx:run %*
echo.
pause

