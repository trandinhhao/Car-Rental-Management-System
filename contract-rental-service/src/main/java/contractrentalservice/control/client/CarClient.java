package contractrentalservice.control.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class CarClient {

    private final RestTemplate restTemplate;

    @Value("${service.car.url}")
    private String carServiceUrl;

    public Map findCarById(Integer id) {
        log.info("Module 2.2: gọi car-service — tìm xe theo id: {}", id);
        return restTemplate.getForObject(carServiceUrl + "/api/cars/" + id, Map.class);
    }
}
