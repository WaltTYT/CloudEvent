$ErrorActionPreference = 'Continue'

$root = Split-Path -Parent $PSScriptRoot
$modules = [ordered]@{
    gateway  = 8090
    user     = 8081
    category = 8082
    article  = 8083
    file     = 8084
}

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
    Write-Host "  [警告] $name 在 $seconds 秒内未就绪（端口 $port），请检查对应窗口" -ForegroundColor Yellow
}

Write-Host '================================================'
Write-Host '           云事件 后端服务启动'
Write-Host '================================================'
Write-Host "项目目录: $root"

if (-not (Test-Port 3306)) {
    Write-Host '[警告] MySQL 3306 未启动，服务将无法连接数据库' -ForegroundColor Yellow
}
if (-not (Test-Port 8848)) {
    Write-Host '[警告] Nacos 8848 未启动，请先运行 启动中间件' -ForegroundColor Yellow
}

foreach ($name in $modules.Keys) {
    $jar = Join-Path $root "cloud-event-$name\target\cloud-event-$name-1.0-SNAPSHOT.jar"
    if (-not (Test-Path $jar)) {
        Write-Host "[错误] 缺少 cloud-event-$name 的构建产物" -ForegroundColor Red
        Write-Host '        请先执行: mvn clean install -DskipTests'
        Read-Host '按回车键退出'
        exit 1
    }
}

Write-Host ''
foreach ($name in $modules.Keys) {
    $jar = Join-Path $root "cloud-event-$name\target\cloud-event-$name-1.0-SNAPSHOT.jar"
    Write-Host "[$name] 启动中（端口 $($modules[$name])）..."
    Start-Process -FilePath 'java' -ArgumentList @('-jar', $jar) -WorkingDirectory $root -WindowStyle Minimized
}

Write-Host ''
Write-Host '等待服务就绪（最长 180 秒）...'
foreach ($name in $modules.Keys) {
    Wait-Port $modules[$name] 180 $name
}

Write-Host ''
Write-Host '================ 状态汇总 ================'
foreach ($name in $modules.Keys) {
    if (Test-Port $modules[$name]) {
        Write-Host ("  [ OK ] {0,-9} 端口 {1}" -f $name, $modules[$name])
    } else {
        Write-Host ("  [FAIL] {0,-9} 端口 {1}" -f $name, $modules[$name]) -ForegroundColor Red
    }
}
Write-Host '=========================================='
Write-Host '网关入口: http://localhost:8090/api/...'
Write-Host '前端访问: http://localhost'

Read-Host '按回车键退出'
