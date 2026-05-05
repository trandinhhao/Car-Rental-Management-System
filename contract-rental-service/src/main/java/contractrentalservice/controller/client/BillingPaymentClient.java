package contractrentalservice.controller.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class BillingPaymentClient {

    private static final String DEFAULT_PAYMENT_METHOD = "CASH";
    private static final String DEFAULT_PAYMENT_STATUS = "COMPLETED";

    private final RestTemplate restTemplate;

    @Value("${service.billing.url}")
    private String billingServiceUrl;

    /**
     * Tạo hóa đơn gắn {@code contractId} và một bản ghi thanh toán (mặc định tiền mặt).
     * Gọi POST /api/invoices với body lồng payment (billing service gắn hai chiều trước khi lưu).
     */
    public Map<String, Object> createInvoiceWithCashPayment(Integer contractId, BigDecimal amount) {
        String now = LocalDateTime.now().toString();
        Map<String, Object> payment = new LinkedHashMap<>();
        payment.put("paymentTime", now);
        payment.put("amount", amount);
        payment.put("paymentMethod", DEFAULT_PAYMENT_METHOD);
        payment.put("status", DEFAULT_PAYMENT_STATUS);

        Map<String, Object> invoice = new LinkedHashMap<>();
        invoice.put("issueDate", now);
        invoice.put("totalAmount", amount);
        invoice.put("contractId", contractId);
        invoice.put("payment", payment);

        return restTemplate.postForObject(
                billingServiceUrl + "/api/invoices",
                invoice,
                Map.class);
    }
}
