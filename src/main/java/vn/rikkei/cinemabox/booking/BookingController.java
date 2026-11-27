package vn.rikkei.cinemabox.booking;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final CustomerRepository customerRepository;

    public BookingController(
            BookingService bookingService,
            BookingRepository bookingRepository,
            ShowtimeRepository showtimeRepository,
            CustomerRepository customerRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.customerRepository = customerRepository;
    }

    /** Factory: from Booking entity */
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getCustomer().getId(),
                b.getShowtime().getId(),
                b.getQuantity(),
                b.getTotalAmount(),
                b.getStatus(),
                b.getPaymentRef(),
                b.getCreatedAt()
        );
    }

    /** POST /api/bookings
     *  Body: { "customerId": Long, "showtimeId": Long, "quantity": Integer (1..10) }
     *  Success: 201 với BookingResponse
     *  Validation error: 400
     *  Customer/Showtime not found: 404
     *  Not enough seats: 409
     *  Payment failed: 402
     */
    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingCreateReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(req));
    }

    /** GET /api/bookings/{id} */
    @GetMapping("/{id}")
    public BookingResponse getById(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(b -> BookingController.from(b))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy booking id=" + id));
    }

    /** POST /api/bookings/{id}/cancel */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy booking id=" + id));
        if (!"CONFIRMED".equals(booking.getStatus())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(BookingController.from(booking));
        }
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
        // Trở lại ghế cho suất chiếu
        Showtime showtime = booking.getShowtime();
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getQuantity());
        showtimeRepository.save(showtime);
        return ResponseEntity.ok(BookingController.from(booking));
    }
}