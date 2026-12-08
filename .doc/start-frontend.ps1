$ErrorActionPreference = 'Continue'

$root = Split-Path -Parent $PSScriptRoot
$frontDir = Join-Path $root 'frontend\CLoudEventFron'
$nginxDir = 'D:\Development\Java\Development\nginx-1.20.2'

Write-Host '================================================'
Write-Host '           云事件 前端构建与发布'
Write-Host '================================================'
Write-Host "前端目录: $frontDir"

if (-not (Test-Path (Join-Path $frontDir 'package.json'))) {
    Write-Host '[错误] 未找到前端项目目录' -ForegroundColor Red
    Read-Host '按回车键退出'
    exit 1
}

if (-not (Test-Path (Join-Path $frontDir 'node_modules'))) {
    Write-Host '[提示] 未检测到 node_modules，正在安装依赖...'
    Push-Location $frontDir
    npm install
    $code = $LASTEXITCODE
    Pop-Location
    if ($code -ne 0) {
        Write-Host '[错误] 依赖安装失败' -ForegroundColor Red
        Read-Host '按回车键退出'
        exit 1
    }
}

Write-Host ''
Write-Host '正在构建前端（npm run build）...'
Push-Location $frontDir
npm run build
$code = $LASTEXITCODE
Pop-Location
if ($code -ne 0) {
    Write-Host '[错误] 前端构建失败，请查看上方输出' -ForegroundColor Red
    Read-Host '按回车键退出'
    exit 1
}
Write-Host '[ OK ] 构建完成，产物位于 dist 目录'

$nginxUp = [bool](Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue)
if ($nginxUp) {
    Write-Host '[Nginx ] 正在重载配置以加载新产物...'
    Push-Location $nginxDir
    .\nginx.exe -s reload
    Pop-Location
    Write-Host '[ OK ] Nginx 已重载'
} else {
    Write-Host '[警告] Nginx 80 端口未运行，请先运行 启动中间件' -ForegroundColor Yellow
}

Write-Host ''
Write-Host '================================================'
Write-Host '前端地址: http://localhost'
Write-Host '================================================'

Read-Host '按回车键退出'
