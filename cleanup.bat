@echo off
REM Cleanup script for Quarkus Issue #52239 reproduction project
echo ========================================
echo Cleaning up build artifacts...
echo ========================================

echo.
echo Cleaning root target directory...
if exist target rmdir /s /q target

echo Cleaning hello-service target directory...
if exist hello-service\target rmdir /s /q hello-service\target

echo Cleaning caller-service target directory...
if exist caller-service\target rmdir /s /q caller-service\target

echo.
echo ========================================
echo Cleanup complete!
echo ========================================
echo.
echo You can now rebuild the project with:
echo   mvn clean install
echo.
pause
