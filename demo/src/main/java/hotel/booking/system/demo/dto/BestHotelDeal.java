package hotel.booking.system.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BestHotelDeal(UUID propertyId,
                            String propertyName,
                            String location,
                            LocalDate startDate,
                            LocalDate endDate,
                            BigDecimal totalPrice) {
}
