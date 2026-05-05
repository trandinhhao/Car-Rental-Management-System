package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
    List<Invoice> findByContractId(Integer contractId);
    Invoice findInvoiceById(Integer id);
}
