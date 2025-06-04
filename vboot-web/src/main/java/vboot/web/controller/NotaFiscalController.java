package vboot.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import vboot.web.model.NotaFiscal;
import vboot.web.service.NotaFiscalService;

/**
 * Controlador de Nota Fiscal
 * Invoice Controller
 */
@RestController
@RequestMapping("/api/notas")
public class NotaFiscalController {

    @Autowired
    private NotaFiscalService notaFiscalService;

    /**
     * Recebe os dados da nota fiscal enviados pelo sistema em formato XML
     * Receives invoice data sent by the system in XML format
     */
    @PostMapping("/emitir")
    public ResponseEntity<String> emitirNota(@RequestBody String notaXml) {
        // TODO: Implementar lógica para enviar o XML à SEFAZ do Brasil
        // TODO: Implement logic to send XML to SEFAZ (Brazilian Tax Authority)

        System.out.println("Recebido XML da NF: " + notaXml);

        // TODO: Retornar resposta real (autorizado, rejeitado, etc.)
        // TODO: Return actual response (authorized, rejected, etc.)
        return new ResponseEntity<>("✅ Nota recebida e enviada à SEFAZ (simulado)\n✅ Invoice received and sent to SEFAZ (simulated)", HttpStatus.OK);
    }

    /**
     * Consulta o status da nota fiscal a partir da chave de acesso
     * Checks the invoice status using the access key
     */
    @GetMapping("/status/{chave}")
    public ResponseEntity<String> consultarNota(@PathVariable String chave) {
        // TODO: Consultar status na SEFAZ usando a chave da nota
        // TODO: Check status in SEFAZ using the invoice access key

        String resposta = "🔍 Status da NF-e com chave " + chave + ": AUTORIZADA (simulado)\n"
                        + "🔍 Status of NF-e with access key " + chave + ": AUTHORIZED (simulated)";
        return new ResponseEntity<>(resposta, HttpStatus.OK);
    }

    /**
     * Simula o envio de uma nota fiscal como objeto para a SEFAZ
     * Simulates sending an invoice object to SEFAZ
     */
    @PostMapping("/enviar")
    public String enviarNotaObj(@RequestBody NotaFiscal nota) {
        return notaFiscalService.enviarParaSefaz(nota);
    }
}
