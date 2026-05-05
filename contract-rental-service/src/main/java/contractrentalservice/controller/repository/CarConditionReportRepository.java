package contractrentalservice.controller.repository;

import contractrentalservice.model.CarConditionReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CarConditionReportRepository extends JpaRepository<CarConditionReport, Integer> {
    List<CarConditionReport> findByRentalId(Integer rentalId);
}
