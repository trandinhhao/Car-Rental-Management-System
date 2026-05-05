package bookingservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomerBookingClient {

    private final RestTemplate restTemplate;

    @Value("${service.customer.url}")
    private String customerServiceBaseUrl;

    public List<Integer> searchCustomerIds(String field, String value) {

        String url = UriComponentsBuilder
                .fromUriString(customerServiceBaseUrl + "/api/customers/internal/search")
                .queryParam("field", field)
                .queryParam("value", value)
                .toUriString();

        try {
            Integer[] ids = restTemplate.getForObject(url, Integer[].class); // array first, then convert to list
            return ids == null ? List.of() : List.of(ids);

        } catch (Exception e) {
            return List.of();
        }
    }
}
