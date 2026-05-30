package hotel.booking.system.demo.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BestPriceRequest {
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private int guests;
}
