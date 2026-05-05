package carservice.controller.service;

import carservice.controller.client.ContractRentalClient;
import carservice.model.Car;
import carservice.model.CarCategory;
import carservice.model.CarStat;
import carservice.model.CategoryCarStat;
import carservice.model.Rental;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CarStatsService {

    private final CarCategoryService carCategoryService;
    private final ContractRentalClient contractRentalClient;

    public List<CategoryCarStat> getCategoryStats(String from, String to) {
        Map<Integer, CarStat> statsByCarId = indexByCar(contractRentalClient.getRentalStatsByCar(from, to));

        List<CategoryCarStat> result = new ArrayList<>();
        for (CarCategory cat : carCategoryService.findAll()) {
            int totalRentals = 0;
            int totalDays = 0;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            for (Car car : carCategoryService.findCarsByCategoryId(cat.getId())) {
                CarStat cs = statsByCarId.get(car.getId());
                if (cs != null) {
                    totalRentals += cs.getTotalRentals();
                    totalDays += cs.getTotalRentalDays();
                    totalRevenue = totalRevenue.add(cs.getTotalRevenue() != null ? cs.getTotalRevenue() : BigDecimal.ZERO);
                }
            }

            result.add(new CategoryCarStat(cat.getId(), cat.getCategoryName(), totalRentals, totalDays, totalRevenue));
        }
        result.sort((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()));
        return result;
    }

    public List<CarStat> getCarStatsByCategory(Integer categoryId, String from, String to) {
        return contractRentalClient.getRentalStatsByCategory(categoryId, from, to);
    }

    public List<Rental> getCarRentalHistory(Integer carId, String from, String to) {
        return contractRentalClient.getRentalHistoryByCar(carId, from, to);
    }

    private Map<Integer, CarStat> indexByCar(List<CarStat> stats) {
        Map<Integer, CarStat> map = new HashMap<>();
        for (CarStat rs : stats) {
            map.put(rs.getCarId(), rs);
        }
        return map;
    }
}
