@echo off
chcp 65001 >nul
REM ============================================================================
REM Sao lưu cơ sở dữ liệu MySQL / MariaDB (XAMPP) cho EDMS 168winwin
REM ============================================================================
setlocal
set DB_NAME=edms_168winwin
set DB_USER=root
set DB_PASS=
set BACKUP_DIR=%~dp0backups
if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

for /f "tokens=2 delims==" %%I in ('wmic os get localdatetime /value') do set dt=%%I
set STAMP=%dt:~0,8%_%dt:~8,6%
set OUT_FILE=%BACKUP_DIR%\%DB_NAME%_%STAMP%.sql

set MYSQLDUMP=mysqldump
if exist "C:\xampp\mysql\bin\mysqldump.exe" set MYSQLDUMP="C:\xampp\mysql\bin\mysqldump.exe"

echo Dang sao luu %DB_NAME% vao %OUT_FILE% ...
if "%DB_PASS%"=="" (
    %MYSQLDUMP% -u %DB_USER% --routines --triggers --databases %DB_NAME% > "%OUT_FILE%"
) else (
    %MYSQLDUMP% -u %DB_USER% -p%DB_PASS% --routines --triggers --databases %DB_NAME% > "%OUT_FILE%"
)

if %ERRORLEVEL% EQU 0 (
    echo Sao luu THANH CONG: %OUT_FILE%
) else (
    echo Sao luu THAT BAI. Kiem tra XAMPP MySQL da bat chua!
)
pause
