package carservice.control.search_strategy;

import carservice.control.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchByCategoryStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "categoryId";
    }

    @Override
    public List<Car> search(String value) {
        return carRepository.findByCategoryId(Integer.parseInt(value));
    }
}
