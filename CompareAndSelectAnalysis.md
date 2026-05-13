# PHẦN 2 - SO SÁNH & LỰA CHỌN GIẢI PHÁP

# 1. Bảng so sánh

| Tiêu chí | Long Transaction | Reservation + Scheduler |
|---|---|---|
| Độ đơn giản | Dễ | Trung bình |
| Hiệu năng | Thấp | Cao |
| Lock database | Rất lâu | Rất ngắn |
| Khả năng scale | Kém | Tốt |
| Nguy cơ deadlock | Cao | Thấp |
| Chịu tải cao | Không tốt | Rất tốt |
| Tài nguyên DB | Tốn nhiều | Tối ưu |
| Recovery khi crash | Khó | Dễ |
| Phù hợp e-commerce lớn | Không | Có |

---

# 2. Phân tích Long Transaction

## Ưu điểm

- Logic dễ triển khai
- Ít bảng dữ liệu phụ

---

## Nhược điểm

- Transaction kéo dài nhiều phút
- Giữ lock quá lâu
- Block user khác
- Dễ deadlock
- Không phù hợp production lớn

---

# 3. Phân tích Reservation Pattern

## Ưu điểm

- Transaction ngắn
- Commit nhanh
- Không block database
- Dễ scale horizontal
- Tách biệt payment và inventory

---

## Nhược điểm

- Phức tạp hơn
- Cần scheduler
- Cần bảng reservation riêng

---

# 4. Chốt lựa chọn

# Chọn: Reservation + Scheduled Task

---

# 5. Lý do lựa chọn

Hệ thống thương mại điện tử:
- có lượng concurrent user rất lớn
- transaction dài sẽ gây nghẽn DB

Reservation pattern giúp:
- giảm lock
- tăng throughput
- tăng khả năng chịu tải

---

# 6. Kết luận cuối

Trong thực tế:

# Không nên dùng Long-running Transaction cho bài toán giữ hàng.

Giải pháp chuẩn production là:
- Reservation riêng
- Scheduler release stock
- Transaction ngắn
- Isolation hợp lý
- Retry & Recovery mechanism.