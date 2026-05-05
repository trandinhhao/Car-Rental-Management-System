package carservice.controller.service;

import carservice.controller.repository.CarCategoryRepository;
import carservice.controller.repository.CarRepository;
import carservice.model.Car;
import carservice.model.CarCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarCategoryService {

    private final CarCategoryRepository categoryRepository;
    private final CarRepository carRepository;

    public List<CarCategory> findAll() {
        return categoryRepository.findAll();
    }

    public CarCategory findById(Integer id) {
        return categoryRepository.findCarCategoryById(id);
    }

    public List<Car> findCarsByCategoryId(Integer categoryId) {
        return carRepository.findByCategoryId(categoryId);
    }

    public CarCategory create(CarCategory category) {
        category.setId(null);
        category.setCars(null);
        return categoryRepository.save(category);
    }
}
