package vboot.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vboot.web.model.NotaFiscal;

/**
 * Repositório de Nota Fiscal
 * Invoice Repository
 */
public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {
}

