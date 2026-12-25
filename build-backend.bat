@echo off
REM KrikBuzz Backend Build Script

echo.
echo ============================================================
echo KrikBuzz Backend Build
echo ============================================================
echo.

cd backend

echo [1/3] Cleaning...
call mvn clean

echo.
echo [2/3] Building...
call mvn install -X 2>&1 | findstr /R "ERROR WARNING BUILD" > build-errors.txt

echo.
echo [3/3] Build Summary...
type build-errors.txt

echo.
echo [4/4] Checking JAR file...
dir target\krikbuzz-backend-*.jar 2>nul || echo JAR not found - build failed

echo.
pause
