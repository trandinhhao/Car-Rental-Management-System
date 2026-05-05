package carservice.controller;

import carservice.controller.service.CarService;
import carservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    // Module 1: Get all cars
    @GetMapping
    public List<Car> findAll() {
        return carService.findAll();
    }

    // Module 1: Get car by id
    @GetMapping("/{id}")
    public Car findById(@PathVariable Integer id) {
        return carService.findById(id);
    }

    // Module 1: Search cars by field and value
    @GetMapping("/search")
    public List<Car> search(@RequestParam(required = false) String field,
                            @RequestParam(required = false) String value) {
        return carService.search(field, value);
    }

    // Module 1: Get available cars
    @GetMapping("/available")
    public List<Car> findAvailable() {
        return carService.findAvailable();
    }

    // Module 1: Create a new car
    @PostMapping
    public Car create(@RequestBody Car car) {
        return carService.create(car);
    }

    // Module 1: Update an existing car
    @PutMapping("/{id}")
    public Car update(@PathVariable Integer id,
                      @RequestBody Car car) {
        return carService.update(id, car);
    }

    // Module 1: Deactivate or activate a car
    @PutMapping("/{id}/deactivate")
    public Car deactivate(@PathVariable Integer id) {
        return carService.deactivate(id);
    }

    @PutMapping("/{id}/activate")
    public Car activate(@PathVariable Integer id) {
        return carService.activate(id);
    }

}
