# Toggle tiến độ và bỏ ghi chú biểu đồ

Tiến độ từng đợt có nút Tổng quan/Chi tiết dạng nhóm toggle aria-pressed, mặc định Tổng quan. Tổng quan hiển thị tổng đã test/chưa test; Chi tiết hiển thị OK/NG/Pending/Fixed/NA. Chuyển chế độ giữ nguyên tổng và tỷ lệ, không gọi API thêm. Tiếp nhận yêu cầu trong khi thực hiện: bỏ mô tả phụ ở cả năm panel, giữ nhãn số liệu/chú giải màu.

47 targeted frontend tests PASS. Chrome kiểm tra hai chiều toggle, không còn paragraph ghi chú trong panel và không tràn ngang ở1920/1440/768/390. Script `var/analysis-user-20261212/check-analytics-toggle.cjs`. Không thay API/DB. Skills frontend-ui-engineering, tdd-workflow, verification-before-completion dùng trong phiên; coverage NOT_MEASURED. Không commit/push/merge/deploy.
