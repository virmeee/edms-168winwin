@echo off
chcp 65001 >nul
cd /d "%~dp0"
setlocal

set "MVN_CMD="
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    set "MVN_CMD=mvn"
) else if exist "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" (
    set "MVN_CMD=C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
)

if not defined MVN_CMD (
    echo [LOI] Khong tim thay Maven tren may.
    echo Hay cai Maven hoac mo du an bang Apache NetBeans / IntelliJ IDEA de chay lop com.edms.Main.
    pause
    exit /b 1
)

echo Dang khoi chay EDMS 168winwin (Java Swing + FlatLaf)...
call "%MVN_CMD%" compile exec:java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [LOI] Ung dung ket thuc voi ma loi %ERRORLEVEL%.
    echo Kiem tra JDK 17+ va ket noi mang lan dau tai thu vien Maven.
    pause
    exit /b %ERRORLEVEL%
)
