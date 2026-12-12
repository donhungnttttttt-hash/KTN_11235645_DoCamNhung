# Thêm tester và dữ liệu DEMO47 — 12/12/2026

Theo yêu cầu người dùng, đã áp dụng migration local V54 cho dự án `TMS-DEMO47-02` / id 9. Không sửa migration cũ.

- Thêm tester03–tester06: USER, không có quyền tạo tài khoản, chỉ tham gia dự án này. Mật khẩu mặc định `@test1234`, hash PBKDF2 riêng; không sửa tài khoản/mật khẩu cũ.
- Mỗi người nhận 8 case tại mỗi đợt 13/14/15: 5 OK, 2 NG, 1 P. Tổng 96 lượt test lại; giữ nguyên trạng thái hiện tại và người test đầu tiên. Giữ lịch sử cũ, thêm execution/audit, cập nhật người test mới nhất, phân công có lịch sử và chủ file.
- Sử dụng case mẫu đã có trước tháng 12; không ghi đè kết quả người dùng vừa thao tác. Giữ Bug liên kết hiện có; không tạo lỗi giả không liên quan. Ngày thực hiện 26/11–12/12/2026; thời điểm nhập lịch sử là thời điểm chạy migration. Dữ liệu giả lập được ghi rõ tại tài liệu demo.
- Transaction rollback nếu thiếu dữ liệu/đụng tên; Flyway chỉ nạp một lần, chỉ profile local. Không thay đổi trạng thái nghiệp vụ hoặc logic dashboard.

## Kiểm chứng

- 3 unit test migration PASS, compile PASS: 4 USER với mật khẩu đúng, 96 execution, không sửa trạng thái/first tester/mật khẩu cũ, bỏ qua database không có dự án, từ chối số đợt bất thường.
- Sao lưu trước khi chạy: `var/analysis-user-20261212/before-more-testers.sql` (~9,9 MB, loại dữ liệu phiên). MySQL client cảnh báo không có quyền đọc masking policies; dump ứng dụng trả exit 0. Chưa thử phục hồi backup.
- Không chạy kiểm thử ghi trên database đang dùng. Thử chuẩn bị schema cô lập bị từ chối quyền CREATE DATABASE; unit tests dùng mock. Nạp dữ liệu thật theo yêu cầu người dùng rồi kiểm tra chỉ đọc: Flyway 54 success; 96 result_version tăng 1, mọi trạng thái/first tester và số dòng giữ nguyên, không có thay đổi kết quả ngoài project 9.
- Đăng nhập cả 4 tài khoản mới thành công. API analytics mỗi người 24 case/6 case có Bug; lọc từng đợt trả 8 case/người. Chrome thực tế hiển thị đủ 4 thanh thành viên mới; không có alert. Screenshot `var/analysis-user-20261212/additional-testers-dashboard.png`.
- Coverage chưa đo. Skill: security-and-hardening, verification-before-completion. Chưa commit/push/deploy.
