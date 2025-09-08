# ==================================================
# LockFlow - Script de teste do fluxo completo
# Pré-auth -> Login -> Challenge (OTP) -> Verify
# ==================================================

# 1. Gerar preauth com visitorId novo (sempre diferente para forçar challenge)
$body = @{
    email = "teste@lockflow.com"
    visitorId = "xyz" + (Get-Random -Maximum 9999)
    metrics = @{
        typing = @{ avgIntervalMs = 150; keyCount = 20 }
        mouse   = @{ moves = 5 }
        device  = @{ tz = "America/Sao_Paulo"; mem = 4; cores = 2 }
    }
} | ConvertTo-Json -Depth 10

$resp = Invoke-RestMethod -Uri "http://localhost:8088/api/preauth" -Method Post -Body $body -ContentType "application/json"
Write-Host "Preauth decision:" $resp.decision
$token = $resp.preauth_token
$headers = @{ Authorization = "Bearer $token" }

# 2. Fazer login
$body = @{ email = "teste@lockflow.com"; password = "senha123" } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "http://localhost:8088/api/login" -Method Post -Headers $headers -Body $body -ContentType "application/json"
Write-Host "Login status:" $login.status

# 3. Se for challenge, iniciar OTP
if ($login.status -eq "challenge_required") {
    $start = Invoke-RestMethod -Uri "http://localhost:8088/api/challenge/start" -Method Post -Headers $headers -ContentType "application/json"
    Write-Host "Challenge iniciado:" ($start | ConvertTo-Json -Depth 10)

    # 4. Validar OTP (usa debug_code quando ALLOW_DEBUG_CODES=true no .env)
    $code = $start.debug_code
    $verifyBody = @{ code = $code } | ConvertTo-Json
    $verify = Invoke-RestMethod -Uri "http://localhost:8088/api/challenge/verify" -Method Post -Headers $headers -Body $verifyBody -ContentType "application/json"
    Write-Host "Verify response:" ($verify | ConvertTo-Json -Depth 10)
}
