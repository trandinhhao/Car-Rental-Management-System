package contractrentalservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Giống {@code carservice.model.CarCategory} — nhận JSON từ car-service, không map bảng ở service này.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarCategory {

    private Integer id;
    private String categoryName;
    private String description;
}
