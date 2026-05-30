package hotel.booking.system.demo.dto;

import lombok.*;


import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBookingRequestDTO {
    private UUID propertyId;
    private LocalDate startDate;
    private LocalDate  endDate;


}
