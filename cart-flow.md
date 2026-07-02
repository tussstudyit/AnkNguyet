# Luồng hoạt động Giỏ hàng

## 1. Thêm sách vào giỏ — `POST /cart/add/{bookId}`

```
CartController.add()
  └── CartService.add(bookId, quantity)
        ├── currentUserService.requireCurrentUser()
        ├── bookRepository.findByIdAndActiveTrue(bookId)          // kiểm tra sách tồn tại & active
        ├── cartItemRepository.findByUserIdAndBookId(userId, bookId)
        │     ├── Đã có → cộng dồn quantity
        │     └── Chưa có → tạo CartItem mới (quantity = 0 + quantity)
        │   [Nếu tổng quantity > availableQuantity → throw BusinessException]
        └── cartItemRepository.save(item)
```

---

## 2. Cập nhật số lượng — `POST /cart/{itemId}/update`

```
CartController.update()
  └── CartService.update(itemId, quantity)
        ├── currentUserService.requireCurrentUser()
        ├── cartItemRepository.findByIdAndUserId(itemId, userId)
        ├── quantity <= 0 → cartItemRepository.delete(item)       // xóa luôn item
        └── quantity > 0 → item.setQuantity(quantity)             // cập nhật, JPA tự save
              [Nếu quantity > availableQuantity → throw BusinessException]
```

---

## 3. Xóa một sản phẩm — `POST /cart/{itemId}/remove`

```
CartController.remove()
  └── CartService.remove(itemId)
        ├── currentUserService.requireCurrentUser()
        └── cartItemRepository.findByIdAndUserId(itemId, userId)
              └── ifPresent → cartItemRepository.delete(item)
```

---

## 4. Xóa toàn bộ giỏ khi đặt hàng — `POST /cart/confirm`

```
CartController.confirm()
  └── OrderService.confirmCurrentCart()                           // @Transactional
        ├── currentUserService.requireCurrentUser()
        ├── cartItemRepository.findByUserIdOrderByCreatedAtAsc(userId)
        │     └── [Nếu rỗng → throw BusinessException]
        ├── [Tạo BookOrder: status=CONFIRMED, paymentStatus=UNPAID, reservedUntil=now+48h]
        ├── [Với mỗi CartItem]
        │     ├── bookRepository.findByIdForUpdate(bookId)        // lock row
        │     ├── book.reserve(quantity)                          // giữ tồn kho
        │     └── order.addItem(orderItem)
        ├── orderRepository.save(order)
        ├── reservationRepository.save(stockReservation)
        ├── inventoryTransactionRepository.save(...)              // ghi log kho
        └── cartItemRepository.deleteByUserId(userId)             // ← XÓA TOÀN BỘ GIỎ HÀNG
```

> **Lưu ý:** Toàn bộ hàm `confirmCurrentCart()` chạy trong 1 transaction. Nếu bất kỳ bước nào lỗi (sách hết hàng...) → rollback, giỏ hàng giữ nguyên.
