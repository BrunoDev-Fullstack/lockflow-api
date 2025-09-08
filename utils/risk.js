// ==================================================
// LockFlow - risk.js
// Módulo de cálculo de risco baseado em sinais do usuário
// ==================================================

// Esta função recebe:
// - se o fingerprint já é conhecido (isKnownFingerprint)
// - métricas comportamentais (digitação, mouse, device)
//
// Ela retorna:
// - score: número de 0 a 100 (quanto maior, mais suspeito)
// - reasons: lista de motivos que explicam o score
//
// A API usa o score para decidir:
// - score baixo → allow
// - score alto  → challenge
// ==================================================

export function scoreRisk({ isKnownFingerprint, metrics = {} }) {
  let score = 50; // ponto de partida neutro
const reasons = [];

  // ---------------------------
  // Fingerprint (ID do navegador/dispositivo)
  // ---------------------------
if (isKnownFingerprint) {
    score -= 25; // reduz risco se já conhecemos esse device
    reasons.push('Fingerprint conhecida');
} else {
    score += 15; // aumenta risco se o fingerprint é novo
    reasons.push('Fingerprint nova');
}

  // ---------------------------
  // Métricas de digitação
  // ---------------------------
const avg = metrics?.typing?.avgIntervalMs ?? null;

if (avg && avg >= 60 && avg <= 300) {
    // Intervalo típico de humano entre teclas
    score -= 10;
    reasons.push('Padrão de digitação consistente com humano');
} else if (avg) {
    // Fora do esperado → pode ser bot/script
    score += 10;
    reasons.push('Padrão de digitação fora do esperado');
} else {
    reasons.push('Sem dados de digitação suficientes');
}

  // ---------------------------
  // Movimento de mouse
  // ---------------------------
if ((metrics?.mouse?.moves || 0) >= 20) {
    score -= 5; // humanos geralmente mexem o mouse
    reasons.push('Movimento de mouse suficiente');
} else {
    score += 5; // sem movimento = suspeito
    reasons.push('Pouco movimento de mouse');
}

  // ---------------------------
  // Informações do dispositivo (opcional)
  // ---------------------------
if (metrics?.device?.cores && metrics.device.cores < 2) {
    score += 5; // máquinas virtuais muito básicas → suspeito
    reasons.push('Dispositivo com poucos núcleos de CPU');
}

  // ---------------------------
  // Normalização do score
  // ---------------------------
if (score < 0) score = 0;
if (score > 100) score = 100;

return { score, reasons };
}
