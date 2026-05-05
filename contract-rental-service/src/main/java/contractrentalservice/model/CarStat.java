package contractrentalservice.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Cùng cấu trúc với {@code carservice.model.CarStat} — thống kê thuê theo xe (không phải entity JPA).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarStat {

    private Integer carId;
    private String carName;
    private String licensePlate;
    private int totalRentals;
    private int totalRentalDays;
    private BigDecimal totalRevenue;
}
