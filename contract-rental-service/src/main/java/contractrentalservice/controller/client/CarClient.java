package contractrentalservice.controller.client;

import contractrentalservice.model.Car;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CarClient {

    private final RestTemplate restTemplate;

    @Value("${service.car.url}")
    private String carServiceUrl;

    public Optional<Car> findCarById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        try {
            Car car = restTemplate.getForObject(carServiceUrl + "/api/cars/" + id, Car.class);
            return Optional.ofNullable(car);
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    /** Danh sách xe thuộc dòng xe — categoryId chỉ tồn tại ở car-service, không lưu trên Rental. */
    public List<Car> findCarsByCategoryId(Integer categoryId) {
        if (categoryId == null) {
            return Collections.emptyList();
        }
        try {
            Car[] arr = restTemplate.getForObject(
                    carServiceUrl + "/api/cars?categoryId=" + categoryId, Car[].class);
            if (arr == null) {
                return Collections.emptyList();
            }
            return Arrays.asList(arr);
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
}
