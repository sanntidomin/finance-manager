@echo off
echo ========================================
echo   Finance Manager - Compilando...
echo ========================================

mkdir bin 2>nul

javac -cp "lib/*" -d bin ^
    src\com\financemanager\Main.java ^
    src\com\financemanager\config\DatabaseConfig.java ^
    src\com\financemanager\model\Transaccion.java ^
    src\com\financemanager\repository\TransaccionRepository.java

if %errorlevel% neq 0 (
    echo ERROR en compilacion
    pause
    exit /b 1
)

echo OK - Compilacion exitosa
echo ========================================
echo   Ejecutando...
echo ========================================

java -cp "bin;lib/*" com.financemanager.Main

pause