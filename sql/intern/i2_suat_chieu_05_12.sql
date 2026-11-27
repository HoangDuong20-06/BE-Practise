-- I2. Suất chiếu ngày 05/12/2026 còn từ 20 ghế (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT m.title  as title,
       mv.name as room_name,
       st.start_time as start_time,
       st.available_seats as available_seats
FROM showtimes as st
INNER JOIN rooms as mv ON st.room_id = mv.id
INNER JOIN movies as m ON st.movie_id = m.id
WHERE st.start_time >= '2026-12-05'
  AND st.start_time < '2026-12-06'
AND available_seats >= 20
ORDER BY start_time ASC, room_name ASC;