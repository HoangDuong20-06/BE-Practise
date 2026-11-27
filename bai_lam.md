# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [ DONE ] I1  - [DONE ] I2  - [DONE ] I3  - [DONE ] Endpoint GET /api/showtimes/{id}
- [DONE ] F1  - [ DONE] F2  - [ DONE] F3  - [ DONE] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Sử dụng `ReentrantLock` per showtime ID kèm với transaction `@Transactional` để đảm bảo chỉ một request có thể kiểm tra và trừ `availableSeeds` tại một thời điểm. Trước khi tạo booking, code thực hiện kiểm tra `showtime.getAvailableSeats() >= quantity`; nếu chưa đủ thì ném exception `NotEnoughSeatsException` và trả mã lỗi 409. Lock được giải phóng trong `finally block` đảm bảo các request khác vẫn được xử lý. Đã kiểm chứng bằng test đồng thời (concurrent test) và kiểm tra `availableSeats` luôn >= 0 sau các tình huống đặt vé lẫn thất bại.

### Cách bạn hoàn tác khi thanh toán lỗi

Khi `paymentGateway.charge()` ném `PaymentFailedException` (số tiền > 1.000.000 hoặc lỗi mạng), `@Transactional` sẽ tự động rollback toàn bộ operation. Vì `createdAt` và booking được lưu chỉ xảy ra sau khi payment thành công, nên khi rollback: (1) booking không được lưu xuống DB, (2) `availableSeats` của suất chiếu không bị thay đổi (giữ nguyên số ghế gốc), (3) khách không được tính là đã đặt vé, đảm bảo dữ liệu không bị inconsistent.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

| Tên test | Kiểm tra |
|---|---|
| `CustomerApiTest.thieuHoTenTraVe400VaKhongLuuDuLieu` | Thiếu fullName trả về 400 và DB không thêm dữ liệu |
| `CustomerApiTest.emailSaiDinhDangTraVe400` | Email sai định dạng trả về 400 |
| `CustomerApiTest.soDienThoaiSaiDinhDangTraVe400` | Số điện thoại sai định dạng trả về 400 |
| `CustomerApiTest.memberLevelSaiTraVe400` | MemberLevel sai trả về 400 |
| `CustomerApiTest.emailTrungTraVe409` | Email trùng lắp trả về 409 Conflict |
| `CustomerApiTest.duLieuHopLeDuocLuuVaMemberLevelMacDinhLaStandard` | Dữ liệu hợp lệ → 201, memberLevel mặc định là STANDARD |
| `CustomerApiTest.danhSachMacDinhPage0Size10` | GET /api/customers page 0 size 10 trả dữ liệu đúng |
| `CustomerApiTest.danhSachSapXepTheoIdTangDan` | Kết quả sắp xếp theo id tăng dần |
| `CustomerApiTest.phanTrangSize5TraVeDungTotalPages` | Phân trang size 5 trả totalPages đúng |
| `CustomerApiTest.trangVuotQuaTraVe200VoiContentRong` | Trang vượt quá trả 200 content rỗng nhưng totalElements đúng |
| `CustomerApiTest.pageAmTraVe400` | Page âm trả về 400 |
| `CustomerApiTest.sizeNgoaiKhoangTraVe400` | Size 0 hoặc > 50 trả về 400 |
| `CustomerApiTest.thamSoKhongPhaiSoTraVe400` | Tham số ?page=abc trả về 400 |
| `CustomerApiTest.bodyKhongPhaiJsonTraVe400` | Body không phải JSON trả về 400 |
| `TuKiemTraTest.apiMauTraVePhim` | Test endpoint GET /api/movies/{id} basic |
| `TuKiemTraTest.loiKhongTimThayDungDinhDangChung` | Test 404 cho movie không tồn tại |

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cách implement logic booking xử lý concurrency | AI gợi ý dùng `synchronized` block nhưng tôi chọn `ReentrantLock` vì có thể lock theo showtime ID riêng lẻ, giảm contention khi nhiều suất chiếu khác nhau được xử lý cùng lúc | Giữ | Lock theo ID suat chieu thích hợp hơn cho đa-tenant, test chứng minh `availableSeats` luôn >= 0 |
| 2 | Cách tính totalAmount với giảm giá GOLD | AI gợi ý `Math.round(total * 0.9)` nhưng tôi dùng phep chia nguyen `total * 9 / 10` để đảm bảo làm tròn xuống (floor) theo spec | Giữ | Phep chia nguyen dung cho requirement "lam tron xuong dong" |
| 3 | Cách thiết kế exception handling cho API | AI gợi ý dùng một exception handler toàn cục nhưng tôi tách riêng `MethodArgumentNotValidException` để trả chi tiết field errors, và `NotEnoughSeatsException` cho 409 | Sửa | Cần phân biệt rõ lỗi validate (400 kèm chi tiết) vs lỗi nghiệp vụ (409) để API user dễ xử lý |