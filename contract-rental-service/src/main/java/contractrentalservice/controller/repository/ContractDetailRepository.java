package contractrentalservice.controller.repository;

import contractrentalservice.model.ContractDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ContractDetailRepository extends JpaRepository<ContractDetail, Integer> {
    List<ContractDetail> findByContractId(Integer contractId);

    @Query(value = """
                    SELECT COUNT(cd.id)
                    FROM tblContractDetail cd
                    JOIN tblContract c ON cd.contractId = c.id
                    WHERE cd.carId = :carId
                    AND cd.expectedPickupDate <= :rangeEnd
                    AND cd.expectedReturnDate >= :rangeStart
                    """,
            nativeQuery = true)
    long countActiveOverlapping(@Param("carId") Integer carId,
                                @Param("rangeStart") LocalDate rangeStart,
                                @Param("rangeEnd") LocalDate rangeEnd
    );
}
