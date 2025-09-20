# LockFlow API

Sistema de autenticação **2FA invisível** para e-commerce e sistemas web.  

O **LockFlow** coleta sinais de **fingerprint**, **métricas de digitação**, **movimento de mouse** e **informações do dispositivo**.  
Com base nesses dados, decide se o acesso é seguro e, em caso de risco, aplica um **segundo fator de autenticação (OTP via e-mail)**.

---

## 🚀 Funcionalidades

- **Pré-autenticação invisível** (`/api/preauth`)
  - Recebe fingerprint e métricas do front-end.
  - Avalia risco com base em fingerprints conhecidos e padrões de uso.
  - Retorna decisão: `allow` ou `challenge`.

- **Login protegido** (`/api/login`)
  - Permite login imediato se a decisão for `allow`.
  - Se a decisão for `challenge`, exige código OTP.

- **Desafio OTP** (`/api/challenge/start` e `/api/challenge/verify`)
  - Envia código temporário por e-mail.
  - Valida o código para concluir o login seguro.

- **Monitoramento**
  - Endpoint `/api/health` → status do serviço.
  - Endpoint `/api/admin/logs` → registros de decisões (allow/challenge).

---

## 🛠 Tecnologias

- [Node.js](https://nodejs.org) + [Express](https://expressjs.com)  
- [CORS](https://github.com/expressjs/cors) → integração com front-end (WordPress/e-commerce).  
- [JWT](https://jwt.io) → tokens de sessão e pré-autenticação.  
- [Nodemailer](https://nodemailer.com) → envio de OTP por e-mail.  
- [nanoid](https://github.com/ai/nanoid) → geração de IDs únicos.  
- [SQLite](https://www.sqlite.org) → persistência local de fingerprints e logs.  
- [Chart.js](https://www.chartjs.org) → dashboard de decisões.  

---

## 📂 Estrutura do Projeto

lockflow-api/
│
├── docs/ # Documentação
│ └── Relatorio_Tecnico_Final_LockFlow.docx
│
├── utils/ # Utilitários internos
│ ├── risk.js # Cálculo de risco (fingerprint, digitação, mouse, device)
│ └── email.js # Envio de OTP por e-mail
│
├── login.html # Simulação de login simples
├── ecommerce.html # Simulação de e-commerce (checkout com LockFlow)
├── dashboard.html # Dashboard admin (Chart.js)
│
├── db.js # Configuração do SQLite
├── server.js # API principal
├── package.json # Dependências e scripts
├── .env.example # Exemplo de configuração
└── lockflow-test*.ps1 # Scripts de teste via PowerShell


---

## ▶️ Como Rodar Localmente

### 1. Instalar dependências
```bash
npm install

node server.js


http://localhost:8088

Testar no navegador

Login: abra login.html

E-commerce: abra ecommerce.html

Dashboard: abra dashboard.html

📊 Relatório Técnico Final

Disponível em: docs/Relatorio_Tecnico_Final_LockFlow.docx

🎥 Vídeo Pitch Final

👉 URL do vídeo: 