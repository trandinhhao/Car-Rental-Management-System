package contractrentalservice.controller.repository;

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

    @Query("SELECT r FROM Rental r WHERE r.status = 'COMPLETED' " +
           "AND r.actualPickupDateTime >= :from AND r.actualReturnDateTime <= :to")
    List<Rental> findCompletedInRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT r FROM Rental r WHERE r.status = 'COMPLETED' " +
           "AND r.actualPickupDateTime >= :from AND r.actualReturnDateTime <= :to " +
           "AND r.carId IN :carIds")
    List<Rental> findCompletedInRangeForCarIds(@Param("from") LocalDateTime from,
                                               @Param("to") LocalDateTime to,
                                               @Param("carIds") Collection<Integer> carIds);

    @Query("SELECT r FROM Rental r WHERE r.status = 'COMPLETED' " +
           "AND r.carId = :carId " +
           "AND r.actualPickupDateTime >= :from AND r.actualReturnDateTime <= :to")
    List<Rental> findCompletedByCarInRange(@Param("carId") Integer carId,
                                           @Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to);

    Rental findByContractDetail_Id(Integer contractDetailId);

    Rental findById(Integer id);
}
