@echo off
rem 构建 GDStash 可搜索下拉框增强版，需要 JDK 8
setlocal
set JDK=%1
if "%JDK%"=="" set JDK=%JAVA_HOME%
if "%JDK%"=="" (
  echo 用法: build.bat "C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot"
  exit /b 1
)
if not exist build mkdir build
for /r src %%f in (*.java) do echo %%f >> build\sources.txt
"%JDK%\bin\javac.exe" -encoding UTF-8 -cp "lib/*" -d build @build\sources.txt
del build\sources.txt
if errorlevel 1 exit /b 1
"%JDK%\bin\jar.exe" uf GDStash.jar.new -C build org
echo 完成: GDStash.jar.new
endlocal
