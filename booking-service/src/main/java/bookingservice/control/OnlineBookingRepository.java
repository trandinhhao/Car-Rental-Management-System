package bookingservice.control;

import bookingservice.model.OnlineBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface OnlineBookingRepository extends JpaRepository<OnlineBooking, Integer> {
    List<OnlineBooking> findByStatus(String status);
    List<OnlineBooking> findByCustomerIdInAndStatus(Collection<Integer> customerIds, String status);
    OnlineBooking findOnlineBookingByIdAndStatus(Integer id, String status);
    List<OnlineBooking> findByCustomerIdAndStatus(Integer customerId, String status);
}
