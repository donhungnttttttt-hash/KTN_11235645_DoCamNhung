# USER xem Tổng hợp & Phân tích — 12/12/2026

## Phạm vi và kết quả

Theo yêu cầu người dùng, mở quyền đọc cho USER có membership USER đang hoạt động trong dự án. Sidebar, AppRouter và ManagementAnalysisPage cùng cho phép truy cập. USER xem số liệu, lọc Đợt kiểm thử, mở/tải báo cáo nội bộ đã lưu; không có nút tạo/sửa, AI hoặc công bố. PM/ADMIN giữ quyền hiện hành. Dự án lưu trữ vẫn chỉ đọc.

ManagementReportService kiểm `requireMembership` cho các lượt đọc USER. Các lệnh ghi vẫn qua `lockWritableProject`; không mở rộng `requireReportingAccess` dùng chung với dashboard khách. Endpoint legacy giữ quyền cũ. GUEST, AI và dữ liệu nghiệp vụ không đổi; không tạo migration, không đổi mật khẩu.

## Kiểm chứng

- RED: test USER xem số liệu thất bại vì thông báo không có quyền; test tuyến `/analysis` thất bại tương tự. Hai test backend mới thất bại trước khi bổ sung kiểm tra membership cho lượt đọc USER.
- PASS: `npm test -- --run src/app/features/reports src/app/components/Sidebar.analysis.test.jsx src/app/routes`: 19 file, 185 test. Bao gồm USER chỉ đọc, menu, route, lọc đợt, báo cáo đã lưu; hồi quy PM/ADMIN, draft và GUEST/role cũ bị chặn.
- PASS: `npm run build`. Còn cảnh báo bundle lớn hơn 500 kB.
- PASS: `Backend/mvnw.cmd -q -Dtest=ManagementReportServiceTest,CentralMembershipTest test`: 12 test, không skip. Backend biên dịch thành công. Kiểm đọc theo membership, sai dự án, chặn preview/publish và hồi quy membership.
- PASS: Chrome headless thật với Playwright, đăng nhập `syp.demo47.tester01`, dự án `TMS-DEMO47-02`: summary 200, tổng 706 case; danh sách 200, mở một báo cáo đã lưu và download 200; dự án không tồn tại/ngoài phạm vi trả 404. Không thấy nút quản lý, không có pageerror. Ảnh desktop 1440px/mobile 390px và script tại `var/analysis-user-20261212/`.
- PASS: `git diff --check`; tự review thay đổi quyền FE/API, giữ quyền legacy/dashboard khách. Không phải review độc lập.

## Runtime và giới hạn

Backend local đã khởi động lại trên cổng 8080 bằng profile local và cấu hình MySQL hiện có. Lần khởi động này tắt Flyway để không áp dụng migration khác đang có trong working tree; không sửa cấu hình dự án. Lần thử chạy trực tiếp Java thất bại do Maven xóa argfile khi tiến trình cũ dừng; đã khôi phục bằng Maven spring-boot:run và kiểm chứng HTTP/browser thành công. Log tại thư mục bằng chứng trên.

Không chạy integration test có ghi/xóa lên database sử dụng; kiểm chứng live chỉ đọc báo cáo và đăng nhập. Không chạy toàn bộ backend integration suite. Coverage **NOT_MEASURED**. Skill áp dụng: brainstorming (phạm vi thay đổi nhỏ theo yêu cầu đã cho phép), git-workflow-and-versioning, tdd-workflow, security-and-hardening, browser-testing-with-devtools (không có MCP, dùng Chrome/Playwright thay thế), verification-before-completion. Giữ nhánh `system-design`; không commit/push/merge/deploy.
