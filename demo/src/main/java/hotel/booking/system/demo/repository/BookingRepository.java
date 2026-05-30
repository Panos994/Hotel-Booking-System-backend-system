package hotel.booking.system.demo.repository;

import hotel.booking.system.demo.entity.Booking;
import hotel.booking.system.demo.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    @Query("""
    SELECT COUNT(b) > 0
    FROM Booking b
    WHERE b.property.id = :propertyId
      AND b.status = 'CONFIRMED'
      AND b.startDate < :endDate
      AND b.endDate > :startDate
""")
    boolean existsOverlappingBooking(
            UUID propertyId,
            LocalDate startDate,
            LocalDate endDate
    );


    List<Booking> findByUser_Id(UUID userId);

    List<Booking> findByProperty_Id(UUID propertyId);

    List<Booking> findByStatus(BookingStatus status);
}
