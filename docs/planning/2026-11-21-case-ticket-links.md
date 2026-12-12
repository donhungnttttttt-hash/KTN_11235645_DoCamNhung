# Sửa ô trống và liên kết nhiều Ticket cho testcase

Yêu cầu đã chốt: nội dung trống được sửa theo quyền quản lý file hiện tại; Ticket nằm dưới Status; một case liên kết được nhiều Ticket cùng dự án. Badge chỉ đếm Ticket chưa xác nhận kết thúc, bao gồm `CLOSED/PROCESSED` còn chờ kiểm tra lại. Ticket kết thúc vẫn được tra cứu.

Thiết kế: bổ sung cột nội dung còn thiếu vào projection tài liệu với chỉ số ổn định, dùng cơ chế sửa ô và lịch sử hiện có. Bảng liên kết bổ sung giữ nguyên nguồn gốc Ticket; view hợp nhất nguồn gốc và liên kết để đọc không trùng. Thao tác chọn Ticket chỉ thêm liên kết, idempotent, không ghi đè lựa chọn đồng thời. Mọi ID kiểm tra trong dự án và file đang hoạt động.

- [x] Tái hiện và sửa ô trống; giữ lịch sử, kiểm tra phiên bản và xuất Excel.
- [x] Migration V52, API danh sách/liên kết và số đếm theo workflow hiện hành; kiểm thử MySQL riêng, rollback dữ liệu thử.
- [x] Chuyển nút xuống Status, badge góc phải, hộp chọn nhiều Ticket có tìm kiếm/phân trang và tạo mới.
- [x] Kiểm tra frontend/backend, giao diện trình duyệt; cập nhật DB cục bộ có sao lưu và báo cáo bằng chứng.

Bằng chứng và giới hạn: `docs/reviews/2026-11-21-case-ticket-links.md`.

Skill: brainstorming, writing-plans, tdd-workflow, frontend-ui-engineering, security-and-hardening, verification-before-completion, browser-testing-with-devtools. Thực hiện trong phiên hiện tại trên system-design; không commit/push. Không chạy kiểm thử ghi dữ liệu vào DB đang dùng.
