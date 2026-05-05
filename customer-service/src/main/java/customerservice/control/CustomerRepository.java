package customerservice.control;

import customerservice.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    List<Customer> findByFullNameContainingIgnoreCase(String fullName);
    List<Customer> findByPhoneNumberContainingIgnoreCase(String phoneNumber);
    List<Customer> findByCccdContainingIgnoreCase(String cccd);
    List<Customer> findByStatus(String status);

    Customer findCustomerById(Integer id);
}
