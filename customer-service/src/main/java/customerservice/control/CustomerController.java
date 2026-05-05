package customerservice.control;

import customerservice.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public List<Customer> findAll() {
        return customerService.findAll();
    }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable Integer id) {
        return customerService.findById(id);
    }

    @GetMapping("/search")
    public List<Customer> search(@RequestParam String field,
                                 @RequestParam String value) {
        return customerService.search(field, value);
    }

    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        return customerService.create(customer);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Integer id,
                           @RequestBody Customer customer) {
        return customerService.update(id, customer);
    }

    @GetMapping("/internal/search")
    public List<Integer> internalSearch(@RequestParam String field,
                                         @RequestParam String value) {
        return customerService.internalSearch(field, value);
    }
}
