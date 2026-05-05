package contractrentalservice.control.repository;

import contractrentalservice.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Integer> {
    Optional<Rental> findByContractDetailId(Integer contractDetailId);
    List<Rental> findByCarId(Integer carId);
    List<Rental> findByStatus(String status);


    Rental findByContractDetail_Id(Integer contractDetailId);

}
