@echo off
REM ==============================================
REM 支付宝 SDK 安装脚本
REM ==============================================
REM 此脚本用于下载并安装支付宝 SDK 到本地 Maven 仓库
REM
REM 前置要求:
REM 1. 已安装 Maven
REM 2. 已配置 JAVA_HOME
REM
REM 使用方法:
REM 1. 从支付宝开放平台下载 SDK:
REM    访问：https://opendocs.alipay.com/open/02ub5q
REM    下载 alipay-sdk-java.jar
REM 2. 将 JAR 文件放到此脚本同级的 lib 目录
REM 3. 运行此脚本
REM ==============================================

setlocal

REM 设置变量
set SCRIPT_DIR=%~dp0
set LIB_DIR=%SCRIPT_DIR%lib
set JAR_FILE=%LIB_DIR%\alipay-sdk-java-4.39.0.ALL.jar
set GROUP_ID=com.alipay.sdk
set ARTIFACT_ID=alipay-sdk-java
set VERSION=4.39.0.ALL

REM 检查 JAR 文件是否存在
if not exist "%JAR_FILE%" (
    echo [错误] 找不到 Alipay SDK JAR 文件：%JAR_FILE%
    echo.
    echo 请先下载 SDK:
    echo 1. 访问 https://opendocs.alipay.com/open/02ub5q
    echo 2. 下载 alipay-sdk-java.jar
    echo 3. 将 JAR 文件放到 %LIB_DIR% 目录
    echo.
    pause
    exit /b 1
)

echo [信息] 开始安装支付宝 SDK 到本地 Maven 仓库...
echo [信息] JAR 文件：%JAR_FILE%
echo [信息] 坐标：%GROUP_ID%:%ARTIFACT_ID%:%VERSION%
echo.

REM 执行 Maven 安装
mvn install:install-file ^
    -Dfile="%JAR_FILE%" ^
    -DgroupId=%GROUP_ID% ^
    -DartifactId=%ARTIFACT_ID% ^
    -Dversion=%VERSION% ^
    -Dpackaging=jar

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [成功] 支付宝 SDK 安装完成！
    echo.
    echo 现在可以运行：mvn compile
) else (
    echo.
    echo [错误] SDK 安装失败，请检查 Maven 配置
)

pause
