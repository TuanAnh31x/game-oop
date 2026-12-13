@echo off
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>&1
if errorlevel 1 (
 echo [ERROR] Khong tim thay javac. Cai JDK 17+ va them vao PATH.
 pause
 exit /b 1
)
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out src\com\bachkhoa\demdaicuong\*.java
if errorlevel 1 (
 echo [ERROR] Bien dich loi.
 pause
 exit /b 1
)
jar --create --file "BachKhoaKySu.jar" --main-class com.bachkhoa.demdaicuong.Main -C out . -C . assets
if errorlevel 1 (
 echo [ERROR] Dong goi JAR loi.
 pause
 exit /b 1
)
echo [OK] Da bien dich va dong goi BachKhoaKySu.jar
java -jar "BachKhoaKySu.jar"
pause
