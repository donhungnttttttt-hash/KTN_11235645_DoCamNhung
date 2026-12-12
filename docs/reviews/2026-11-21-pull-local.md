# Cập nhật code trên máy local — 21/11/2026

**Cập nhật sau pull:** người dùng đã yêu cầu xử lý và chạy backend. Trùng V47 được giải quyết trên máy này bằng V48 cho SQL QA; backend đang chạy và health UP. Xem [kết quả và giới hạn đồng bộ máy khác](2026-11-21-flyway48-local-startup.md). Phần dưới ghi lại trạng thái tại thời điểm vừa pull.

- Yêu cầu: pull code; giữ nguyên nhánh và công việc chưa commit.
- Skill: git-workflow-and-versioning.
- Nhánh: `system-design`, cập nhật fast-forward từ `45c052b` lên `2f641f3`.
- Remote bổ sung luồng tạo Bug riêng từ QA và các hộp thoại xác nhận thống nhất.
- Đã ghép conflict `docs/planning/STATUS.json`: giữ toàn bộ mục DSD/dữ liệu mẫu local và các mục QA/hộp thoại remote; ngày cập nhật dùng 21/11/2026.
- Kiểm tra: HEAD và origin/system-design không chênh commit (`0 0`); không còn đường dẫn unmerged; JSON đọc được; `git diff --check` không báo lỗi.
- Giữ các báo cáo DSD, code dữ liệu mẫu và thay đổi local chưa commit. Không commit/push hoặc khởi động ứng dụng; không chạy migration/test tác động database.

## Điểm chặn khởi động backend local

Có hai migration cùng version 47: `Backend/src/main/java/db/demo/V47__standard_pack_projects.java` (dữ liệu mẫu local) và `Backend/src/main/resources/db/migration/V47__qa_to_separate_bug.sql` (code mới từ remote). Profile local quét cả hai vị trí tại `Backend/src/main/resources/application-local.yml:10`.

Đây là xung đột số phiên bản Flyway, không phải conflict Git. Chưa đổi số migration hoặc sửa lịch sử database vì tác vụ hiện tại chỉ cập nhật code; cần đối chiếu lịch sử migration của các máy trước khi chọn phương án thống nhất. Chưa chạy backend để kiểm chứng lỗi runtime trong lần pull này.
