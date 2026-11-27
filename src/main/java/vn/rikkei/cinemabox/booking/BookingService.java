package vn.rikkei.cinemabox.booking;

import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.payment.PaymentFailedException;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

import java.time.LocalDateTime;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Component;

@Component
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final CustomerRepository customerRepository;
    private final PaymentGateway paymentGateway;

    private final java.util.concurrent.ConcurrentHashMap<Long, Lock> showtimeLocks =
            new java.util.concurrent.ConcurrentHashMap<>();

    public BookingService(BookingRepository bookingRepository,
                          ShowtimeRepository showtimeRepository,
                          CustomerRepository customerRepository,
                          PaymentGateway paymentGateway) {
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.customerRepository = customerRepository;
        this.paymentGateway = paymentGateway;
    }

    public BookingResponse create(BookingCreateReq req) {
        if (req.customerId() == null || req.showtimeId() == null || req.quantity() == null) {
            throw new IllegalArgumentException("Thieu tham so customerId, showtimeId hoac quantity");
        }
        if (req.quantity() < 1 || req.quantity() > 10) {
            throw new IllegalArgumentException("Quantity phai tu 1 den 10");
        }

        Long showtimeId = req.showtimeId();

        Lock lock = showtimeLocks.computeIfAbsent(showtimeId, k -> new ReentrantLock());
        lock.lock();
        try {
            Customer customer = customerRepository.findById(req.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay khach id=" + req.customerId()));

            Showtime showtime = showtimeRepository.findById(showtimeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay suat chieu id=" + showtimeId));

            if (showtime.getAvailableSeats() < req.quantity()) {
                throw new NotEnoughSeatsException("Suat chieu " + showtimeId + " khong con du " + req.quantity() + " ghe (con: " + showtime.getAvailableSeats() + ")");
            }

            long totalAmount = showtime.getPrice() * req.quantity();
            if ("GOLD".equals(customer.getMemberLevel())) {
                totalAmount = totalAmount * 9 / 10;
            }

            String paymentRef;
            try {
                Thread.sleep(80);
                paymentRef = paymentGateway.charge(customer.getId(), totalAmount);
            } catch (PaymentFailedException e) {
                throw new FailedPaymentException("Thanh toan bi choi: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new FailedPaymentException("Thread bi interrupt khi goi payment gateway");
            }

            Booking booking = new Booking();
            booking.setCustomer(customer);
            booking.setShowtime(showtime);
            booking.setQuantity(req.quantity());
            booking.setTotalAmount(totalAmount);
            booking.setStatus("CONFIRMED");
            booking.setPaymentRef(paymentRef);
            booking.setCreatedAt(LocalDateTime.now());

            bookingRepository.save(booking);

            showtime.setAvailableSeats(showtime.getAvailableSeats() - req.quantity());
            showtimeRepository.save(showtime);

            return new BookingResponse(booking.getId(), customer.getId(), showtime.getId(),
                    booking.getQuantity(), booking.getTotalAmount(), booking.getStatus(),
                    booking.getPaymentRef(), booking.getCreatedAt());

        } finally {
            lock.unlock();
        }
    }

    public static class NotEnoughSeatsException extends RuntimeException {
        public NotEnoughSeatsException(String message) {
            super(message);
        }
    }

    public static class FailedPaymentException extends RuntimeException {
        public FailedPaymentException(String message) {
            super(message);
        }
    }
}