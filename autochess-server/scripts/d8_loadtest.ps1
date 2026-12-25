param(
    [int]$Count = 100,
    [string]$BaseUrl = "http://localhost:8080"
)

$loginBody = '{"username":"dev","password":"123456"}'
$loginResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/auth/login" -ContentType "application/json" -Body $loginBody
$token = $loginResp.data.token
if (-not $token) { throw "登录失败，未拿到 token" }

$headers = @{ Authorization = "Bearer $token" }
$times = @()

for ($i = 1; $i -le $Count; $i++) {
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/api/v1/assets/me" -Headers $headers -UseBasicParsing -TimeoutSec 10
        $sw.Stop()
        $times += $sw.ElapsedMilliseconds
    } catch {
        $sw.Stop()
        Write-Host "请求 $i 失败: $($_.Exception.Message)"
    }
}

$sorted = $times | Sort-Object
$n = $sorted.Count
$avg = [math]::Round(($times | Measure-Object -Average).Average, 1)
$p50 = $sorted[[int]($n * 0.50)]
$p95 = $sorted[[int]($n * 0.95)]
$p99 = $sorted[[int]($n * 0.99)]
Write-Host "总数=$n avg=${avg}ms p50=${p50}ms p95=${p95}ms p99=${p99}ms"