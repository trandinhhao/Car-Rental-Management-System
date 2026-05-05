package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import billingpaymentservice.model.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public List<Payment> findAll() {
        log.info("(billing-payment-service) Lấy danh sách thanh toán");
        return paymentService.findAll();
    }

    @GetMapping("/{id}")
    public Payment findById(@PathVariable Integer id) {
        log.info("(billing-payment-service) Lấy thanh toán theo id: {}", id);
        return paymentService.findById(id);
    }

    @PostMapping
    public Payment create(@RequestBody Payment payment) {
        log.info("(billing-payment-service) Tạo thanh toán: {}", payment);
        return paymentService.create(payment);
    }

    @PostMapping("/internal/with-invoice")
    public Invoice createWithInvoice(@RequestBody Payment payment,
                                     @RequestParam Integer contractId) {
        log.info("(billing-payment-service) Tạo thanh toán kèm hóa đơn (internal) — id hợp đồng: {}, thanh toán: {}", contractId, payment);
        return paymentService.createWithInvoice(payment, contractId);
    }
}
