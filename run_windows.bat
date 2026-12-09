@echo off
chcp 65001 >nul
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
 echo [ERROR] Java khong duoc cai dat. Hay cai JDK 17 tro len.
 pause
 exit /b 1
)
java -jar "BachKhoaKySu.jar"
if errorlevel 1 (
 echo [ERROR] Game gap loi. Hay thu build_windows.bat
 pause
)
