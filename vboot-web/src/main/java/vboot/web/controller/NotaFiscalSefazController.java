package vboot.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vboot.core.nfe.sefaz.SefazSoapClient;

@RestController
@RequestMapping("/api/sefaz")
public class NotaFiscalSefazController {

    @Autowired
    private SefazSoapClient sefazSoapClient;

    /**
     * Recebe o XML assinado da NFe como texto e envia para a SEFAZ
     * Receives signed NFe XML as raw text and sends it to SEFAZ
     */
    @PostMapping("/enviar")
    public ResponseEntity<String> enviarXmlParaSefaz(@RequestBody String xmlAssinado) {
        try {
            // Chama o cliente SOAP para enviar a nota
            // Calls SOAP client to send the invoice
            sefazSoapClient.enviarNotaParaSefaz(xmlAssinado);

            return ResponseEntity.ok("XML enviado para SEFAZ com sucesso.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao enviar XML para SEFAZ: " + e.getMessage());
        }
    }
}
