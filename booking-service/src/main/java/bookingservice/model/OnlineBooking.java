package bookingservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tblOnlineBooking")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OnlineBooking {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime bookingDate;

    @Column(length = 50)
    private String status;

    private Integer customerId;

    @OneToMany(mappedBy = "onlineBooking", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OnlineBookingDetail> bookingDetails;
}
