package carservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Bản sao cấu trúc JSON từ contract-rental-service (entity {@code Rental} bên đó).
 * Dùng khi car-service gọi REST và nhận lịch sử thuê — không map bảng JPA trong car-service.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
public class Rental {

    /** Khớp JSON {@code id} hoặc {@code rentalId} từ contract-rental-service. */
    private Integer id;
    private Integer rentalId;
    private LocalDateTime actualPickupDate;
    private LocalDateTime actualReturnDate;
    private Integer totalDays;
    private BigDecimal totalAmount;
    private String status;
    private Integer carId;
    private Integer contractId;
    private Integer customerId;
    private BigDecimal pricePerDay;
    private BigDecimal penaltyAmount;
}
