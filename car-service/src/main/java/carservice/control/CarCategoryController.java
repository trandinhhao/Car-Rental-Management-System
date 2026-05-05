package carservice.control;

import carservice.control.service.CarCategoryService;
import carservice.model.Car;
import carservice.model.CarCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/car-categories")
@RequiredArgsConstructor
@Slf4j
public class CarCategoryController {

    private final CarCategoryService carCategoryService;

    // Module 1: get all car-categories
    @GetMapping
    public List<CarCategory> findAll() {
        log.info("Module 1: Lấy danh sách dòng xe");
        return carCategoryService.findAll();
    }

    // Module 1: get all cars by category id
    @GetMapping("/{id}/cars")
    public List<Car> findCarsByCategoryId(@PathVariable Integer id) {
        log.info("Module 1: Lấy danh sách xe thuộc dòng xe — id dòng xe: {}", id);
        return carCategoryService.findCarsByCategoryId(id);
    }

    // Module 1: create new car-category
    @PostMapping
    public CarCategory create(@RequestBody CarCategory category) {
        log.info("Module 1: Thêm dòng xe — dữ liệu: {}", category);
        return carCategoryService.create(category);
    }

    // Module 1: update existing car-category
    @PutMapping("/{id}")
    public CarCategory update(@PathVariable Integer id,
                              @RequestBody CarCategory category) {
        log.info("Module 1: Cập nhật dòng xe — id {}, dữ liệu: {}", id, category);
        return carCategoryService.update(id, category);
    }
}
