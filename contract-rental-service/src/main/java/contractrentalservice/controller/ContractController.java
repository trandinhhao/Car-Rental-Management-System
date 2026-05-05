package contractrentalservice.controller;

import contractrentalservice.model.CarConditionReport;
import contractrentalservice.model.CarStat;
import contractrentalservice.model.Contract;
import contractrentalservice.model.Rental;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContractController {

    private final ContractRentalService service;

    @PostMapping("/contracts")
    public Contract createContract(@RequestBody Contract contract) {
        return service.createContract(contract);
    }

    @GetMapping("/contracts/{id}")
    public Contract getContract(@PathVariable Integer id) {
        return service.getContractWithDetails(id);
    }

    @GetMapping("/contracts/{id}/delivery-status")
    public boolean checkDeliveryStatus(@PathVariable Integer id) {
        return service.allDeliveryReportsCompleted(id);
    }

    // Giao xe
    @PostMapping("/rentals/{rentalId}/condition-reports")
    public CarConditionReport createDeliveryReport(@PathVariable Integer rentalId,
                                                   @RequestBody CarConditionReport report) {
        return service.createDeliveryReport(rentalId, report);
    }

    @GetMapping("/rentals/availability")
    public boolean checkCarAvailability(@RequestParam Integer carId,
                                        @RequestParam String from,
                                        @RequestParam String to) {
        return service.isCarAvailableForPeriod(carId, LocalDate.parse(from), LocalDate.parse(to));
    }

    @GetMapping("/rentals/stats/by-car")
    public List<CarStat> getRentalStatsByCar(@RequestParam String from, @RequestParam String to) {
        return service.getRentalStatsForCars(
                LocalDateTime.parse(from + "T00:00:00"),
                LocalDateTime.parse(to + "T23:59:59"));
    }

    @GetMapping("/rentals/stats/by-category")
    public List<CarStat> getRentalStatsByCategory(@RequestParam Integer categoryId,
                                                  @RequestParam String from,
                                                  @RequestParam String to) {
        return service.getRentalStatsForCategory(categoryId,
                LocalDateTime.parse(from + "T00:00:00"),
                LocalDateTime.parse(to + "T23:59:59"));
    }

    @GetMapping("/rentals/stats/car/{carId}/history")
    public List<Rental> getRentalHistoryByCar(@PathVariable Integer carId,
                                              @RequestParam String from, @RequestParam String to) {
        return service.getRentalHistoryByCar(carId,
                LocalDateTime.parse(from + "T00:00:00"),
                LocalDateTime.parse(to + "T23:59:59"));
    }
}
