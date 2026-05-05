package contractrentalservice.controller.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class BookingClient {

    private final RestTemplate restTemplate;

    @Value("${service.booking.url}")
    private String bookingServiceUrl;

    public void updateBookingStatus(Integer id, String status) {
        restTemplate.put(bookingServiceUrl + "/api/bookings/" + id + "/status?status=" + status, null);
    }
}
