package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tblCarConditionReport")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CarConditionReport {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50)
    private String reportType;

    @Column(length = 50)
    private String fuelLevel;

    private Integer currentKm;

    @Column(length = 255)
    private String exteriorCondition;

    @Column(length = 255)
    private String interiorCondition;

    @Column(length = 500)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rentalId")
    @JsonIgnore
    private Rental rental;
}
