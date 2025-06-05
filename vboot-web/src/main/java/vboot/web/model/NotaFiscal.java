package vboot.web.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade de Nota Fiscal
 * Invoice Entity
 */
@Entity
@Table(name = "notas_fiscais") // Nome da tabela no banco de dados
public class NotaFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String chave; // Chave de acesso da nota / Invoice access key
    private String status; // Status da nota (PENDENTE, AUTORIZADA, etc.) / Invoice status
    private BigDecimal valor; // Valor da nota / Invoice value

    @Column(name = "cnpj_emitente")
    private String cnpjEmitente; // CNPJ do emitente / Sender's CNPJ

    @Column(name = "data_emissao")
    private LocalDateTime dataEmissao; // Data e hora de emissão / Issue date and time

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getCnpjEmitente() { return cnpjEmitente; }
    public void setCnpjEmitente(String cnpjEmitente) { this.cnpjEmitente = cnpjEmitente; }

    public LocalDateTime getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDateTime dataEmissao) { this.dataEmissao = dataEmissao; }
}
