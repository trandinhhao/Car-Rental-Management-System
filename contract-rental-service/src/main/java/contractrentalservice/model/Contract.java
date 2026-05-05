package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tblContract")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Contract {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime createdDate;

    @Column(length = 50)
    private String status;

    @Column(precision = 12, scale = 2)
    private BigDecimal depositAmount;

    @Column(precision = 14, scale = 2)
    private BigDecimal estimatedTotalAmount;

    private Integer customerId;
    private Integer userId;
    private Integer onlineBookingId;

    /** JSON có thể gửi key {@code cars} (cùng cấu trúc từng phần tử với ContractDetail). */
    @JsonAlias("cars")
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ContractDetail> contractDetails;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Collateral> collaterals;
}
