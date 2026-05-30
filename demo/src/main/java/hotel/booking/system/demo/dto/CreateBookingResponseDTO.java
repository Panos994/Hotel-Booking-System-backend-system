package hotel.booking.system.demo.dto;

import hotel.booking.system.demo.entity.BookingStatus;
import lombok.*;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBookingResponseDTO {
    private UUID bookingId;

    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    private LocalDateTime createdAt;

}
