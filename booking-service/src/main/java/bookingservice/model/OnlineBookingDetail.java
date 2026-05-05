package bookingservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tblOnlineBookingDetail")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OnlineBookingDetail {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate expectedPickupDate;
    private LocalDate expectedReturnDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerDay;

    private Integer carId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "onlineBookingId")
    @JsonIgnore
    private OnlineBooking onlineBooking;
}
