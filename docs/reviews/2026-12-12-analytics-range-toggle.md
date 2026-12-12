# Khoảng ngày và toggle gọn

Thay ngày/tuần/tháng bằng Từ ngày–Đến ngày và chọn nhanh Toàn bộ/1 tháng/3 tháng/6 tháng theo ảnh. Mặc định1 tháng lùi từ hôm nay; tháng ngắn chặn ở ngày cuối hợp lệ. Người dùng sửa ngày thì bỏ trạng thái preset; khoảng ngược/thiếu không gửi request, hiển thị lỗi. Toàn bộ dùng mốc dưới DATE của MySQL1000-01-01 đến ngày hiện tại; UI để trống ngày bắt đầu. Backend bỏ giới hạn366 ngày, vẫn kiểm tra thứ tự/phạm vi ngày và quyền dự án. Không đổi DB.

Tiếp nhận yêu cầu khi đang làm: toggle Tổng quan/Chi tiết thu nhỏ, button30px/font13px, cùng hàng với tên biểu đồ bằng flex heading. Trên mobile tên có thể xuống dòng trong phần tiêu đề, toggle vẫn ở cùng hàng.

Kiểm chứng:113 reporting tests, thêm test khoảng ngày và chạy6 tests PASS;8 backend tests PASS. Sau sửa toggle48 targeted frontend tests PASS; build PASS với cảnh báo chunk cũ. Chrome thật cả4 preset HTTP200, gồm Toàn bộ;1920/1440/768/390 không tràn trang, toggle cao<=36px và tâm dọc thẳng hàng tiêu đề. Script `var/analysis-user-20261212/check-analytics-range.cjs`; ảnh `analytics-range-*.png`. Backend local khởi động lại; không ghi dữ liệu kiểm thử. Coverage NOT_MEASURED. Skills frontend-ui-engineering/tdd-workflow/verification-before-completion đã đọc trong phiên. Không commit/push/merge/deploy.
