# HttpUrlServer (SSM) launcher
# - already listening on 8080 -> do not start a second instance
# - otherwise start portable Tomcat 9 in its own (minimized) window
# - print clickable URLs and keep this window open

$ErrorActionPreference = 'Stop'
$root   = $PSScriptRoot
$tomcat = Join-Path $root 'unpacked\apache-tomcat-9.0.123'
$port   = 8080

function Test-ServerPort {
    param([int] $p)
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

if (-not (Test-Path (Join-Path $tomcat 'bin\catalina.bat'))) {
    Write-Host "Tomcat 不存在：$tomcat" -ForegroundColor Red
    Read-Host "按 Enter 关闭窗口"
    exit 1
}

$env:JAVA_HOME     = 'C:\Program Files\Java\jdk-17'
$env:CATALINA_HOME = $tomcat

# H2 文件库所在目录（${catalina.base}/data），H2 不会自己建目录
New-Item -ItemType Directory -Force -Path (Join-Path $tomcat 'data') | Out-Null

if (Test-ServerPort $port) {
    Write-Host "[跳过启动] 8080 端口上已经有服务器在跑，不再开第二个实例。" -ForegroundColor Yellow
} else {
    Write-Host "[启动中] HttpUrlServer (SSM) -> portable Tomcat 9 ..." -ForegroundColor Cyan
    # 独立窗口启动，关掉本窗口也不会带走服务器；最小化避免挡住你
    Start-Process -FilePath (Join-Path $tomcat 'bin\catalina.bat') `
        -ArgumentList 'run' -WorkingDirectory $tomcat -WindowStyle Minimized | Out-Null

    $deadline = (Get-Date).AddSeconds(120)
    while ((Get-Date) -lt $deadline -and -not (Test-ServerPort $port)) {
        Start-Sleep -Milliseconds 500
    }
    if (Test-ServerPort $port) {
        Write-Host "[就绪] 服务器已启动。" -ForegroundColor Green
    } else {
        Write-Host "[超时] 120 秒内没起来，请看最小化的 Tomcat 窗口日志。" -ForegroundColor Red
    }
}

Write-Host ''
Write-Host '================ 接口地址（Windows Terminal 里 Ctrl+左键 直接打开）================' -ForegroundColor Green
Write-Host ('  GET  hello : http://localhost:{0}/hello-servlet?name=张三&age=25' -f $port)
Write-Host ('  POST hello : http://localhost:{0}/hello-servlet' -f $port)
Write-Host ('  GET  list  : http://localhost:{0}/list-servlet' -f $port)
Write-Host ''
Write-Host '  模拟器里用 10.0.2.2 代替 localhost：' -ForegroundColor DarkGray
Write-Host ('    http://10.0.2.2:{0}/hello-servlet?name=张三&age=25' -f $port) -ForegroundColor DarkGray
Write-Host ('    http://10.0.2.2:{0}/list-servlet' -f $port) -ForegroundColor DarkGray
Write-Host ''
Write-Host ('  回写接口（POST JSON，浏览器地址栏打不开，App 表格里改完自动调）：http://localhost:{0}/update-movie' -f $port) -ForegroundColor DarkGray
Write-Host ('  数据库文件：' + (Join-Path $tomcat 'data\httpurl.mv.db')) -ForegroundColor DarkGray
Write-Host ''
Write-Host '停止服务：关闭最小化的 Tomcat 窗口，或运行 停止服务器.cmd' -ForegroundColor DarkGray
Write-Host '==============================================================================' -ForegroundColor Green
Read-Host '按 Enter 关闭本窗口（服务器继续在后台运行）'
