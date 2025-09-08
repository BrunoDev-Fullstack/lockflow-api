# ==================================================
# LockFlow - Script de teste (caso ALLOW)
# Fluxo: Pré-auth -> Login direto (sem OTP)
# ==================================================

# 1. Gerar preauth com visitorId já conhecido
#    Use o mesmo visitorId que já foi registrado antes
$body = @{
    email = "teste@lockflow.com"
    visitorId = "xyz999"   # <-- reutilizar um ID já usado
    metrics = @{
        typing = @{ avgIntervalMs = 150; keyCount = 20 }
        mouse   = @{ moves = 50 }
        device  = @{ tz = "America/Sao_Paulo"; mem = 8; cores = 4 }
    }
} | ConvertTo-Json -Depth 10

$resp = Invoke-RestMethod -Uri "http://localhost:8088/api/preauth" -Method Post -Body $body -ContentType "application/json"
Write-Host "Preauth decision:" $resp.decision
$token = $resp.preauth_token
$headers = @{ Authorization = "Bearer $token" }

# 2. Fazer login
$body = @{ email = "teste@lockflow.com"; password = "senha123" } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "http://localhost:8088/api/login" -Method Post -Headers $headers -Body $body -ContentType "application/json"

Write-Host "Login response:" ($login | ConvertTo-Json -Depth 10)
