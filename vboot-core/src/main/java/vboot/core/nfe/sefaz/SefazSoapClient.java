package vboot.core.nfe.sefaz;

import org.springframework.stereotype.Service;
import javax.net.ssl.*;
import java.io.*;
import java.net.URL;
import java.security.*;
import java.security.cert.CertificateException;

import javax.xml.soap.*;

@Service
public class SefazSoapClient {
    private final String CERT_PATH = "C:/certificados/certificado.pfx";
    private final String CERT_PASSWORD = "sua_senha_aqui";
    private final String URL_SEFAZ = "https://homologacao.nfe.fazenda.sp.gov.br/ws/nfeautorizacao4.asmx";

    public void enviarNotaParaSefaz(String xmlAssinado) throws Exception {
        configurarCertificado();
        SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
        SOAPConnection soapConnection = soapConnectionFactory.createConnection();
        SOAPMessage mensagemSoap = montarEnvelopeSoap(xmlAssinado);
        SOAPMessage resposta = soapConnection.call(mensagemSoap, new URL(URL_SEFAZ));
        resposta.writeTo(System.out);
        soapConnection.close();
    }

    private SOAPMessage montarEnvelopeSoap(String xmlAssinado) throws Exception {
        MessageFactory factory = MessageFactory.newInstance(SOAPConstants.SOAP_1_2_PROTOCOL);
        SOAPMessage message = factory.createMessage();
        SOAPEnvelope envelope = message.getSOAPPart().getEnvelope();
        SOAPBody body = envelope.getBody();
        SOAPElement dadosMsg = body.addChildElement("nfeDadosMsg", "", "http://www.portalfiscal.inf.br/nfe/wsdl/NFeAutorizacao4");
        SOAPElement enviNFe = dadosMsg.addChildElement("enviNFe", "", "http://www.portalfiscal.inf.br/nfe");
        enviNFe.addTextNode(xmlAssinado);
        message.saveChanges();
        return message;
    }

    private void configurarCertificado() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException, KeyManagementException, UnrecoverableKeyException {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream certStream = new FileInputStream(CERT_PATH)) {
            keyStore.load(certStream, CERT_PASSWORD.toCharArray());
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(keyStore, CERT_PASSWORD.toCharArray());
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, null);
        HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
    }
}
