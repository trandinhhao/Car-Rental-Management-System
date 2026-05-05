package bookingservice.control;

import bookingservice.client.CustomerBookingClient;
import bookingservice.model.OnlineBooking;
import bookingservice.model.OnlineBookingDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OnlineBookingService {

    private final CustomerBookingClient customerClient;

    private final OnlineBookingRepository bookingRepository;
    private final OnlineBookingDetailRepository detailRepository;

    public List<OnlineBooking> findPending() {
        return bookingRepository.findByStatus("PENDING");
    }

    public List<OnlineBooking> findAll() {
        return bookingRepository.findAll();
    }

    public OnlineBooking findById(Integer id) {
        OnlineBooking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return null;
        }

        List<OnlineBookingDetail> details = detailRepository.findByOnlineBookingId(id);
        booking.setBookingDetails(details);
        return booking;
    }

    public List<OnlineBooking> search(String field, String value) {

        if (value == null || value.isBlank()) {
            return findPending();
        }

        value = value.trim();

        if ("bookingId".equals(field)) { // return list w 1 value

            int id = Integer.parseInt(value);
            OnlineBooking onlineBooking = bookingRepository.findOnlineBookingByIdAndStatus(id, "PENDING");
            if (onlineBooking != null) {
                return List.of(onlineBooking);
            } else {
                return List.of();
            }

        } else if ("phoneNumber".equals(field)) {
            return bookingsPendingForCustomers(customerClient.searchCustomerIds("phoneNumber", value));

        } else if ("cccd".equals(field)) {
            return bookingsPendingForCustomers(customerClient.searchCustomerIds("cccd", value));

        } else if ("customerId".equals(field)) { // return list w 1 value

            int id = Integer.parseInt(value);
            return bookingRepository.findByCustomerIdAndStatus(id, "PENDING");
        }

        return findPending();
    }

    private List<OnlineBooking> bookingsPendingForCustomers(List<Integer> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) {
            return List.of();
        }
        return bookingRepository.findByCustomerIdInAndStatus(customerIds, "PENDING");
    }

    public OnlineBooking updateStatus(Integer id, String status) {
        OnlineBooking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return null;
        }
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }
}
