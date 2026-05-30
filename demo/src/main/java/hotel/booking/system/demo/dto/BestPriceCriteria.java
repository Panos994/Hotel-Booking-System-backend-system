package hotel.booking.system.demo.dto;

import java.time.LocalDate;

public record BestPriceCriteria(String location, LocalDate startDate, LocalDate endDate, int guests) {
}
