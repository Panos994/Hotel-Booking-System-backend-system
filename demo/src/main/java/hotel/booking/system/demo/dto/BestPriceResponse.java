package hotel.booking.system.demo.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BestPriceResponse {
    private UUID propertyId;
    private String propertyName;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPrice;
}
