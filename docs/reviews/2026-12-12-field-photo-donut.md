# Dự án ảnh công trình và donut 2.5D — 12/12/2026

Theo yêu cầu người dùng, đổi dự án id9 thành **Quản lý ảnh công trình**, mã **FIELD-PHOTO**. Local Flyway V56 cập nhật tên hiển thị thành viên, version và các nhãn dữ liệu đã tạo; V57 tiếp tục đổi mã ticket, milestone, tài liệu và nhãn báo cáo. Không sửa migration đã áp dụng. Tên đăng nhập, mật khẩu và lịch sử audit giữ nguyên; tên hiển thị của tài khoản dùng chung cũng thay đổi tại các dự án khác. Nguồn gốc dữ liệu tạo bổ sung vẫn được ghi rõ trong tài liệu và audit, không coi là kết quả vận hành thực tế.

V56 nhập thêm 77 Bug kiểm thử khám phá độc lập, phân bố ngày 15/11–12/12/2026; không gắn tùy tiện vào case cũ. Tổng hiện tại 182 Bug: Chưa xử lý 78, Đang xử lý 42, Chờ xác nhận 33, Đóng – Đã xử lý 29. Tổng theo đợt 13/14/15 lần lượt 44/71/67. Các ticket có nội dung ảnh công trình, người báo lỗi và trạng thái bắt đầu; không tạo giả lịch sử chuyển trạng thái. Kết quả case, lượt thực hiện và phân công cũ không đổi.

Donut dùng SVG với cạnh dưới tối hơn, mặt nghiêng nhẹ và bóng mờ để tạo chiều sâu 2.5D. Giữ bảng màu trạng thái, tổng giữa vòng, số trên lát đủ rộng và bảng số lượng/tỷ lệ bên cạnh. Rê chuột hoặc focus vào lát/chú giải làm nổi trạng thái và hiện số liệu ở giữa. Biểu đồ tiếp tục dùng bộ lọc đợt kiểm thử chung; màn hẹp đưa chú giải xuống dưới.

## Kiểm chứng

- 45 frontend tests (BugStatusPie và ManagementAnalysisPage) PASS; build PASS, còn cảnh báo chunk lớn có từ trước.
- 7 backend tests (FieldPhotoProjectDataTest và TestAnalyticsTest) PASS; migration V57 cũng được biên dịch và áp dụng native thành công.
- Flyway native V56/V57 success; kiểm tra chỉ đọc xác nhận checksum toàn bộ import_rows, test_document_result_executions và test_document_assignments không đổi so với trước nhập. Mọi id/password_hash của identity_users giữ nguyên.
- API toàn dự án và cả 3 đợt trả đúng tổng 182/44/71/67; kỳ 12/11–12/12 có 77 Bug mới trên biểu đồ thời gian. Tên thành viên trả về không còn Demo; mã/tên ticket hiện tại của dự án không còn Demo.
- Chrome thật qua Playwright: tên dự án mới; chuyển toàn dự án → đợt15 → toàn dự án trả tổng 182 → 67 → 182; bốn lát donut; kích thước 1440/768/390 không tràn ngang trang. Đã xem ảnh desktop và mobile. Bằng chứng tại `var/analysis-user-20261212/field-photo-donut-{width}.png`.

Backup trước nhập: `var/analysis-user-20261212/before-field-photo.sql` khoảng 13,3MB, không chứa dữ liệu phiên. Chưa thử phục hồi; mysqldump có cảnh báo quyền đọc masking policy. Thư mục bằng chứng/backup được loại trừ qua `.git/info/exclude`. Native test cô lập không khả dụng do thiếu quyền CREATE DATABASE đã xác minh trước đó; không chạy test ghi/xóa lên database đang dùng. Coverage chưa đo.

Skill áp dụng: brainstorming, frontend-ui-engineering, tdd-workflow, security-and-hardening, browser-testing-with-devtools và verification-before-completion. Phạm vi và kiểu hiển thị đã được người dùng cho phép; không cần thêm vòng phê duyệt thiết kế. Không commit/push/merge/deploy. Không còn việc bắt buộc trong phạm vi yêu cầu này.
