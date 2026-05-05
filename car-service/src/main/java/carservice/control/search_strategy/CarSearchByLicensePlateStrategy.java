package carservice.control.search_strategy;

import carservice.control.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchByLicensePlateStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "licensePlate";
    }

    @Override
    public List<Car> search(String value) {
        return carRepository.findByLicensePlateContainingIgnoreCase(value);
    }
}
