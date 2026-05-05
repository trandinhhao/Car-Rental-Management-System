package carservice.control.search_strategy;

import carservice.control.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchByIdStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "carId";
    }

    @Override
    public List<Car> search(String value) {
        Car car = carRepository.findCarsById(Integer.parseInt(value));
        if (car != null) {
            return List.of(car);
        }
        return List.of();
    }
}
