package vboot.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vboot.core.nfe.assinatura.AssinadorXmlService;
import vboot.core.nfe.certificado.CertificadoService;
import vboot.core.nfe.xml.NFeXmlGenerator;
import vboot.core.nfe.xml.XmlValidator;
import vboot.core.common.model.NotaFiscal;

@RestController
@RequestMapping("/api/notas")
public class NotaFiscalController {

    @Autowired
    private CertificadoService certificadoService;

    @Autowired
    private AssinadorXmlService assinadorXmlService;

    @Autowired
    private NFeXmlGenerator nfeXmlGenerator;

    /**
     * Recebe objeto NotaFiscal, gera, valida e assina o XML
     * Receives NotaFiscal object, generates, validates and signs XML
     */
    @PostMapping("/emitir")
    public ResponseEntity<String> emitirNota(@RequestBody NotaFiscal nota) {
        try {
            // Carrega o certificado digital A1 (.pfx)
            // Loads A1 digital certificate (.pfx)
            certificadoService.carregarCertificado("certificados/xgear.pfx", "1234");

            // Gera XML da NF-e com base na nota recebida
            // Generates NF-e XML from received nota
            String xml = nfeXmlGenerator.gerarXml(nota);

            // Valida XML usando o XSD oficial da SEFAZ
            // Validates XML using official SEFAZ XSD
            boolean valido = XmlValidator.validarXmlContraXsd(xml);
            if (!valido) {
                return ResponseEntity.badRequest().body("❌ XML inválido.");
            }

            // Assina o XML usando o certificado
            // Signs XML using the certificate
            String xmlAssinado = assinadorXmlService.assinarXml(xml);

            // Retorna o XML assinado
            // Returns the signed XML
            return ResponseEntity.ok(xmlAssinado);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("❌ Erro ao emitir NF-e: " + e.getMessage());
        }
    }

    /**
     * Verifica se a API está online
     * Simple health check for API
     */
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }
}
