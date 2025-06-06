package vboot.core.common.model;

import lombok.Data;

/**
 * Representa os dados essenciais da Nota Fiscal
 * Represents the essential data of the Invoice
 */
@Data
public class NotaFiscal {
    private Long id;
    private Integer numeroNota;
    private String cnpjEmitente;
    private String cpfDestinatario;
    private Double valorTotal;
}
