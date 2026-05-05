package contractrentalservice.controller.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final RestTemplate restTemplate;

    @Value("${service.customer.url}")
    private String customerServiceUrl;

    public Map findCustomerById(Integer id) {
        return restTemplate.getForObject(customerServiceUrl + "/api/customers/" + id, Map.class);
    }

    public Map createCustomer(Map customer) {
        return restTemplate.postForObject(customerServiceUrl + "/api/customers", customer, Map.class);
    }
}
