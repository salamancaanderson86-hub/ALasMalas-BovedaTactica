$ErrorActionPreference = 'Stop'

$mysqlPath = 'C:\laragon\bin\mysql\mysql-8.4.3-winx64\bin\mysql.exe'
if (-not (Test-Path $mysqlPath)) {
    throw "No se encontro mysql.exe en $mysqlPath"
}

$javaHome = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
$maven = 'C:\Users\salam\.maven\apache-maven-3.9.15\maven-3.9.15\bin\mvn.cmd'

if (-not (Test-Path "$javaHome\bin\java.exe")) {
    throw "No se encontro Java 25 en $javaHome"
}
if (-not (Test-Path $maven)) {
    throw "No se encontro Maven en $maven"
}

# En Laragon, root normalmente NO tiene contrasena. Se intenta primero sin
# contrasena y, si falla, se pide por teclado (sin quedar visible en pantalla).
$sqlFile = [System.IO.Path]::GetTempFileName()
@'
CREATE DATABASE IF NOT EXISTS alasmalas_db;
CREATE USER IF NOT EXISTS 'Anderson'@'localhost' IDENTIFIED BY '1118530790';
ALTER USER 'Anderson'@'localhost' IDENTIFIED BY '1118530790';
GRANT ALL PRIVILEGES ON alasmalas_db.* TO 'Anderson'@'localhost';
FLUSH PRIVILEGES;
'@ | Set-Content -Path $sqlFile -Encoding utf8

$exitCode = 1
try {
    & $mysqlPath -u root --password= -e "source $sqlFile;" 2>$null
    $exitCode = $LASTEXITCODE
} catch {
    $exitCode = 1
}

if ($exitCode -ne 0) {
    Write-Host 'Root sin contrasena no funciono. Introduce la contrasena de root de MySQL:' -ForegroundColor Yellow
    $securePassword = Read-Host 'Contrasena root' -AsSecureString
    $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $rootPassword = [Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)

    & $mysqlPath -u root "--password=$rootPassword" -e "source $sqlFile;" 2>$null
    $exitCode = $LASTEXITCODE
    $rootPassword = $null
}

Remove-Item $sqlFile -Force

if ($exitCode -ne 0) {
    throw 'MySQL rechazo la operacion. Comprueba la contrasena de root (intenta "mysql -u root -p" a mano para confirmarla).'
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

Write-Host 'Base de datos configurada. Arrancando aplicacion en http://localhost:8080 ...' -ForegroundColor Green
& $maven spring-boot:run
exit $LASTEXITCODE
