-- F3. Khách chi tiêu cao (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT
    c.full_name,
    c.email,
    SUM(b.quantity) as time_booking,
    SUM(b.total_amount) as total_spent
FROM bookings b
INNER JOIN customers as c ON b.customer_id = c.id
GROUP BY c.id, c.email
ORDER BY total_spent DESC , email DESC