package carservice.model;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryCarStat {

    private Integer categoryId;
    private String categoryName;
    private int totalRentals;
    private int totalRentalDays;
    private BigDecimal totalRevenue;
}
