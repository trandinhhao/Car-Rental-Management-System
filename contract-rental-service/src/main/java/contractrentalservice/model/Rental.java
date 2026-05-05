package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tblRental")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rental {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonProperty("actualPickupDate")
    private LocalDateTime actualPickupDateTime;

    @JsonProperty("actualReturnDate")
    private LocalDateTime actualReturnDateTime;

    private Integer totalDays;

    @Column(precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(length = 50)
    private String status;

    private Integer carId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractDetailId")
    @JsonIgnore
    private ContractDetail contractDetail;

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<CarConditionReport> reports;

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Penalty> penalties;
}
