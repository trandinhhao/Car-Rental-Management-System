package contractrentalservice.controller.repository;

import contractrentalservice.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Integer> {
    List<Contract> findByCustomerId(Integer customerId);
    List<Contract> findByStatus(String status);

    Contract findContractById(Integer id);
}
