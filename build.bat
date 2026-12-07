@echo off
rem Build: JFlex sinh lexer, CUP sinh parser, javac bien dich tat ca vao thu muc out, jar dong goi thanh upl.jar
setlocal
cd /d "%~dp0"

set "JAVA=java"
set "JAVAC=javac"
set "JAR=jar"
where javac >nul 2>nul
if errorlevel 1 if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%\bin\java"
    set "JAVAC=%JAVA_HOME%\bin\javac"
    set "JAR=%JAVA_HOME%\bin\jar"
)

if exist gen rmdir /s /q gen
if exist out rmdir /s /q out
mkdir gen\upl
mkdir out

echo [1/4] JFlex: spec\UPL.flex -^> gen\upl\Lexer.java
"%JAVA%" -jar lib\jflex-full-1.9.1.jar -q -d gen\upl spec\UPL.flex
if errorlevel 1 goto :fail

echo [2/4] CUP: spec\UPL.cup -^> gen\upl\Parser.java, gen\upl\sym.java
"%JAVA%" -cp lib\java-cup-11b.jar java_cup.Main -locations -parser Parser -symbols sym -destdir gen\upl spec\UPL.cup
if errorlevel 1 goto :fail

echo [3/4] javac -^> out\
"%JAVAC%" -nowarn -encoding UTF-8 --release 17 -cp lib\java-cup-11b.jar -d out src\upl\*.java src\upl\ast\*.java src\upl\sema\*.java src\upl\tac\*.java src\upl\jvm\*.java gen\upl\*.java
if errorlevel 1 goto :fail

rem upl.jar chay doc lap: java -jar upl.jar test01.upl. Trong jar co runtime CUP (java_cup/runtime)
rem va mot ban lib/jasmin-2.4.jar nguyen ven (Jasmin duoc nap bang class loader rieng, xem JasminAssembler)
echo [4/4] jar -^> upl.jar
mkdir gen\jar
pushd gen\jar
"%JAR%" xf ..\..\lib\java-cup-11b.jar java_cup/runtime
set "RC=%ERRORLEVEL%"
popd
if not "%RC%"=="0" goto :fail
if exist upl.jar del /q upl.jar
"%JAR%" --create --file upl.jar --main-class upl.Main -C out . -C gen\jar java_cup lib\jasmin-2.4.jar lib\license-jasmin.txt
if errorlevel 1 goto :fail

echo Build thanh cong.
exit /b 0

:fail
echo Build THAT BAI.
exit /b 1
