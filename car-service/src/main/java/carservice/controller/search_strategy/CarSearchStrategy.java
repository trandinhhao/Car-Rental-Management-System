package carservice.controller.search_strategy;

import carservice.model.Car;
import java.util.List;

public interface CarSearchStrategy {
    String getField();
    List<Car> search(String value);
}
