// ==================================================
// LockFlow - server.js
// API principal que conecta front-end (site) com
// a lógica de risco e desafio OTP
// ==================================================

import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import jwt from 'jsonwebtoken';
import { nanoid } from 'nanoid';
import { scoreRisk } from './utils/risk.js';
import { sendOtp } from './utils/email.js';

const app = express();
app.use(express.json({ limit: '1mb' }));

// --------------------------------------------------
// Configuração CORS (liberar acesso do WordPress/Elementor)
// --------------------------------------------------
app.use(cors({
  origin: process.env.CORS_ORIGIN || '*',
  methods: ['GET', 'POST', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization'],
  credentials: false
}));

// Tratamento manual para preflight (Express 5 exige regex ou /*)
app.options(/.*/, (req, res) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  res.header('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  res.sendStatus(204);
});

// --------------------------------------------------
// Variáveis do ambiente
// --------------------------------------------------
const PORT = process.env.PORT || 8088;
const JWT_SECRET = process.env.JWT_SECRET || 'LOCKFLOW_SECRET';
const ALLOW_DEBUG_CODES = (process.env.ALLOW_DEBUG_CODES || 'true') === 'true'; // ativo no LAB

// --------------------------------------------------
// Armazenamento em memória (LAB – em produção = banco)
// --------------------------------------------------
const knownFingerprints = new Map();   // fingerprints já vistos por e-mail
const preauthTokens = new Map();       // tokens temporários de pré-auth
const pendingChallenges = new Map();   // desafios OTP em andamento

// --------------------------------------------------
// Funções auxiliares para tokens
// --------------------------------------------------
function signPreauth(payload) {
  const jti = nanoid(16); // ID único do token
  // aumentamos para 60 minutos no LAB
  const token = jwt.sign({ ...payload, jti }, JWT_SECRET, { expiresIn: '60m' });
  const { exp } = jwt.decode(token);
  preauthTokens.set(jti, { exp: exp * 1000 });
  return token;
}

function verifyPreauth(token, consume = false) {
  try {
    const d = jwt.verify(token, JWT_SECRET);
    if (!preauthTokens.has(d.jti)) throw new Error('not found');
    if (consume) preauthTokens.delete(d.jti); // consome token se for usado
    return d;
  } catch {
    return null;
  }
}

// --------------------------------------------------
// Endpoints
// --------------------------------------------------

// Verifica se API está rodando
app.get('/api/health', (req, res) => {
  res.json({ ok: true, service: 'lockflow-api' });
});

// Pré-autenticação invisível
app.post('/api/preauth', (req, res) => {
  const { email, visitorId, metrics } = req.body;
  if (!email || !visitorId) {
    return res.status(400).json({ error: 'email e visitorId são obrigatórios' });
  }

  // Checa se fingerprint já é conhecido
  const set = knownFingerprints.get(email) || new Set();
  const isKnown = set.has(visitorId);
  if (!isKnown) set.add(visitorId);
  knownFingerprints.set(email, set);

  // Calcula score de risco
  const { score, reasons } = scoreRisk({ isKnownFingerprint: isKnown, metrics });
  const decision = (!isKnown || score >= 50) ? 'challenge' : 'allow';

  const preauth_token = signPreauth({ email, visitorId, decision });
  res.json({ decision, score, reasons, preauth_token });
});

// Login
app.post('/api/login', (req, res) => {
  const token = (req.headers.authorization || '').split(' ')[1];
  const d = verifyPreauth(token);
  if (!d) return res.status(401).json({ error: 'pré-auth inválida ou expirada' });

  const { decision, email } = d;
  const { password } = req.body;
  if (!password) return res.status(400).json({ error: 'senha obrigatória' });

  if (decision === 'allow') {
    const session = jwt.sign({ sub: email }, JWT_SECRET, { expiresIn: '30m' });
    verifyPreauth(token, true);
    return res.json({ status: 'ok', session });
  }
  res.json({ status: 'challenge_required' });
});

// Inicia desafio OTP
app.post('/api/challenge/start', async (req, res) => {
  const token = (req.headers.authorization || '').split(' ')[1];
  const d = verifyPreauth(token);
  if (!d) return res.status(401).json({ error: 'pré-auth inválida ou expirada' });

  const code = String(Math.floor(100000 + Math.random() * 900000));
  const exp = Date.now() + 15 * 60_000; // OTP continua com TTL = 15 minutos
  pendingChallenges.set(d.email, { code, exp });

  try {
    await sendOtp({ to: d.email, code });
  } catch (e) {
    console.error('Erro ao enviar OTP:', e);
  }

  res.json({ sent: true, ...(ALLOW_DEBUG_CODES ? { debug_code: code } : {}) });
});

// Valida desafio OTP
app.post('/api/challenge/verify', (req, res) => {
  const token = (req.headers.authorization || '').split(' ')[1];
  const d = verifyPreauth(token);
  if (!d) return res.status(401).json({ error: 'pré-auth inválida ou expirada' });

  const { code } = req.body;
  const info = pendingChallenges.get(d.email);

  if (!info) return res.status(400).json({ error: 'nenhum desafio pendente' });
  if (Date.now() > info.exp) return res.status(400).json({ error: 'desafio expirado' });
  if (String(code) !== info.code) return res.status(400).json({ error: 'código inválido' });

  const session = jwt.sign({ sub: d.email }, JWT_SECRET, { expiresIn: '30m' });
  pendingChallenges.delete(d.email);
  verifyPreauth(token, true);
  res.json({ status: 'ok', session });
});

// --------------------------------------------------
// Start server
// --------------------------------------------------
app.listen(PORT, () => {
  console.log(`LockFlow API rodando na porta ${PORT}`);
});
