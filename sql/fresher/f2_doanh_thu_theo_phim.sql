-- F2. Doanh thu theo phim (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT m.title,
       SUM(b.quantity) as ticket,
       SUM(b.total_amount) as total
FROM movies as m
LEFT JOIN showtimes as st ON st.movie_id = m.id
LEFT JOIN bookings as b ON b.showtime_id = st.id
AND b.status = 'CONFIRMED'
GROUP BY m.id, m.title
ORDER BY total DESC , title DESC ;