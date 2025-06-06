package vboot.core.nfe.xml;

import java.io.InputStream;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;
import java.io.StringReader;
import java.io.IOException;

/**
 * Validador de XML da NF-e usando XSD oficial da SEFAZ
 * NF-e XML validator using official SEFAZ XSD
 */
public class XmlValidator {

    /**
     * Valida o conteúdo XML contra o esquema XSD da NF-e
     * Validates the XML content against the NF-e XSD schema
     *
     * @param xml XML da nota fiscal / Invoice XML
     * @return true se válido / true if valid
     * @throws Exception se inválido ou erro interno / if invalid or internal error
     */
    public static boolean validarXmlContraXsd(String xml) throws Exception {
        // Carrega o XSD a partir dos recursos
        // Loads the XSD from resources
        InputStream xsdStream = XmlValidator.class.getClassLoader().getResourceAsStream("xsd/nfe_v4.00.xsd");

        if (xsdStream == null) {
            throw new IOException("XSD não encontrado em /xsd/nfe_v4.00.xsd");
        }

        // Cria uma instância de Schema para validação
        // Creates Schema instance for validation
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = schemaFactory.newSchema(new StreamSource(xsdStream));

        Validator validator = schema.newValidator();

        try {
            // Realiza a validação do XML
            // Performs the XML validation
            validator.validate(new StreamSource(new StringReader(xml)));
            return true;
        } catch (SAXException e) {
            throw new SAXException("❌ XML inválido: " + e.getMessage());
        }
    }
}
