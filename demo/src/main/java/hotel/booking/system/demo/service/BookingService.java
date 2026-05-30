package hotel.booking.system.demo.service;

import hotel.booking.system.demo.dto.CreateBookingRequestDTO;
import hotel.booking.system.demo.dto.CreateBookingResponseDTO;
import hotel.booking.system.demo.entity.Booking;
import hotel.booking.system.demo.entity.BookingStatus;
import hotel.booking.system.demo.entity.Property;
import hotel.booking.system.demo.entity.User;
import hotel.booking.system.demo.exception.BadRequestException;
import hotel.booking.system.demo.exception.ConcurrencyException;
import hotel.booking.system.demo.repository.BookingRepository;
import hotel.booking.system.demo.repository.PropertyRepository;
import hotel.booking.system.demo.repository.UserRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class BookingService {
    private static final int MAX_RETRIES = 3;

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository, PropertyRepository propertyRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
    }

    public <T> T executeWithRetry(Supplier<T> action) {
        int attempts = 0;
        while (true) {
            try {
                return action.get();
            } catch (ObjectOptimisticLockingFailureException ex) {
                attempts++;
                if (attempts >= MAX_RETRIES) {
                    throw new ConcurrencyException("Failed to complete booking after " + MAX_RETRIES + " attempts due to concurrent modifications. Please try again.");
                }
            }
        }
    }

    //wrap createBooking in executeWithRetry to handle optimistic locking exceptions
    public CreateBookingResponseDTO createBooking(CreateBookingRequestDTO dto, UUID userId) {
        return executeWithRetry(() -> doCreateBooking(dto, userId));
    }

    public CreateBookingResponseDTO doCreateBooking(CreateBookingRequestDTO dto, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        Property property = propertyRepository.findByIdWithLock(dto.getPropertyId()).orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + dto.getPropertyId()));
        if (dto.getStartDate().isAfter(dto.getEndDate()) || dto.getStartDate().isEqual(dto.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        if (dto.getStartDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot book in the past");
        }
        if (dto.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
        if (bookingRepository.existsOverlappingBooking(property.getId(), dto.getStartDate(), dto.getEndDate())) {
            throw new IllegalArgumentException("Room is already booked for the selected dates");
        }
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setProperty(property);
        booking.setStartDate(dto.getStartDate());
        booking.setEndDate(dto.getEndDate());
        booking.setStatus(BookingStatus.CONFIRMED);

        bookingRepository.save(booking);
        return CreateBookingResponseDTO.builder()
                .bookingId(booking.getId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .createdAt(booking.getCreatedAt())
                .build();
    }

    public boolean existOverlappingBooking(UUID propertyId,
                                           LocalDate startDate,
                                           LocalDate endDate) {
        return bookingRepository.existsOverlappingBooking(propertyId, startDate, endDate);
    }

    public List<Booking> getBookingsForUser(UUID userId) {
        return bookingRepository.findByUser_Id(userId);
    }

    public List<Booking> getBookingsForProperty(UUID propertyId) {
        return bookingRepository.findByProperty_Id(propertyId);
    }

    public List<Booking> getBookingByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }

}
