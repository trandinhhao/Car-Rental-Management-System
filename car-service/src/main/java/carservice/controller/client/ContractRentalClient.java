package carservice.controller.client;

import carservice.model.CarStat;
import carservice.model.Rental;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ContractRentalClient {

    private final RestTemplate restTemplate;

    @Value("${service.contract-rental.url}")
    private String contractRentalUrl;

    public List<CarStat> getRentalStatsByCar(String from, String to) {
        var result = restTemplate.exchange(
                contractRentalUrl + "/api/rentals/stats/by-car?from=" + from + "&to=" + to,
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CarStat>>() {}).getBody();
        return result != null ? result : List.of();
    }

    public List<CarStat> getRentalStatsByCategory(Integer categoryId, String from, String to) {
        var result = restTemplate.exchange(
                contractRentalUrl + "/api/rentals/stats/by-category?categoryId=" + categoryId
                        + "&from=" + from + "&to=" + to,
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CarStat>>() {}).getBody();
        return result != null ? result : List.of();
    }

    public List<Rental> getRentalHistoryByCar(Integer carId, String from, String to) {
        var result = restTemplate.exchange(
                contractRentalUrl + "/api/rentals/stats/car/" + carId + "/history?from=" + from + "&to=" + to,
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Rental>>() {}).getBody();
        return result != null ? result : List.of();
    }
}
