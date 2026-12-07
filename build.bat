@echo off
rem Build: JFlex sinh lexer, CUP sinh parser, javac bien dich tat ca vao thu muc out
setlocal
cd /d "%~dp0"

set "JAVA=java"
set "JAVAC=javac"
where javac >nul 2>nul
if errorlevel 1 if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%\bin\java"
    set "JAVAC=%JAVA_HOME%\bin\javac"
)

if exist gen rmdir /s /q gen
if exist out rmdir /s /q out
mkdir gen\upl
mkdir out

echo [1/3] JFlex: spec\UPL.flex -^> gen\upl\Lexer.java
"%JAVA%" -jar lib\jflex-full-1.9.1.jar -q -d gen\upl spec\UPL.flex
if errorlevel 1 goto :fail

echo [2/3] CUP: spec\UPL.cup -^> gen\upl\Parser.java, gen\upl\sym.java
"%JAVA%" -cp lib\java-cup-11b.jar java_cup.Main -locations -parser Parser -symbols sym -destdir gen\upl spec\UPL.cup
if errorlevel 1 goto :fail

echo [3/3] javac -^> out\
"%JAVAC%" -nowarn -encoding UTF-8 --release 17 -cp lib\java-cup-11b.jar -d out src\upl\*.java src\upl\ast\*.java src\upl\sema\*.java src\upl\tac\*.java src\upl\jvm\*.java gen\upl\*.java
if errorlevel 1 goto :fail

echo Build thanh cong.
exit /b 0

:fail
echo Build THAT BAI.
exit /b 1
