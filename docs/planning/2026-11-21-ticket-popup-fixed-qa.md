# Ticket popup, Fixed và điều kiện QA — 21/11/2026

Theo phản hồi UI và xác nhận của người dùng: chặn chuyển testcase sang OK khi còn QA chưa kết thúc. Tiếp tục nhánh `system-design`.

- [x] Tái hiện popup tự cuộn bảng, thiếu Fixed và thiếu điều kiện QA bằng kiểm thử hành vi thất bại.
- [x] Bỏ phần tăng chiều rộng/cuộn bảng; popup tự đổi bên và nằm trong viewport. Hai nút thao tác xếp dọc, có khoảng cách.
- [x] Bổ sung vòng `Unexecuted → OK → NG → P → Fixed → NA → Unexecuted`, filter, lưu kết quả/lịch sử và thống kê Fixed.
- [x] Chặn OK khi còn QA mở trên cả liên kết nguồn và liên kết bổ sung; chặn tạo/gắn/mở lại QA chưa kết thúc trên case OK. Đồng bộ đường ghi từ execution cũ.
- [x] Kiểm thử MySQL cô lập, frontend, build, trình duyệt thực và cập nhật nhật ký.

QA đã kết thúc vẫn là lịch sử hợp lệ; Bug chờ kiểm tra lại vẫn được đếm. Không tự sửa kết quả hoặc xóa QA trong dữ liệu cũ. Fixed của testcase độc lập với trạng thái đóng Ticket. Không có migration mới, commit/push/merge.

[Bằng chứng kiểm tra và giới hạn](../reviews/2026-11-21-ticket-popup-fixed-qa.md).
