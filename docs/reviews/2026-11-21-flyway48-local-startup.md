# Xử lý trùng Flyway V47 và chạy backend local

## Kết quả

Backend chạy bằng `mvn spring-boot:run`, profile `local`, tại `127.0.0.1:8080`. HTTP `/actuator/health` và `/actuator/health/readiness` đều trả 200, trạng thái `UP` ngày 21/11/2026. Process Java lúc kiểm tra: 39028; launcher: 22108. Log tại `Backend/target/backend-v48.log`.

## Nguyên nhân và thay đổi

- Database local đã áp dụng `db.demo.V47__standard_pack_projects`, checksum `-1110954631`, success=1. Migration SQL QA mới từ commit `2f641f3` cũng dùng V47; profile local quét cả SQL và Java demo nên bị trùng phiên bản.
- Giữ nguyên migration Java V47, dữ liệu mẫu và lịch sử Flyway đã chạy. Đổi tên migration SQL chưa áp dụng trên máy này thành `V48__qa_to_separate_bug.sql`; giữ nguyên toàn bộ nội dung SQL (checksum `940830780`). Xóa riêng bản sao V47 SQL cũ trong thư mục build để tránh classpath còn tài nguyên lỗi thời.
- Thêm kiểm tra namespace phiên bản SQL/Java demo và nâng cấp trên schema MySQL test riêng. Không đổi cấu hình validate/clean/out-of-order; không dùng repair, baseline hoặc chỉnh tay lịch sử Flyway.

## Kiểm chứng

1. Regression trước sửa: `LocalFlywayMigrationVersionsTest` thất bại đúng vì V47 SQL và V47 Java trùng nhau.
2. Sau sửa: 9 test PASS, không skip — namespace migration 1, `TicketWorkflowTest` 7, `Demo47WorkbookTest` 1.
3. `NativeQaBugMigrationUpgradeTest`: 1 test PASS, không skip, trên schema riêng có guard tên `tms_demo47_test_*`, không dùng `tms`. V47 → V48 thành công; nguyên bản ghi lịch sử V47 và checksum 12 bảng nghiệp vụ; bảng liên kết QA/Bug và cột kết quả lệnh tồn tại; validate sau nâng cấp đạt; migrate lần hai thực thi 0 migration.
4. Sao lưu database đang dùng trước nâng cấp: `var/demo47/backup-pre-flyway48-20261121.sql`, 9.152.420 byte, ignored. Không xuất bản dữ liệu hoặc credential.
5. Khởi động backend thực tế: validate 48 migration và áp dụng đúng 1 migration V48 thành công. V47 vẫn success=1, checksum giữ nguyên; V48 success=1.
6. So sánh CHECKSUM TABLE trước/sau: 12/12 bảng không thay đổi — identity_users, projects, project_memberships, import_batches, import_rows, test_cases, test_case_revisions, work_items, work_item_feature_context, project_management_reports, device_assets, device_allocations. Tổng còn 126 tài khoản, 12 dự án (5 dự án DEMO47), 2.740 dòng case và 262 Ticket.
7. Health/readiness HTTP 200 UP. Không tạo hoặc chuyển Ticket thật để kiểm chứng.

Bằng chứng ignored: `Backend/target/flyway-version-before.log`, `flyway-version-after.log`, `flyway48-isolated.log`, Surefire XML; `var/demo47/checksums-pre-v48.tsv`, `v48-runtime-verification.json`.

## Giới hạn và đồng bộ máy khác

- Phương án đã kiểm chứng cho database chứa V47 Java dữ liệu mẫu. Báo cáo QA từ remote từng ghi nhận V47 SQL QA trên môi trường khác; không coi hai lịch sử đó tương đương. Trước khi đưa thay đổi này sang máy đã chạy V47 SQL, phải kiểm tra lịch sử thực tế và chọn cách chuyển tiếp riêng, không tự chạy repair hoặc ghi đè lịch sử. Chưa thao tác lên máy khác, chưa commit/push.
- Test không chạy toàn bộ suite; chưa đo coverage mới. Chưa kiểm lại giao diện QA/Bug trong trình duyệt trong tác vụ này.
- MySQL 26.7 có cảnh báo phiên bản mới hơn phạm vi hỗ trợ được Flyway công bố trong log; nâng cấp, validate và kiểm tra runtime nêu trên đều đạt trên môi trường hiện tại.
- Các đề xuất độ dài trường trong báo cáo DSD vẫn chỉ là tài liệu, không áp dụng vào schema.

Skill: systematic-debugging (tái hiện và xác định lịch sử áp dụng), git-workflow-and-versioning (giữ nhánh/công việc local), verification-before-completion (test và HTTP/database evidence).
