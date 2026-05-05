package carservice.controller.search_strategy;

import carservice.controller.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchByNameStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "carName";
    }

    @Override
    public List<Car> search(String value) {
        return carRepository.findByCarNameContainingIgnoreCase(value);
    }
}
