$env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\jbr"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Lancement des tests unitaires JUnit 5..." -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" test $args

