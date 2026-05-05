package carservice.control;

import carservice.control.service.CarService;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Slf4j
public class CarController {

    private final CarService carService;

    // Module 1: Get all cars
    @GetMapping
    public List<Car> findAll() {
        log.info("Module 1: Lấy danh sách tất cả xe");
        return carService.findAll();
    }

    // Module 1: Get car by id
    @GetMapping("/{id}")
    public Car findById(@PathVariable Integer id) {
        log.info("Module 1: Lấy xe theo id {}", id);
        return carService.findById(id);
    }

    // Module 1: Search cars by field and value
    @GetMapping("/search")
    public List<Car> search(@RequestParam(required = false) String field,
                            @RequestParam(required = false) String value) {
        log.info("Module 1: Tìm xe — field '{}', value '{}'", field, value);
        return carService.search(field, value);
    }

    // Module 1: Get available cars
    @GetMapping("/available")
    public List<Car> findAvailable() {
        log.info("Module 1: Lấy danh sách xe trạng thái sẵn sàng");
        return carService.findAvailable();
    }

    // Module 1: Create a new car
    @PostMapping
    public Car create(@RequestBody Car car) {
        log.info("Module 1: Thêm xe mới — dữ liệu: {}", car);
        return carService.create(car);
    }

    // Module 1: Update an existing car
    @PutMapping("/{id}")
    public Car update(@PathVariable Integer id,
                      @RequestBody Car car) {
        log.info("Module 1: Cập nhật xe — id {}, dữ liệu: {}", id, car);
        return carService.update(id, car);
    }

    // Module 1: Deactivate or activate a car
    @PutMapping("/{id}/deactivate")
    public Car deactivate(@PathVariable Integer id) {
        log.info("Module 1: Ngừng hoạt động xe — id {}", id);
        return carService.deactivate(id);
    }

    @PutMapping("/{id}/activate")
    public Car activate(@PathVariable Integer id) {
        log.info("Module 1: Kích hoạt lại xe — id {}", id);
        return carService.activate(id);
    }

}
