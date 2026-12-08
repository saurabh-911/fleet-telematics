$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Write-Host "`n--- Java ---"
java -version

Write-Host "`n--- Java Compiler ---"
javac -version

Write-Host "`n--- Maven ---"
mvn -version