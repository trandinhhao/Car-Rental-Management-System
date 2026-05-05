package customerservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tblCustomer")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Customer {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 255)
    private String fullName;

    @Column(length = 20, unique = true)
    private String phoneNumber;

    @Column(length = 20, unique = true)
    private String cccd;

    @Column(length = 255, unique = true)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(length = 50)
    private String status;
}
