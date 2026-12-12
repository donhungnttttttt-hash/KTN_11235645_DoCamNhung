# Dữ liệu hoạt động chênh lệch — 12/12/2026

Theo yêu cầu người dùng, đã áp dụng local Flyway V55: thêm 120 lượt test lại mẫu trên case cũ chưa được sửa trong tháng 12, không sửa V54. Chỉ tác động dự án DEMO47-02. Mỗi đợt, tester03–06 được bổ sung 4/8/12/16 case; tổng mới theo người 36/48/60/72, gồm 9/12/15/18 case có Bug. Tỷ lệ Bug toàn kỳ đều 25%; số lượng khác nhau. Ngày thực hiện mới 11/11–12/12/2026, thời điểm nhập audit là thời điểm nạp dữ liệu. Không thay đổi ngày tạo tài khoản hoặc giả mạo thời điểm nhập.

Giữ dữ liệu lịch sử, mật khẩu, trạng thái hiện tại và người test đầu tiên. Có lịch sử phân công và execution mới. Transaction rollback nếu dữ liệu không đủ; chỉ nhận bốn tài khoản có dấu vết seed V54.

Kiểm chứng: 5 unit test V54/V55 PASS; native migration success55. Baseline đọc trước/sau: đúng120 result_version tăng1, trạng thái/first tester/số dòng và mọi kết quả ngoài project9 giữ nguyên. API cả3 đợt trả 12/16/20/24 case theo người; kỳ12/11–12/12 trả35/47/58/70, kỳ1/12–12/12 trả22/27/31/35. Biểu đồ đường có31 ngày trong kỳ1tháng; Chrome xác nhận thanh dài khác nhau. Screenshot `var/analysis-user-20261212/varied-testers-dashboard.png`.

Backup trước thay đổi `var/analysis-user-20261212/before-varied-activity.sql` (11,3MB, không chứa dữ liệu phiên); chưa thử phục hồi. Native test cô lập không khả dụng do quyền CREATE DATABASE đã được kiểm tra ở V54; không chạy test ghi/xóa trên database đang dùng. Chỉ nạp dữ liệu đã được người dùng yêu cầu rồi kiểm tra đọc. Coverage chưa đo. Không commit/push/deploy.
