package userservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tblUser")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100, unique = true)
    private String username;

    @Column(length = 255)
    private String password;

    @Column(length = 255)
    private String fullName;

    @Column(length = 50)
    private String role;

    @Column(length = 50)
    private String status;
}
