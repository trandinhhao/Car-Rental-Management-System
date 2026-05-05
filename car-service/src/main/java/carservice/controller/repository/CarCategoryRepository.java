package carservice.controller.repository;

import carservice.model.CarCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarCategoryRepository extends JpaRepository<CarCategory, Integer> {
    CarCategory findCarCategoryById(Integer id);
}
