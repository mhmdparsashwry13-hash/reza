@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo ============================================
echo   Lost Temple Film - automatic build
echo ============================================
if not exist "mdk\gradlew.bat" (
  echo.
  echo [ERROR] Folder "mdk" not found next to this file.
  echo Download Forge MDK 1.18.2-40.2.21, extract it, and rename the extracted folder to: mdk
  echo See README_FA.txt for details.
  pause
  exit /b 1
)
java -version 2>nul
if errorlevel 1 (
  echo [ERROR] Java was not found. Install JDK 17 ^(Temurin 17^) first. See README_FA.txt
  pause
  exit /b 1
)
echo Copying mod files into mdk ...
if exist "mdk\src" rmdir /s /q "mdk\src"
xcopy /E /I /Y "src" "mdk\src" >nul
copy /Y "build.gradle" "mdk\build.gradle" >nul
copy /Y "gradle.properties" "mdk\gradle.properties" >nul
cd mdk
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo [ERROR] Build failed. Take a screenshot of the red error text above and send it to Claude.
  pause
  exit /b 1
)
cd ..
if not exist OUTPUT mkdir OUTPUT
copy /Y "mdk\build\libs\lostfilm-1.18.2-0.1.0.jar" "OUTPUT\" >nul
echo.
echo SUCCESS! The mod file is in the OUTPUT folder:
echo   OUTPUT\lostfilm-1.18.2-0.1.0.jar
echo Copy it into your Minecraft "mods" folder.
pause
