package carservice.controller;

import carservice.controller.service.CarStatsService;
import carservice.model.CarStat;
import carservice.model.CategoryCarStat;
import carservice.model.Rental;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class CarStatsController {

    private final CarStatsService carStatsService;

    @GetMapping("/categories")
    public List<CategoryCarStat> getCategoryStats(@RequestParam String from,
                                                  @RequestParam String to) {
        return carStatsService.getCategoryStats(from, to);
    }

    @GetMapping("/categories/{categoryId}/cars")
    public List<CarStat> getCarStatsByCategory(@PathVariable Integer categoryId,
                                                @RequestParam String from, @RequestParam String to) {
        return carStatsService.getCarStatsByCategory(categoryId, from, to);
    }

    @GetMapping("/cars/{carId}/history")
    public List<Rental> getCarRentalHistory(@PathVariable Integer carId,
                                            @RequestParam String from, @RequestParam String to) {
        return carStatsService.getCarRentalHistory(carId, from, to);
    }
}
