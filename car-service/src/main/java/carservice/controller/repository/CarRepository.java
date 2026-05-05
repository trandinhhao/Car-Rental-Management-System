package carservice.controller.repository;

import carservice.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CarRepository extends JpaRepository<Car, Integer> {
    List<Car> findByCarNameContainingIgnoreCase(String carName);
    List<Car> findByLicensePlateContainingIgnoreCase(String licensePlate);
    List<Car> findByBrandContainingIgnoreCase(String brand);
    List<Car> findBySeatCount(Integer seatCount);
    List<Car> findByStatus(String status);
    List<Car> findByCategoryId(Integer categoryId);
    Car findCarsById(Integer id);
    Car findCarById(Integer id);
}
