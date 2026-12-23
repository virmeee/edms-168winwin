@echo off
chcp 65001 >nul
REM ============================================================================
REM Phục hồi cơ sở dữ liệu MySQL / MariaDB (XAMPP) cho EDMS 168winwin
REM Cách dùng: restore.bat backups\ten_file.sql
REM ============================================================================
setlocal
if "%~1"=="" (
    echo Vui long truyen duong dan file .sql. Vi du: restore.bat backups\edms_168winwin_20261223.sql
    pause
    exit /b 1
)

set SQL_FILE=%~1
if not exist "%SQL_FILE%" (
    echo Khong tim thay file: %SQL_FILE%
    pause
    exit /b 1
)

set DB_USER=root
set DB_PASS=
set MYSQL=mysql
if exist "C:\xampp\mysql\bin\mysql.exe" set MYSQL="C:\xampp\mysql\bin\mysql.exe"

echo Dang phuc hoi tu %SQL_FILE% ...
if "%DB_PASS%"=="" (
    %MYSQL% -u %DB_USER% < "%SQL_FILE%"
) else (
    %MYSQL% -u %DB_USER% -p%DB_PASS% < "%SQL_FILE%"
)

if %ERRORLEVEL% EQU 0 (
    echo Phuc hoi THANH CONG!
) else (
    echo Phuc hoi THAT BAI. Kiem tra XAMPP MySQL da bat chua!
)
pause
