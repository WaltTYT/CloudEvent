$ErrorActionPreference = 'Continue'

$isAdmin = ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Host '正在申请管理员权限，请在弹窗中点“是”...'
    Start-Process -FilePath 'powershell.exe' -Verb RunAs -ArgumentList @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', "`"$PSCommandPath`"") | Out-Null
    exit
}

$redisDir = 'D:\Development\Java\Development\Redis-x64-3.2.100'
$nacosDir = 'D:\Development\Java\Development\nacos-server-3.1.1'
$nginxDir = 'D:\Development\Java\Development\nginx-1.20.2'
$rabbitDir = 'D:\Development\Java\Development\RabbitMQ\rabbitmq_server-4.2.4\sbin'

function Test-Port([int]$port) {
    return [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

function Wait-Port([int]$port, [int]$seconds, [string]$name) {
    for ($i = 0; $i -lt $seconds; $i++) {
        if (Test-Port $port) {
            Write-Host "  [ .. ] $name 已就绪（端口 $port）"
            return
        }
        Start-Sleep -Seconds 1
    }
    Write-Host "  [警告] $name 在 $seconds 秒内未就绪（端口 $port）" -ForegroundColor Yellow
}

Write-Host '================================================'
Write-Host '           云事件 中间件启动'
Write-Host '================================================'

if (Test-Port 6379) {
    Write-Host '[Redis   ] 已在运行，跳过'
} else {
    Write-Host '[Redis   ] 启动中...'
    Start-Process -FilePath (Join-Path $redisDir 'redis-server.exe') -WindowStyle Minimized
    Wait-Port 6379 15 'Redis'
}

if (Test-Port 8848) {
    Write-Host '[Nacos   ] 已在运行，跳过'
} else {
    Write-Host '[Nacos   ] 启动中（单机模式）...'
    Start-Process -FilePath (Join-Path $nacosDir 'bin\startup.cmd') -ArgumentList '-m', 'standalone' -WindowStyle Minimized
    Wait-Port 8848 90 'Nacos'
}

if (Test-Port 80) {
    Write-Host '[Nginx   ] 已在运行，跳过'
} else {
    Write-Host '[Nginx   ] 启动中...'
    Start-Process -FilePath (Join-Path $nginxDir 'nginx.exe') -WorkingDirectory $nginxDir
    Wait-Port 80 10 'Nginx'
}

if (Test-Port 5672) {
    Write-Host '[RabbitMQ] 已在运行，跳过'
} else {
    Write-Host '[RabbitMQ] 启动中...'
    Start-Process -FilePath (Join-Path $rabbitDir 'rabbitmq-server.bat') -WorkingDirectory $rabbitDir -WindowStyle Minimized
    Wait-Port 5672 90 'RabbitMQ'
}

Write-Host ''
Write-Host '================ 状态汇总 ================'
foreach ($item in @(@('Redis', 6379), @('Nacos', 8848), @('Nginx', 80), @('RabbitMQ', 5672))) {
    if (Test-Port $item[1]) {
        Write-Host ("  [ OK ] {0,-9} 端口 {1}" -f $item[0], $item[1])
    } else {
        Write-Host ("  [FAIL] {0,-9} 端口 {1}" -f $item[0], $item[1]) -ForegroundColor Red
    }
}
Write-Host '=========================================='
Write-Host '全部 OK 即可启动后端服务；有 FAIL 请查看对应窗口日志。'

Read-Host '按回车键退出'
