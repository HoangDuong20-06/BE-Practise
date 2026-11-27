package vn.rikkei.cinemabox.booking;

/** Thể payload yêu cầu tạo booking. */
public record BookingCreateReq(
        Long customerId,
        Long showtimeId,
        Integer quantity
) {
    public boolean isValid() {
        return customerId != null && showtimeId != null && quantity != null && quantity >= 1 && quantity <= 10;
    }
}