package billingpaymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tblInvoice")
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Invoice {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime issueDate;

    @Column(precision = 14, scale = 2)
    private BigDecimal totalAmount;

    private Integer contractId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "paymentId")
    private Payment payment;
}
