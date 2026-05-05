package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    public Invoice findById(Integer id) {
        return invoiceRepository.findById(id).orElse(null);
    }

    public List<Invoice> findByContractId(Integer contractId) {
        return invoiceRepository.findByContractId(contractId);
    }

    public Invoice create(Invoice invoice) {
        return invoiceRepository.save(invoice);
    }
}
