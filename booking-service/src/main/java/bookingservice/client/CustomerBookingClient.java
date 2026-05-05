package bookingservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerBookingClient {

    private final RestTemplate restTemplate;

    @Value("${service.customer.url}")
    private String customerServiceBaseUrl;

    public List<Integer> searchCustomerIds(String field, String value) {
        log.info("Module 2.1: gọi customer-service — tìm id khách (internal search), field: {}, value: {}", field, value);
        String url = customerServiceBaseUrl + "/api/customers/internal/search" + "?field=" + field + "&value=" + value;

        try {
            Integer[] ids = restTemplate.getForObject(url, Integer[].class); // array first, then convert to list
            return ids == null ? List.of() : List.of(ids);

        } catch (Exception e) {
            return List.of();
        }
    }
}
