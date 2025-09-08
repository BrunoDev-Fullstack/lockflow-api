# ==================================================
# LockFlow - Script de Testes via PowerShell
# Autor: Bruno / TecGuard
# ==================================================

$baseUrl = "https://3899e73b46c5.ngrok-free.app"   # <- cole aqui o link do ngrok ativo

Write-Host "=== Teste LockFlow API ===" -ForegroundColor Cyan

# 1. Testar /api/health
Write-Host "`n[1] Testando /api/health..." -ForegroundColor Yellow
$health = Invoke-RestMethod "$baseUrl/api/health" -Method GET
$health | Format-Table

# 2. Pré-autenticação
Write-Host "`n[2] Testando /api/preauth..." -ForegroundColor Yellow
$preauth = Invoke-RestMethod "$baseUrl/api/preauth" -Method POST `
-Body (@{
    email = "cliente@fiap.com";
    visitorId = "ps-test-01";
    metrics = @{
        typing = @{ avgIntervalMs = 120; keyCount = 5 };
        mouse  = @{ moves = 10 };
        device = @{ tz = "America/Sao_Paulo"; mem = 8; cores = 4 }
    };
    ua = "PowerShell-Test"
} | ConvertTo-Json -Depth 5) `
-ContentType "application/json"

$preauth | Format-List

$token = $preauth.preauth_token

# 3. Se decisão = allow → Login direto
if ($preauth.decision -eq "allow") {
    Write-Host "`n[3] Testando /api/login (decisão allow)..." -ForegroundColor Yellow
    $login = Invoke-RestMethod "$baseUrl/api/login" -Method POST `
    -Headers @{ Authorization = "Bearer $token" } `
    -Body (@{ password = "123456" } | ConvertTo-Json) `
    -ContentType "application/json"

    $login | Format-List
}
else {
    # 4. Caso challenge → Iniciar OTP
    Write-Host "`n[3] Iniciando /api/challenge/start (decisão challenge)..." -ForegroundColor Yellow
    $challenge = Invoke-RestMethod "$baseUrl/api/challenge/start" -Method POST `
        -Headers @{
    
        }
    
    }
