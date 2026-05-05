package customerservice.control;

import customerservice.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public List<Customer> findAll() {
        log.info("(customer-service) Lấy danh sách khách hàng");
        return customerService.findAll();
    }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable Integer id) {
        log.info("(customer-service) Lấy khách hàng theo id: {}", id);
        return customerService.findById(id);
    }

    @GetMapping("/search")
    public List<Customer> search(@RequestParam String field,
                                 @RequestParam String value) {
        log.info("(customer-service) Tìm khách hàng — {}: {}", field, value);
        return customerService.search(field, value);
    }

    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        log.info("(customer-service) Thêm khách hàng: {}", customer);
        return customerService.create(customer);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Integer id,
                           @RequestBody Customer customer) {
        log.info("(customer-service) Cập nhật khách hàng — id {}: {}", id, customer);
        return customerService.update(id, customer);
    }

    @GetMapping("/internal/search")
    public List<Integer> internalSearch(@RequestParam String field,
                                         @RequestParam String value) {
        log.info("(customer-service) Tìm id khách (internal) — {}: {}", field, value);
        return customerService.internalSearch(field, value);
    }
}
