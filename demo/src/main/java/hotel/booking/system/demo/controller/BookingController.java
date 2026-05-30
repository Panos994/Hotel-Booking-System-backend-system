package hotel.booking.system.demo.controller;

import hotel.booking.system.demo.dto.CreateBookingRequestDTO;
import hotel.booking.system.demo.dto.CreateBookingResponseDTO;
import hotel.booking.system.demo.entity.Booking;
import hotel.booking.system.demo.entity.BookingStatus;
import hotel.booking.system.demo.security.CustomUserDetails;
import hotel.booking.system.demo.service.BookingService;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<CreateBookingResponseDTO> createBooking(@RequestBody CreateBookingRequestDTO dto,  @AuthenticationPrincipal CustomUserDetails user){
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(dto, user.getUser().getId()));
    }

    @PostMapping("/{propertyId}/overlap")
    public ResponseEntity<Boolean> checkOverlap(@PathVariable UUID propertyId, @RequestParam LocalDateTime startDate, @RequestParam LocalDateTime endDate){
        return ResponseEntity.ok(bookingService.existOverlappingBooking(propertyId, startDate.toLocalDate(), endDate.toLocalDate()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<CreateBookingResponseDTO>> getUserBooking(@AuthenticationPrincipal CustomUserDetails user){
        return ResponseEntity.status(HttpStatus.OK).body(mapToResponse(bookingService.getBookingsForUser(user.getUser().getId())));

    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<CreateBookingResponseDTO>> getPropertyBooking(@PathVariable UUID propertyId){
        return ResponseEntity.status(HttpStatus.OK).body(mapToResponse(bookingService.getBookingsForProperty(propertyId)));
    }
    @GetMapping("/status")
    public ResponseEntity<List<CreateBookingResponseDTO>> getBookingsByStatus(@RequestParam BookingStatus status){
        return ResponseEntity.status(HttpStatus.OK).body(mapToResponse(bookingService.getBookingByStatus(status)));
    }


    private List<CreateBookingResponseDTO> mapToResponse(List<Booking> bookings){
        return bookings.stream().map(this::mapToResponse).toList();
    }

    private CreateBookingResponseDTO mapToResponse(Booking booking){
        return CreateBookingResponseDTO.builder()
                .bookingId(booking.getId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }

}
