-- I3. Vé đã xác nhận của khách an.nguyen@example.com (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT
    b.booking_id as booking_id,
    m.title,
    st.start_time,
    b.quantity,
    b.total_amounts
FROM bookings as b
INNER JOIN showtimes as st ON b.showtimes_id = st.id
INNER JOIN movies as m ON st.movies_id = m.id
INNER JOIN customers as cs ON b.customer_id = cs.id
WHERE cs.email = 'an.nguyen@example.com'
AND b.status = 'CONFIRMED'
ORDER BY st.start_time ASC