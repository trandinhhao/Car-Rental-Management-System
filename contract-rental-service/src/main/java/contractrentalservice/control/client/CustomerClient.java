package contractrentalservice.control.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerClient {

    private final RestTemplate restTemplate;

    @Value("${service.customer.url}")
    private String customerServiceUrl;

    public Map findCustomerById(Integer id) {
        log.info("Module 2.2: gọi customer-service — tìm khách theo id: {}", id);
        return restTemplate.getForObject(customerServiceUrl + "/api/customers/" + id, Map.class);
    }

}
