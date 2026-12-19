@echo off
setlocal
cd /d "%~dp0"

if not exist "out" mkdir "out"

javac -cp "lib\mysql-connector-j.jar" -d "out" ^
    "src\model\Siswa.java" ^
    "src\dao\DBUtil.java" ^
    "src\dao\SiswaDAO.java" ^
    "src\gui\SiswaGUI.java"
if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)

java -cp "out;lib\mysql-connector-j.jar;." gui.SiswaGUI
if errorlevel 1 (
    echo Program gagal dijalankan.
    pause
    exit /b 1
)

endlocal
