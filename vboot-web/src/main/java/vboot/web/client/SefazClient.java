package vboot.web.client;

import vboot.web.model.NotaFiscal;
import org.springframework.stereotype.Component;

// Cliente simulado da SEFAZ
// Simulated SEFAZ client
@Component
public class SefazClient {

    // Simula o envio da nota para a SEFAZ e retorna se foi bem-sucedido
    // Simulates sending the invoice to SEFAZ and returns success status
    public boolean enviarNota(NotaFiscal nota) {
        System.out.println("Nota enviada para SEFAZ (simulado): " + nota.getValor() + " - " + nota.getDestinatario());
        return true; // Simula sucesso no envio
    }
}
