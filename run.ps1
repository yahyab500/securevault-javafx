$env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\jbr"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Write-Host "========================================================" -ForegroundColor Green
Write-Host "Demarrage du Gestionnaire de Mots de Passe JavaFX..." -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Green
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" javafx:run $args

