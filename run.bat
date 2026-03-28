@echo off
echo ========================================
echo   Finance Manager - JavaFX 17
echo ========================================

cd /d "%~dp0"

echo Compilando...

mkdir bin 2>nul

javac --module-path "lib\javafx-sdk-17.0.18\lib" --add-modules javafx.controls,javafx.fxml -cp "lib/*" -d bin ^
    src\com\financemanager\Main.java ^
    src\com\financemanager\config\DatabaseConfig.java ^
    src\com\financemanager\model\Transaccion.java ^
    src\com\financemanager\repository\TransaccionRepository.java ^
    src\com\financemanager\repository\ReporteRepository.java ^
    src\com\financemanager\repository\CategoriaGasto.java ^
    src\com\financemanager\repository\ComparativaMensual.java ^
    src\com\financemanager\ui\FinanceManagerUI.java

if %errorlevel% neq 0 (
    echo ERROR en compilacion
    pause
    exit /b 1
)

echo OK - Compilacion exitosa
echo ========================================
echo   Ejecutando...
echo ========================================

java --module-path "lib\javafx-sdk-17.0.18\lib" --add-modules javafx.controls,javafx.fxml -cp "bin;lib/*" com.financemanager.Main

pause