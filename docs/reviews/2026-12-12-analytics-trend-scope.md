# Biểu đồ đường và phạm vi tiến độ

Thay Phân bổ công việc bằng Số lỗi và case OK theo thời gian. Hai đường Bug mới (đỏ, nét đứt) và Case OK (xanh); dùng cùng khoảng ngày và featureId bên trên. Bug mới tính theo ngày tạo ticket, không đồng nhất với NG. Case OK lấy kết quả cuối cùng của một row trong ngày thực thi, khử trùng mọi actor; ngày không có execution metadata dùng ngày audit giờ Việt Nam. Loại dữ liệu đã lưu trữ/xóa theo phạm vi analytics hiện có. Không ghi dữ liệu/migration.

SVG có trục ngày thực, số nguyên trên trục Y, tooltip/focus nêu chính xác hai số trong ngày. Chèn điểm0 quanh khoảng trống thay vì nối hai ngày hoạt động thành đường giả định liên tục; không cấp phát hàng trăm nghìn ngày từ mốc Toàn bộ. Mobile cuộn ngang bên trong chart. Empty state khi không có dữ liệu, không tạo số giả.

Yêu cầu bổ sung: chọn một đợt thì tiến độ chỉ hiện đợt đó; Toàn bộ hiện lại mọi đợt. Giữ catalog đầy đủ cho dropdown, chỉ lọc dữ liệu vẽ. Cả chế độ Tổng quan/Chi tiết dùng cùng tập đã lọc.

Kiểm chứng: test RED cho tổng hợp ngày và phạm vi tiến độ trước sửa.117 frontend reporting tests PASS,9 backend tests PASS, build PASS (cảnh báo chunk hiện hữu). Native Chrome kiểm tra endpoint trend, hai đường, chuyển feature15 chỉ1 progressbar rồi Toàn bộ3, preset dùng chung và màn1920/1440/768/390 không tràn ngang. Script `var/analysis-user-20261212/check-analytics-trend.cjs`. Coverage NOT_MEASURED. Skills frontend-ui-engineering/tdd-workflow/verification-before-completion đã đọc trong phiên. Không commit/push/merge/deploy.
