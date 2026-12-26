@echo off
chcp 65001 >nul
setlocal

REM ============================================================
REM  像素博客 - 本地开发一键启动
REM  依赖：本机 MySQL 8.0 二进制（默认路径）、JDK 21、pnpm
REM  数据库：项目 .local/mysql-data 独立实例（3307，root 无密码，不进 git）
REM  首次使用请先打包后端：cd backend && mvn package -DskipTests
REM ============================================================

set "ROOT=%~dp0.."
set "MYSQL_BIN=D:\Program Files\MySQL\MySQL Server 8.0\bin"
set "DATA_DIR=%ROOT%\.local\mysql-data"
set "PORT=3307"

echo ==== 1/3 启动本地开发数据库 (MySQL %PORT%) ====
"%MYSQL_BIN%\mysql.exe" -h 127.0.0.1 -P %PORT% -u root -e "SELECT 1" >nul 2>&1
if %errorlevel%==0 (
    echo    数据库已在运行
) else (
    if not exist "%DATA_DIR%\mysql" (
        echo    首次初始化数据目录...
        "%MYSQL_BIN%\mysqld.exe" --initialize-insecure --datadir="%DATA_DIR%" --log-error="%ROOT%\.local\mysql-init.log"
    )
    start "pixel-blog-mysql" /min "%MYSQL_BIN%\mysqld.exe" --datadir="%DATA_DIR%" --port=%PORT% --bind-address=127.0.0.1 --mysqlx=OFF --log-error="%ROOT%\.local\mysql-error.log" --pid-file="%ROOT%\.local\mysqld.pid" --console
    echo    等待数据库启动...
    timeout /t 6 /nobreak >nul
)

echo ==== 2/3 启动后端 (8080) ====
curl -s -o nul http://127.0.0.1:8080/api/health 2>nul
if %errorlevel%==0 (
    echo    后端已在运行
) else (
    if not exist "%ROOT%\backend\target\pixel-blog-backend-0.1.0.jar" (
        echo    [错误] 未找到后端 jar，请先执行: cd backend ^&^& mvn package -DskipTests
        pause
        exit /b 1
    )
    start "pixel-blog-backend" cmd /k "set SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3307/pixel_blog?useUnicode=true^&characterEncoding=utf8^&serverTimezone=Asia/Shanghai^&useSSL=false^&allowPublicKeyRetrieval=true&& set SPRING_DATASOURCE_USERNAME=root&& set SPRING_DATASOURCE_PASSWORD=&& java -jar "%ROOT%\backend\target\pixel-blog-backend-0.1.0.jar""
)

echo ==== 3/3 启动前端 (5173) ====
start "pixel-blog-frontend" cmd /k "cd /d "%ROOT%\frontend" && pnpm dev"

echo.
echo ============================================================
echo  启动完成：
echo    前台       http://localhost:5173
echo    朋友圈     http://localhost:5173/moments
echo    后台       http://localhost:5173/admin/login  账号 admin / admin123456
echo    接口文档   http://localhost:8080/doc.html
echo  停止：关闭三个命令行窗口即可（数据库窗口为最小化的 mysqld）
echo ============================================================
endlocal
