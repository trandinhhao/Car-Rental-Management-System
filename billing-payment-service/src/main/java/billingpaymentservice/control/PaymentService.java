package billingpaymentservice.control;

import billingpaymentservice.model.Invoice;
import billingpaymentservice.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceService invoiceService;

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public Payment findById(Integer id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public Payment create(Payment payment) {
        return paymentRepository.save(payment);
    }

    public Invoice createWithInvoice(Payment payment, Integer contractId) {
        // Create the payment first
        payment.setPaymentTime(LocalDateTime.now());
        payment.setStatus("Completed");
        payment = paymentRepository.save(payment);

        // Then create the invoice
        return invoiceService.create(Invoice.builder()
                .issueDate(LocalDateTime.now())
                .totalAmount(payment.getAmount())
                .contractId(contractId)
                .payment(payment)
                .build()
        );

    }
}
