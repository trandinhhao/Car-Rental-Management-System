package billingpaymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tblPayment")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Payment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime paymentTime;

    @Column(precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(length = 100)
    private String paymentMethod;

    @Column(length = 50)
    private String status;
}
