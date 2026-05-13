# Phần 1 - Phân Tích & Đề Xuất Giải Pháp

## 1. Bối cảnh bài toán

Rikkei Mall đang gặp vấn đề về giữ hàng trong giỏ khi lượng truy cập lớn.

Khi khách hàng thêm sản phẩm vào giỏ và nhấn Checkout, hệ thống cần **tạm giữ (reserve)** số lượng sản phẩm trong **15 phút**.

---

## 2. Quy tắc nghiệp vụ

**Nếu khách thanh toán thành công:**

- Xác nhận đơn hàng
- Trừ kho vĩnh viễn

**Nếu khách không thanh toán:**

Sau 15 phút:

- Hệ thống tự động release hàng
- Cộng stock trở lại kho

---

## 3. Dữ liệu đầu vào (Input)

| Dữ liệu | Ý nghĩa |
|---|---|
| `productId` | ID sản phẩm |
| `quantity` | Số lượng cần giữ |
| `userId` | Người checkout |
| `reserveTime` | Thời điểm giữ hàng |

---

## 4. Kết quả mong muốn (Output)

| Trường hợp | Kết quả |
|---|---|
| Còn hàng | Reserve thành công |
| Hết hàng | Báo hết hàng |
| Thanh toán thành công | Trừ kho vĩnh viễn |
| Timeout 15 phút | Hoàn kho tự động |

---

## 5. Vấn đề nguy hiểm

Nếu dùng transaction kéo dài 15 phút:

```
BEGIN TRANSACTION
...
wait 15 minutes
...
COMMIT
```

Sẽ gây:

- Lock database quá lâu
- Block user khác
- Giảm hiệu năng
- Deadlock
- Nghẽn hệ thống

---

## 6. Bẫy dữ liệu

Trong thời gian giữ hàng, có thể xảy ra:

- Product bị xoá
- User session timeout
- Server crash
- Client mất kết nối

> => Hệ thống phải có cơ chế **recovery an toàn**.

---

## 7. Giải pháp 1 — Long Transaction

**Ý tưởng:** Khi user checkout, mở transaction, lock sản phẩm và giữ transaction tới khi thanh toán xong.

**Quy trình:**

```
1. Begin Transaction
2. Lock Product
3. Trừ stock tạm thời
4. Chờ thanh toán
5. Nếu success  → commit
   Nếu timeout  → rollback
```

**Ưu điểm:**

- Logic đơn giản, dễ hiểu

**Nhược điểm:**

- Lock DB cực lâu
- Hiệu năng thấp
- Nguy cơ deadlock cao
- Không phù hợp hệ thống lớn

---

## 8. Giải pháp 2 — Reservation + Scheduled Task

**Ý tưởng:** Không giữ transaction lâu. Thay vào đó, tạo trạng thái reserve riêng, giảm stock ngay, dùng scheduler để tự động release.

**Quy trình:**

*Checkout:*

```
1. Begin Transaction
2. Kiểm tra stock
3. Trừ stock
4. Tạo Reservation
5. Commit ngay
```

*Payment Success:*

```
1. Đánh dấu Reservation = PAID
2. Giữ nguyên stock
```

*Timeout — Scheduler chạy mỗi phút:*

```
1. Tìm reservation hết hạn
2. Hoàn stock
3. Đánh dấu EXPIRED
```

**Ưu điểm:**

- Không lock lâu
- Hiệu năng cao
- Scale tốt
- Phù hợp e-commerce lớn

**Nhược điểm:**

- Logic phức tạp hơn
- Cần scheduler / background job

---

## 9. Isolation Level

**READ COMMITTED:**

- Hiệu năng tốt
- Chấp nhận được cho e-commerce

**REPEATABLE READ:**

- An toàn hơn
- Tốn tài nguyên hơn

---

## 10. Đề xuất phù hợp nhất

**Chọn: Reservation + Scheduled Task**

Lý do:

- Không gây long transaction
- Không lock DB quá lâu
- Chịu tải tốt
- Thực tế các hệ thống lớn đều dùng: Shopee, Lazada, Amazon

---

## 11. Kết luận

Bài toán này không chỉ là transaction đơn thuần. Nó liên quan tới:

- Concurrency
- Reservation pattern
- Distributed consistency
- Timeout recovery

**Giải pháp phù hợp nhất:**

- Reservation riêng
- Commit nhanh
- Scheduler xử lý timeout