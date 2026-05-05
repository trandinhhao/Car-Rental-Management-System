package carservice.controller.search_strategy;

import carservice.controller.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchByBrandStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "brand";
    }

    @Override
    public List<Car> search(String value) {
        return carRepository.findByBrandContainingIgnoreCase(value);
    }
}
