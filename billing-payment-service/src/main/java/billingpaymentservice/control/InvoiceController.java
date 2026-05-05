package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public List<Invoice> findAll() {
        return invoiceService.findAll();
    }

    @GetMapping("/{id}")
    public Invoice findById(@PathVariable Integer id) {
        return invoiceService.findById(id);
    }

    @GetMapping("/by-contract/{contractId}")
    public List<Invoice> findByContractId(@PathVariable Integer contractId) {
        return invoiceService.findByContractId(contractId);
    }

    @PostMapping
    public Invoice create(@RequestBody Invoice invoice) {
        return invoiceService.create(invoice);
    }
}
