package contractrentalservice.control;

import contractrentalservice.model.CarConditionReport;
import contractrentalservice.model.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ContractController {

    private final ContractRentalService service;

    // Module 2.2: Tạo hợp đồng
    @PostMapping("/contracts")
    public Contract createContract(@RequestBody Contract contract) {
        log.info("Module 2.2: Tạo hợp đồng — dữ liệu: {}", contract);
        return service.createContract(contract);
    }

    // Module 2.3: Lấy chi tiết hợp đồng (giao xe / xem HĐ)
    @GetMapping("/contracts/{id}")
    public Contract getContract(@PathVariable Integer id) {
        log.info("Module 2.3: Lấy chi tiết hợp đồng — id: {}", id);
        return service.getContractWithDetails(id);
    }

    // Module 2.3: Kiểm tra đã giao đủ xe trong hợp đồng chưa
    @GetMapping("/contracts/{id}/delivery-status")
    public boolean checkDeliveryStatus(@PathVariable Integer id) {
        log.info("Module 2.3: Kiểm tra trạng thái giao xe (đủ hết chưa) — id hợp đồng: {}", id);
        return service.allDeliveryReportsCompleted(id);
    }

    // Module 2.3: Giao xe — lập biên bản tình trạng khi giao
    @PostMapping("/rentals/{rentalId}/condition-reports")
    public CarConditionReport createDeliveryReport(@PathVariable Integer rentalId,
                                                   @RequestBody CarConditionReport report) {
        log.info("Module 2.3: Tạo biên bản giao xe — id rental: {}, dữ liệu biên bản: {}", rentalId, report);
        return service.createDeliveryReport(rentalId, report);
    }

    // Module 2.2: Thuê tại chỗ — kiểm tra xe rảnh trong khoảng ngày
    @GetMapping("/rentals/availability")
    public boolean checkCarAvailability(@RequestParam Integer carId,
                                        @RequestParam String from,
                                        @RequestParam String to) {
        log.info("Module 2.2: Kiểm tra xe rảnh theo khoảng thời gian — carId: {}, từ: {}, đến: {}", carId, from, to);
        return service.isCarAvailableForPeriod(carId, LocalDate.parse(from), LocalDate.parse(to));
    }
}
