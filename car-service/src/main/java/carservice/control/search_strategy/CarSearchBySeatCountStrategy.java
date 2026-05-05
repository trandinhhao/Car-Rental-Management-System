package carservice.control.search_strategy;

import carservice.control.repository.CarRepository;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarSearchBySeatCountStrategy implements CarSearchStrategy {

    private final CarRepository carRepository;

    @Override
    public String getField() {
        return "seatCount";
    }

    @Override
    public List<Car> search(String value) {
        return carRepository.findBySeatCount(Integer.parseInt(value));
    }
}
