package carservice.controller;

import carservice.controller.service.CarCategoryService;
import carservice.model.Car;
import carservice.model.CarCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/car-categories")
@RequiredArgsConstructor
public class CarCategoryController {

    private final CarCategoryService carCategoryService;

    // Module 1: get all car-categories
    @GetMapping
    public List<CarCategory> findAll() {
        return carCategoryService.findAll();
    }

    // Module 1: get all cars by category id
    @GetMapping("/{id}/cars")
    public List<Car> findCarsByCategoryId(@PathVariable Integer id) {
        return carCategoryService.findCarsByCategoryId(id);
    }

    // Module 1: create new car-category
    @PostMapping
    public CarCategory create(@RequestBody CarCategory category) {
        return carCategoryService.create(category);
    }
}
