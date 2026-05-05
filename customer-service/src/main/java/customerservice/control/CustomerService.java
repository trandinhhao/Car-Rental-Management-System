package customerservice.control;

import customerservice.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(Integer id) {
        return customerRepository.findById(id).orElse(null);
    }

    public List<Customer> search(String field, String value) {

        if ("fullName".equals(field)) {
            return customerRepository.findByFullNameContainingIgnoreCase(value);
        } else if ("phoneNumber".equals(field)) {
            return customerRepository.findByPhoneNumberContainingIgnoreCase(value);
        } else if ("cccd".equals(field)) {
            return customerRepository.findByCccdContainingIgnoreCase(value);
        } else if ("status".equals(field)) {
            return customerRepository.findByStatus(value);
        } else {
            return customerRepository.findAll();
        }
    }

    public Customer create(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer update(Integer id, Customer data) {
        Customer customer = customerRepository.findCustomerById(id);
        updateCustomer(customer, data);
        return customerRepository.save(customer);
    }

    private Customer updateCustomer(Customer customer, Customer data) {
        customer.setFullName(data.getFullName());
        customer.setPhoneNumber(data.getPhoneNumber());
        customer.setCccd(data.getCccd());
        customer.setEmail(data.getEmail());
        customer.setAddress(data.getAddress());
        customer.setStatus(data.getStatus());
        return customer;
    }

    // internal search -> List<Integer> customerIds
    public List<Integer> internalSearch(String field, String value) {

        List<Customer> customers = search(field, value);
        List<Integer> customerIds = new ArrayList<>();
        for (Customer customer : customers) {
            if (!customerIds.contains(customer.getId())) {
                customerIds.add(customer.getId());
            }
        }

        return customerIds;
    }
}
