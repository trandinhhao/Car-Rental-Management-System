package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Giống {@code carservice.model.Car} — nhận JSON từ GET /api/cars/{id}, không map JPA ở service này.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    private Integer id;
    private String carName;
    private String licensePlate;
    private BigDecimal pricePerDay;
    private String brand;
    private Integer seatCount;
    private String description;
    private String status;
    private CarCategory category;
}
