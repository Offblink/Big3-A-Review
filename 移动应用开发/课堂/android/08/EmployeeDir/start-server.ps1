# 员工通讯录 EmployeeDir · 启动脚本
# 1) 打包 war   2) 覆盖部署到课堂08 的共享 Tomcat(8080, 上下文 /employeedir)
# 3) 8080 没在跑就拉起 Tomcat   4) 轮询接口就绪后打印地址

$ErrorActionPreference = 'Stop'
$root    = $PSScriptRoot
$server  = Join-Path $root 'server'
$tomcat  = (Resolve-Path (Join-Path $root '..\unpacked\apache-tomcat-9.0.123')).Path
$webapps = Join-Path $tomcat 'webapps'
$data    = Join-Path $tomcat 'data'
$api     = 'http://127.0.0.1:8080/employeedir/api/emps'

function Test-Port([int] $p) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect('127.0.0.1', $p, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(500)) { return $false }
        $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

Write-Host '[1/4] 打包服务端 ...' -ForegroundColor Cyan
Push-Location $server
& .\mvnw.cmd -B -q -o -llr package -DskipTests
$code = $LASTEXITCODE
Pop-Location
if ($code -ne 0) { throw "mvn package 失败 (exit=$code)" }

Write-Host '[2/4] 部署 employeedir.war ...' -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path $data | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $data 'avatars') | Out-Null

$running = Test-Port 8080
$exploded = Join-Path $webapps 'employeedir'

if ($running) {
    # 服务在跑：只覆盖 war，让 Tomcat 自己热部署。
    # 千万别手动删 webapps\employeedir —— 里面的 jar 正被 JVM 占着，
    # 删一半会让 Tomcat 解包到残缺目录，之后所有接口 404（踩过）。
    Copy-Item (Join-Path $server 'target\EmployeeDirServer.war') (Join-Path $webapps 'employeedir.war') -Force
    Write-Host '[3/4] Tomcat 已在运行，等待热部署 ...' -ForegroundColor Yellow
} else {
    # 服务没跑：等 JVM 真正退出后再清旧的解包目录（重试几次，文件可能还被锁着）
    for ($k = 0; $k -lt 10; $k++) {
        try {
            if (Test-Path $exploded) { Remove-Item -Recurse -Force $exploded -ErrorAction Stop }
            break
        } catch {
            Start-Sleep -Milliseconds 500
        }
    }
    Copy-Item (Join-Path $server 'target\EmployeeDirServer.war') (Join-Path $webapps 'employeedir.war') -Force
    Write-Host '[3/4] 启动 Tomcat ...' -ForegroundColor Cyan
    Start-Sleep -Seconds 1
    Start-Process -FilePath (Join-Path $tomcat 'bin\catalina.bat') -ArgumentList 'run' `
        -WorkingDirectory $tomcat -WindowStyle Minimized
}

Write-Host '[4/4] 等待接口就绪 ...' -ForegroundColor Cyan
$ok = $false
for ($i = 1; $i -le 120; $i++) {
    Start-Sleep -Seconds 1
    $status = (& curl.exe -s -o NUL -w '%{http_code}' $api 2>$null)
    if ($status -eq '200') { $ok = $true; break }
    if ($i % 15 -eq 0) { Write-Host ("      已等 " + $i + " 秒 ...") }
}

Write-Host ''
if (-not $ok) {
    Write-Host '接口 120 秒内没起来，看 Tomcat 日志：' -ForegroundColor Red
    Write-Host ('  ' + (Join-Path $tomcat 'logs\catalina.' + (Get-Date -Format 'yyyy-MM-dd') + '.log'))
    Read-Host '按回车关闭本窗口'
    exit 1
}

Write-Host '接口就绪：' -ForegroundColor Green
Write-Host ('  PC / 浏览器 : ' + $api)
Write-Host ('  模拟器      : ' + $api.Replace('127.0.0.1', '10.0.2.2'))
Write-Host ('  H2 文件     : ' + (Join-Path $data 'employeedir.mv.db'))
Write-Host ('  头像目录    : ' + (Join-Path $data 'avatars'))
Write-Host ''
Write-Host 'App 侧：' -ForegroundColor Green
Write-Host '  cd android && gradlew -I ..\..\unpacked\aliyun-init.gradle assembleDebug'
Write-Host '  adb install -r app\build\outputs\apk\debug\app-debug.apk'
Write-Host '  adb shell am start -n com.employeedir/.MainActivity'
Write-Host ''
Read-Host '按回车关闭本窗口（Tomcat 继续在后台运行）'
