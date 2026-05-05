package carservice.control.service;

import carservice.control.repository.CarRepository;
import carservice.control.search_strategy.CarSearchStrategy;
import carservice.model.Car;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final CarCategoryService carCategoryService;
    private final Map<String, CarSearchStrategy> searchStrategies;

    public CarService(CarRepository carRepository,
                      CarCategoryService carCategoryService,
                      List<CarSearchStrategy> strategies) {
        this.carRepository = carRepository;
        this.carCategoryService = carCategoryService;

        this.searchStrategies = new HashMap<>();
        for (CarSearchStrategy strategy : strategies) {
            String key = strategy.getField();
            this.searchStrategies.put(key, strategy);
        }
    }

    public List<Car> findAll() {
        return carRepository.findAll();
    }

    public Car findById(Integer id) {
        Car car = carRepository.findCarsById(id);
        if (car != null) {
            return car;
        }
       return null;
    }

    public List<Car> search(String field, String value) {
        if (field == null || value == null) {
            return carRepository.findAll();
        }
        CarSearchStrategy strategy = searchStrategies.get(field);
        if (strategy != null) {
            return strategy.search(value);
        }
        return carRepository.findAll();
    }

    public List<Car> findAvailable() {
        return carRepository.findByStatus("AVAILABLE");
    }

    public Car create(Car car) {
        car.setStatus("AVAILABLE");
        car.setCategory(carCategoryService.findById(car.getCategory().getId()));
        return carRepository.save(car);
    }

    public Car update(Integer id, Car data) {
        Car car = carRepository.findCarById(id);
        car = updateCar(car, data);
        return carRepository.save(car);
    }

    private Car updateCar(Car car, Car data) {
        car.setCarName(data.getCarName());
        car.setLicensePlate(data.getLicensePlate());
        car.setPricePerDay(data.getPricePerDay());
        car.setBrand(data.getBrand());
        car.setSeatCount(data.getSeatCount());
        car.setDescription(data.getDescription());
        if (data.getCategory() != null && data.getCategory().getId() != null) {
            car.setCategory(
                    carCategoryService.findById(data.getCategory().getId())
            );
        }
        return car;
    }

    public Car deactivate(Integer id) {
        Car car = carRepository.findCarById(id);
        car.setStatus("INACTIVE");
        return carRepository.save(car);
    }

    public Car activate(Integer id) {
        Car car = carRepository.findCarsById(id);
        car.setStatus("AVAILABLE");
        return carRepository.save(car);
    }
}
