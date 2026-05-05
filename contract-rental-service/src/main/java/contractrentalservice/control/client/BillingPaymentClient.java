package contractrentalservice.control.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class BillingPaymentClient {

    private final RestTemplate restTemplate;

    @Value("${service.billing.url}")
    private String billingServiceUrl;

    public void createInvoiceWithCashPayment(Integer contractId, BigDecimal amount) {
        log.info("Module 2.2: gọi billing-payment-service — tạo thanh toán + hóa đơn (tiền mặt), id hợp đồng: {}, số tiền: {}", contractId, amount);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("amount", amount);
        body.put("paymentMethod", "CASH");

        restTemplate.postForObject(billingServiceUrl + "/api/payments/internal/with-invoice?contractId=" + contractId, body, Map.class);
    }
}
