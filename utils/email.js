// ==================================================
// LockFlow - email.js
// Módulo para envio de OTP por e-mail usando Nodemailer
// ==================================================

import nodemailer from 'nodemailer';

// --------------------------------------------------
// Função principal: envia o OTP (código de verificação)
// Parâmetros:
//   - to: endereço de e-mail do usuário
//   - code: código OTP (string, ex: "123456")
// --------------------------------------------------
export async function sendOtp({ to, code }) {
  // Criando o transporter (conexão com servidor SMTP)
const transporter = nodemailer.createTransport({
    host: process.env.SMTP_HOST,                // ex: smtp.gmail.com
    port: Number(process.env.SMTP_PORT || 587), // porta (587 = STARTTLS, 465 = SSL/TLS)
    secure: (process.env.SMTP_SECURE || 'false') === 'true', // SSL/TLS?
    auth: {
      user: process.env.SMTP_USER,              // usuário do SMTP
      pass: process.env.SMTP_PASS               // senha/token do SMTP
    }
});

  // Montando a mensagem do e-mail
const mailOptions = {
    from: process.env.FROM_EMAIL || 'LockFlow <no-reply@tecguard.shop>',
    to,
    subject: 'Seu código de verificação (LockFlow)',
    text: `Seu código é ${code} (expira em 5 minutos)`,
    html: `
    <div style="font-family: Arial, sans-serif; line-height: 1.6;">
        <h2>LockFlow - Autenticação Segura</h2>
        <p>Olá,</p>
        <p>Seu código de verificação é:</p>
        <div style="font-size: 22px; font-weight: bold; color: #111827; margin: 10px 0;">
        ${code}
        </div>
        <p>Esse código expira em <b>5 minutos</b>.</p>
        <p>Se você não tentou fazer login, ignore este e-mail.</p>
        <hr />
        <p style="font-size: 12px; color: #6b7280;">
        Este é um e-mail automático, não responda.
        </p>
    </div>
    `
};

  // Enviando o e-mail
try {
    await transporter.sendMail(mailOptions);
    console.log(`OTP enviado para ${to}`);
} catch (err) {
    console.error('Erro ao enviar OTP:', err);
    throw new Error('Falha no envio de e-mail');
}
}
