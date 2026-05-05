package contractrentalservice.controller.repository;

import contractrentalservice.model.Penalty;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PenaltyRepository extends JpaRepository<Penalty, Integer> {
    List<Penalty> findByRentalId(Integer rentalId);
}
