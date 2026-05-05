package carservice.control.service;

import carservice.control.repository.CarCategoryRepository;
import carservice.control.repository.CarRepository;
import carservice.model.Car;
import carservice.model.CarCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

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

    public CarCategory update(Integer id, CarCategory category) {
        CarCategory carCategory = categoryRepository.findCarCategoryById(id);
        if (carCategory == null) {
            return null;
        }
        carCategory.setCategoryName(category.getCategoryName());
        carCategory.setDescription(category.getDescription());
        return categoryRepository.save(carCategory);
    }
}
