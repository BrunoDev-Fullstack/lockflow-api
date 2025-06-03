package vboot.web.model;

import lombok.Data;

// Modelo de Nota Fiscal
// Invoice Model
@Data
public class NotaFiscal {

    private String destinatario; // Destinatário da nota / Invoice recipient
    private Double valor;        // Valor da nota / Invoice amount
}
