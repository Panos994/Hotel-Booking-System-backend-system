package hotel.booking.system.demo.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePropertyResponseDTO {
    private UUID ownerId;
    private String name;
    private String location;
    private BigDecimal pricePerNight;
}
