package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public List<Invoice> findAll() {
        log.info("(billing-payment-service) Lấy danh sách hóa đơn");
        return invoiceService.findAll();
    }

    @GetMapping("/{id}")
    public Invoice findById(@PathVariable Integer id) {
        log.info("(billing-payment-service) Lấy hóa đơn theo id: {}", id);
        return invoiceService.findById(id);
    }

    @GetMapping("/by-contract/{contractId}")
    public List<Invoice> findByContractId(@PathVariable Integer contractId) {
        log.info("(billing-payment-service) Lấy hóa đơn theo id hợp đồng: {}", contractId);
        return invoiceService.findByContractId(contractId);
    }

    @PostMapping
    public Invoice create(@RequestBody Invoice invoice) {
        log.info("(billing-payment-service) Tạo hóa đơn: {}", invoice);
        return invoiceService.create(invoice);
    }
}
