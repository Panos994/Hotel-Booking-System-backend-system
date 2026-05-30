package hotel.booking.system.demo.agent_embabel;

import hotel.booking.system.demo.dto.BestHotelDeal;
import hotel.booking.system.demo.dto.BestPriceCriteria;
import hotel.booking.system.demo.entity.Property;
import hotel.booking.system.demo.repository.BookingRepository;
import hotel.booking.system.demo.repository.PropertyRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

@Service
public class BestPriceFinder {
    private final PropertyRepository propertyRepository;
    private final BookingRepository bookingRepository;

    public BestPriceFinder(PropertyRepository propertyRepository, BookingRepository bookingRepository) {
        this.propertyRepository = propertyRepository;
        this.bookingRepository = bookingRepository;
    }

    public BestHotelDeal findCheapestAvailable(BestPriceCriteria c){
        long nights = ChronoUnit.DAYS.between(c.startDate(), c.endDate());
        if (nights <= 0) throw new IllegalArgumentException("endDate must be after startDate");
        return propertyRepository.findByLocationIgnoreCase(c.location()).stream()
                .filter(p -> !bookingRepository.existsOverlappingBooking(
                        p.getId(),
                        c.startDate(),
                        c.endDate()
                ))
                .min(Comparator.comparing(Property::getPricePerNight))
                .map(p -> new BestHotelDeal(
                        p.getId(),
                        p.getName(),
                        p.getLocation(),
                        c.startDate(),
                        c.endDate(),
                        p.getPricePerNight().multiply(BigDecimal.valueOf(nights))
                ))
                .orElseThrow(() -> new IllegalArgumentException("No available properties found"));
    }
}
