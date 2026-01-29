@echo off
echo ========================================
echo Quarkus Issue #52239 Reproduction
echo TraceId Propagation Test
echo ========================================
echo.
echo This project reproduces the issue from:
echo https://github.com/quarkusio/quarkus/issues/52239
echo.
echo SETUP INSTRUCTIONS:
echo.
echo 1. Open TWO separate terminals
echo.
echo 2. Terminal 1 - Start hello-service:
echo    cd hello-service
echo    mvn quarkus:dev
echo.
echo 3. Terminal 2 - Start caller-service:
echo    cd caller-service
echo    mvn quarkus:dev
echo.
echo 4. Test the issue reproduction:
echo    curl http://localhost:8084/call-hello
echo.
echo 5. OBSERVE the TraceId in both consoles:
echo    - caller-service should show TraceId: [CALLER-SERVICE] TraceId: xxx
echo    - hello-service should show TraceId: [HELLO-SERVICE] TraceId: xxx
echo    - Both should have the SAME TraceId if propagation works
echo.
echo ========================================
pause
