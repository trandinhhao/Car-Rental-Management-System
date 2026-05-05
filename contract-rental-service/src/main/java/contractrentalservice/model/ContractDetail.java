package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tblContractDetail")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ContractDetail {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate expectedPickupDate;
    private LocalDate expectedReturnDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerDay;

    private Integer plannedDays;

    @Column(precision = 14, scale = 2)
    private BigDecimal plannedAmount;

    private Integer carId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractId")
    @JsonIgnore
    private Contract contract;

    @OneToOne(mappedBy = "contractDetail", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Rental rental;
}
