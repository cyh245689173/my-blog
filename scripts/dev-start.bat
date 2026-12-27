@echo off
setlocal

REM ============================================================
REM  Pixel Blog - local dev stack launcher (all ASCII, no encoding issues)
REM  Requires: local MySQL 8.0 binaries, JDK 21 (D:\developtools\jdk21), pnpm
REM  Database: standalone instance at .local\mysql-data (port 3307, user pixel/pixel123456)
REM  First run requires a built jar: cd backend && mvn package -DskipTests
REM ============================================================

set "ROOT=%~dp0.."
set "MYSQL_BIN=D:\Program Files\MySQL\MySQL Server 8.0\bin"
set "JAVA_BIN=D:\developtools\jdk21\bin"
set "DATA_DIR=%ROOT%\.local\mysql-data"
set "PORT=3307"

echo ==== 1/3 MySQL (port %PORT%) ====
"%MYSQL_BIN%\mysql.exe" -h 127.0.0.1 -P %PORT% -u pixel -ppixel123456 -e "SELECT 1" >nul 2>&1
if %errorlevel%==0 (
    echo     database already running
) else (
    if not exist "%DATA_DIR%\mysql" (
        echo     first run: initializing data directory...
        "%MYSQL_BIN%\mysqld.exe" --initialize-insecure --datadir="%DATA_DIR%" --log-error="%ROOT%\.local\mysql-init.log"
        rem create pixel user after first init (root has empty password)
        start "pixel-blog-mysql" /min "%MYSQL_BIN%\mysqld.exe" --datadir="%DATA_DIR%" --port=%PORT% --bind-address=127.0.0.1 --mysqlx=OFF --log-error="%ROOT%\.local\mysql-error.log" --pid-file="%ROOT%\.local\mysqld.pid" --console
        timeout /t 8 /nobreak >nul
        "%MYSQL_BIN%\mysql.exe" -h 127.0.0.1 -P %PORT% -u root -e "CREATE USER IF NOT EXISTS 'pixel'@'%%' IDENTIFIED BY 'pixel123456'; GRANT ALL PRIVILEGES ON pixel_blog.* TO 'pixel'@'%%'; FLUSH PRIVILEGES;" >nul 2>&1
    ) else (
        start "pixel-blog-mysql" /min "%MYSQL_BIN%\mysqld.exe" --datadir="%DATA_DIR%" --port=%PORT% --bind-address=127.0.0.1 --mysqlx=OFF --log-error="%ROOT%\.local\mysql-error.log" --pid-file="%ROOT%\.local\mysqld.pid" --console
        echo     waiting for database...
        timeout /t 6 /nobreak >nul
    )
)

echo ==== 2/3 Backend (8080) ====
curl -s -o nul http://127.0.0.1:8080/api/health 2>nul
if %errorlevel%==0 (
    echo     backend already running
) else (
    if not exist "%ROOT%\backend\target\pixel-blog-backend-0.1.0.jar" (
        echo     [ERROR] backend jar not found. Run: cd backend ^&^& mvn package -DskipTests
        pause
        exit /b 1
    )
    start "pixel-blog-backend" /min cmd /k "set SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3307/pixel_blog?useUnicode=true^&characterEncoding=utf8^&serverTimezone=Asia/Shanghai^&useSSL=false^&allowPublicKeyRetrieval=true&& cd /d "%ROOT%\backend" && "%JAVA_BIN%\java.exe" -jar target\pixel-blog-backend-0.1.0.jar"
)

echo ==== 3/3 Frontend (5173) ====
start "pixel-blog-frontend" /min cmd /k "cd /d "%ROOT%\frontend" && pnpm dev"

echo.
echo ============================================================
echo  Stack launched:
echo    Blog       http://localhost:5173
echo    Moments    http://localhost:5173/moments
echo    Admin      http://localhost:5173/admin/login  (admin / admin123456)
echo    API docs   http://localhost:8080/doc.html
echo  Stop: close the three minimized cmd windows.
echo ============================================================
endlocal
