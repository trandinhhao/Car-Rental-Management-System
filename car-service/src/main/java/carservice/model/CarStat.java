package carservice.model;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter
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
