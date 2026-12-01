@echo off
setlocal
pushd "%~dp0"
if not exist out mkdir out
(for /r "src\com" %%f in (*.java) do @echo "%%f") > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt 2>nul
    echo.
    echo [ERROR] Kompilasi gagal. Pastikan JDK 17+ terpasang dan ada di PATH.
    pause
    popd
    exit /b 1
)
del sources.txt 2>nul
java -cp out com.sipetu.Main
if errorlevel 1 pause
popd
