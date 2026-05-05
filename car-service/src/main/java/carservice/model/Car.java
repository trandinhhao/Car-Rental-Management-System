package carservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tblCar")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 255)
    private String carName;

    @Column(length = 50, unique = true)
    private String licensePlate;

    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerDay;

    @Column(length = 255)
    private String brand;

    @Column
    private Integer seatCount;

    @Column(length = 500)
    private String description;
    @Column(length = 50)
    private String status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoryId")
    private CarCategory category;
}

