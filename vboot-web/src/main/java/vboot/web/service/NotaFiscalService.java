package vboot.web.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vboot.web.client.SefazClient;
import vboot.web.model.NotaFiscal;
import vboot.web.repository.NotaFiscalRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Serviço de Nota Fiscal
 * Invoice Service
 */
@Service
public class NotaFiscalService {

    @Autowired
    private SefazClient sefazClient;

    @Autowired
    private NotaFiscalRepository notaFiscalRepository;

    /**
     * Gera o XML da nota fiscal no formato esperado pela SEFAZ
     * Generates the invoice XML in the format expected by SEFAZ
     */
    public String gerarXmlNotaFiscal(NotaFiscal nota) {
        String xmlSimulado = "<nf><chave>" + nota.getChave() + "</chave><valor>" + nota.getValor() + "</valor></nf>";
        return xmlSimulado;
    }

    /**
     * Envia o XML da nota fiscal para a SEFAZ (simulado)
     * Sends the invoice XML to SEFAZ (simulated)
     */
    public String enviarParaSefaz(NotaFiscal nota) {
        String xml = gerarXmlNotaFiscal(nota);
        boolean sucesso = sefazClient.enviarNota(nota);

        if (sucesso) {
            return "NF-e enviada com sucesso (simulação)";
        } else {
            return "Falha ao enviar NF-e";
        }
    }

    /**
     * Insere uma nota fiscal de teste no banco ao iniciar o sistema
     * Inserts a test invoice into the database when the system starts
     */
    @PostConstruct
    public void testeInsert() {
        NotaFiscal nota = new NotaFiscal();
        nota.setChave("TESTE123456789");
        nota.setStatus("PENDENTE");
        nota.setValor(BigDecimal.valueOf(150.00));
        nota.setCnpjEmitente("12345678000199");
        nota.setDataEmissao(LocalDateTime.now());

        notaFiscalRepository.save(nota);
        System.out.println("✅ Nota de teste inserida com chave: " + nota.getChave());
    }
}
