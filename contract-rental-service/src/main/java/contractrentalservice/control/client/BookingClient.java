package contractrentalservice.control.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingClient {

    private final RestTemplate restTemplate;

    @Value("${service.booking.url}")
    private String bookingServiceUrl;

    public void updateBookingStatus(Integer id, String status) {
        log.info("Module 2.2: gọi booking-service — cập nhật trạng thái đơn đặt, id: {}, trạng thái: {}", id, status);
        restTemplate.put(bookingServiceUrl + "/api/bookings/internal/" + id + "/status?status=" + status, null);
    }
}
