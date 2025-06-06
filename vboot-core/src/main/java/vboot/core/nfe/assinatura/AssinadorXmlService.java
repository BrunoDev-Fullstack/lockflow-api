package vboot.core.nfe.assinatura;

import org.springframework.stereotype.Service;
import vboot.core.nfe.certificado.CertificadoService;

import javax.xml.crypto.dsig.*;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.*;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Collections;

@Service
public class AssinadorXmlService {

    private final CertificadoService certificadoService;

    public AssinadorXmlService(CertificadoService certificadoService) {
        this.certificadoService = certificadoService;
    }

    // Assina o XML de entrada usando o certificado carregado
    // Signs the input XML using the loaded digital certificate
    public String assinarXml(String xml) throws Exception {
        // Converte a string XML em objeto DOM
        // Converts XML string into a DOM object
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)));

        // Pega chave e certificado
        // Gets key and certificate
        PrivateKey chavePrivada = certificadoService.getChavePrivada();
        X509Certificate certificado = certificadoService.getCertificado();

        // Inicializa a fábrica de assinatura
        // Initializes the signature factory
        XMLSignatureFactory factory = XMLSignatureFactory.getInstance("DOM");

        // Cria referência ao elemento a ser assinado (infNFe com atributo Id)
        // Creates reference to the element to be signed (infNFe with Id attribute)
        Reference ref = factory.newReference("#" + doc.getElementsByTagName("infNFe").item(0).getAttributes().getNamedItem("Id").getNodeValue(),
                factory.newDigestMethod(DigestMethod.SHA256, null),
                Collections.singletonList(factory.newTransform(Transform.ENVELOPED, (C14NMethodParameterSpec) null)),
                null, null);

        // Define o método de assinatura
        // Defines the signature method
        SignedInfo signedInfo = factory.newSignedInfo(
                factory.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE, (C14NMethodParameterSpec) null),
                factory.newSignatureMethod(SignatureMethod.RSA_SHA256, null),
                Collections.singletonList(ref));

        // Monta as informações públicas do certificado (X509Data)
        // Builds certificate information for signature block (X509Data)
        KeyInfoFactory keyInfoFactory = factory.getKeyInfoFactory();
        X509Data x509Data = keyInfoFactory.newX509Data(Collections.singletonList(certificado));
        KeyInfo keyInfo = keyInfoFactory.newKeyInfo(Collections.singletonList(x509Data));

        // Cria contexto de assinatura
        // Creates signature context
        DOMSignContext signContext = new DOMSignContext(chavePrivada, doc.getDocumentElement());

        // Gera a assinatura
        // Generates the XML signature
        XMLSignature signature = factory.newXMLSignature(signedInfo, keyInfo);
        signature.sign(signContext);

        // Converte DOM para string
        // Converts DOM back to XML string
        java.io.StringWriter writer = new java.io.StringWriter();
        javax.xml.transform.TransformerFactory.newInstance()
                .newTransformer()
                .transform(new javax.xml.transform.dom.DOMSource(doc), new javax.xml.transform.stream.StreamResult(writer));

        return writer.toString();
    }
}
