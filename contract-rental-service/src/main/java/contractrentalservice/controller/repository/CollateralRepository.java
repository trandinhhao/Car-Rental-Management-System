package contractrentalservice.controller.repository;

import contractrentalservice.model.Collateral;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CollateralRepository extends JpaRepository<Collateral, Integer> {
    List<Collateral> findByContractId(Integer contractId);
}
