package vboot.core.nfe.certificado;

import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

/**
 * Serviço responsável por carregar e expor o certificado digital A1 (.pfx)
 * Service responsible for loading and exposing the digital certificate A1 (.pfx)
 */
@Service
public class CertificadoService {

    private X509Certificate certificado;
    private PrivateKey chavePrivada;

    public void carregarCertificado(String caminho, String senha) throws Exception {
        // Abre o arquivo .pfx como fluxo de entrada
        InputStream arquivo = getClass().getClassLoader().getResourceAsStream(caminho);

        // Inicializa o KeyStore no formato PKCS12
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(arquivo, senha.toCharArray());

        // Procura o alias do certificado no arquivo
        Enumeration<String> aliases = keyStore.aliases();
        String alias = aliases.nextElement();

        // Obtém a chave privada e o certificado
        this.chavePrivada = (PrivateKey) keyStore.getKey(alias, senha.toCharArray());
        this.certificado = (X509Certificate) keyStore.getCertificate(alias);
    }

    public PrivateKey getChavePrivada() {
        return chavePrivada;
    }

    public X509Certificate getCertificado() {
        return certificado;
    }
}
