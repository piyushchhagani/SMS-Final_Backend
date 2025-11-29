# Script to start backend with Java 21 compatibility
Write-Host "Starting Spring Boot Backend..." -ForegroundColor Yellow
Write-Host "Note: If compilation fails, you may need Java 21 installed" -ForegroundColor Cyan
Write-Host ""

# Try to find Java 21
$java21Path = Get-ChildItem "C:\Program Files\Java" -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "*21*" } | Select-Object -First 1
if ($java21Path) {
    $env:JAVA_HOME = $java21Path.FullName
    Write-Host "Found Java 21 at: $env:JAVA_HOME" -ForegroundColor Green
} else {
    Write-Host "Java 21 not found. Using system Java..." -ForegroundColor Yellow
    Write-Host "If compilation fails, please install Java 21" -ForegroundColor Yellow
}

# Set Java options to work around Java 24 issues
$env:JAVA_TOOL_OPTIONS = "--add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.base/java.lang.reflect=ALL-UNNAMED"

# Start Spring Boot
.\mvnw.cmd spring-boot:run

