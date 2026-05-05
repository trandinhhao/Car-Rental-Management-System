package contractrentalservice.control.repository;

import contractrentalservice.model.ContractDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ContractDetailRepository extends JpaRepository<ContractDetail, Integer> {
    List<ContractDetail> findByContractId(Integer contractId);

    @Query(value = """
                    SELECT COUNT(cd.ID)
                    FROM TBL_CONTRACT_DETAIL cd
                    JOIN TBL_CONTRACT c ON cd.CONTRACT_ID = c.ID
                    WHERE cd.CAR_ID = :carId
                    AND cd.EXPECTED_PICKUP_DATE <= :rangeEnd
                    AND cd.EXPECTED_RETURN_DATE >= :rangeStart
                    """,
            nativeQuery = true)
    long countActiveOverlapping(@Param("carId") Integer carId,
                                @Param("rangeStart") LocalDate rangeStart,
                                @Param("rangeEnd") LocalDate rangeEnd
    );
}
