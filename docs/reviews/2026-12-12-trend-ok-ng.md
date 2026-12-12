# Biểu đồ chỉ còn case OK và NG — 12/12/2026

Yêu cầu mới thay thế phần hiển thị bốn đường ở lần trước: biểu đồ **Số case OK và NG theo thời gian** chỉ hiển thị Case OK xanh `#11867b` và Case NG đỏ `#d34646`. Chú giải, trục tỷ lệ và tooltip chỉ dùng hai chỉ số này; giữ đường mảnh, đường dọc khi rê chuột và các bộ lọc đã có.

API bổ sung `ng` tính từ kết quả NG cuối cùng của mỗi case trong ngày, cùng quy tắc khử lặp như OK. Không lấy số Bug mới làm số NG. Các trường bugs/pending/na được giữ trong response để tương thích nhưng không dùng trong biểu đồ này. Không sửa dữ liệu hoặc migration; giữ sửa lỗi bảo toàn kỳ khi đổi đợt.

Kiểm chứng: test RED xác nhận thiếu ng và còn bốn đường. Sau sửa, 54 frontend tests (TestingTrend, TestDashboards, ManagementAnalysisPage) và 6 backend TestAnalyticsTest PASS; build PASS với cảnh báo chunk lớn có từ trước. Test bao gồm NG lặp, NG bị thay bởi OK, ngày chỉ có Bug, trường ng thiếu không lấy bugs thay thế, trục không bị ảnh hưởng bởi Pending/NA/Bug, tooltip và đổi phạm vi.

Chrome thật xác nhận đúng hai đường, hai nhãn chú giải và tooltip; API OK/NG toàn dự án bằng tổng ba đợt theo từng ngày. Ví dụ đợt15 ngày 08/12/2026: OK7, NG4 dù Bug mới1. Desktop1440/mobile390 không tràn ngang trang; không có lỗi JavaScript hay alert. Bằng chứng `var/analysis-user-20261212/trend-ok-ng-{width}.png`; đã xem screenshot desktop. Backend local đã khởi động lại để trả trường ng.

Tiếp tục dùng frontend-ui-engineering, tdd-workflow và kiểm tra trình duyệt theo browser-testing-with-devtools. Coverage chưa đo. Không chạy test ghi/xóa database đang dùng; không commit/push/merge/deploy. Không còn việc bắt buộc.
