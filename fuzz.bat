@echo off
rem Kiem thu vi sai: fuzz [so_chuong_trinh=2000] [seed=1] [--mutate] [--far], vi du: fuzz 20000 7
rem --mutate: lam hong chuong trinh de kiem tra khong bi crash; --far: moi lenh nhay dung goto_w
setlocal
cd /d "%~dp0"

set "JAVA=java"
set "JAVAC=javac"
where javac >nul 2>nul
if errorlevel 1 if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%\bin\java"
    set "JAVAC=%JAVA_HOME%\bin\javac"
)

if not exist out\upl\Main.class call build.bat || exit /b 1
rem Bien dich bo kiem thu (thu muc test) vao cung thu muc out
"%JAVAC%" -nowarn -encoding UTF-8 --release 17 -cp "out;lib\java-cup-11b.jar" -d out test\upl\*.java
if errorlevel 1 exit /b 1

for /f "tokens=2 delims=:." %%a in ('chcp') do set "OLDCP=%%a"
chcp 65001 >nul

"%JAVA%" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out;lib\java-cup-11b.jar" upl.FuzzTest %*
set "RC=%ERRORLEVEL%"

if defined OLDCP chcp %OLDCP% >nul
exit /b %RC%
