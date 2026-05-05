package bookingservice.control;

import bookingservice.model.OnlineBookingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OnlineBookingDetailRepository extends JpaRepository<OnlineBookingDetail, Integer> {
    List<OnlineBookingDetail> findByOnlineBookingId(Integer onlineBookingId);
}
