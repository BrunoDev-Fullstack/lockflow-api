package vboot.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vboot.web.client.SefazClient;
import vboot.web.model.NotaFiscal;

// Serviço de Nota Fiscal
// Invoice Service
@Service
public class NotaFiscalService {

    @Autowired
    private SefazClient sefazClient;

    // Gera o XML da nota fiscal no formato esperado pela SEFAZ
    // Generates the invoice XML in the format expected by SEFAZ
    public String gerarXmlNotaFiscal(NotaFiscal nota) {
        String xmlSimulado = "<nf><valor>" + nota.getValor() + "</valor><destinatario>" + nota.getDestinatario() + "</destinatario></nf>";
        return xmlSimulado;
    }

    // Envia o XML da nota fiscal para a SEFAZ (simulado)
    // Sends the invoice XML to SEFAZ (simulated)
    public String enviarParaSefaz(NotaFiscal nota) {
        String xml = gerarXmlNotaFiscal(nota);
        boolean sucesso = sefazClient.enviarNota(nota);

        if (sucesso) {
            // NF-e enviada com sucesso (simulação)
            // NF-e successfully sent (simulation)
            return "NF-e enviada com sucesso (simulação)";
        } else {
            // Falha no envio da NF-e
            // Failed to send NF-e
            return "Falha ao enviar NF-e";
        }
    }
}
