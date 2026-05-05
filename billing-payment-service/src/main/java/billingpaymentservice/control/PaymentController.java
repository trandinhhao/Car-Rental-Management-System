package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import billingpaymentservice.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public List<Payment> findAll() {
        return paymentService.findAll();
    }

    @GetMapping("/{id}")
    public Payment findById(@PathVariable Integer id) {
        return paymentService.findById(id);
    }

    @PostMapping
    public Payment create(@RequestBody Payment payment) {
        return paymentService.create(payment);
    }

    @PostMapping("/internal/with-invoice")
    public Invoice createWithInvoice(@RequestBody Payment payment,
                                     @RequestParam Integer contractId) {
        return paymentService.createWithInvoice(payment, contractId);
    }
}
