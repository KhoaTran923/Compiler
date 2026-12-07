@echo off
rem Chay trinh bien dich UPL, vi du: run --exec examples\valid\07_tinh_giai_thua.upl
rem Cac che do khac (--tokens, --symbols, --tac, --test...): xem "run --help"
setlocal
rem Duong dan tuong doi (file .upl, -d) tinh tu thu muc hien tai; trinh bien dich nam trong thu muc chua run.bat
set "ROOT=%~dp0"

set "JAVA=java"
where java >nul 2>nul
if errorlevel 1 if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java"

if not exist "%ROOT%out\upl\Main.class" call "%ROOT%build.bat" || exit /b 1

rem Chuyen console sang UTF-8 de hien thi tieng Viet, chay xong tra lai code page cu
for /f "tokens=2 delims=:." %%a in ('chcp') do set "OLDCP=%%a"
chcp 65001 >nul

rem Stack 64 MB: cac buoc phan tich va sinh ma de quy theo do sau cua bieu thuc
"%JAVA%" -Xss64m -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "%ROOT%out;%ROOT%lib\java-cup-11b.jar" upl.Main %*
set "RC=%ERRORLEVEL%"

if defined OLDCP chcp %OLDCP% >nul
exit /b %RC%
