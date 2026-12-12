# DSD — 26 bảng cốt lõi

Bản rút gọn theo yêu cầu tiếp theo ngày 19/11/2026: **26 bảng, 304 trường, 82 quan hệ FK trong sơ đồ**. Các trường giữ đúng schema V47; không đổi database.

## File bàn giao

- [Code DBML](TMS-DSD-26-bang-chinh.dbml): mở file, sao chép toàn bộ rồi dán vào vùng code DBML của dbdiagram.io.
- [Word — Xác định 26 bảng chính](Xac-dinh-26-bang-chinh-TMS.docx): đúng bốn cột trong mẫu; chú thích từ Bảng 3.10 đến 3.35.
- [PDF — 26 trang](Xac-dinh-26-bang-chinh-TMS.pdf).
- [Bản Markdown](Xac-dinh-26-bang-chinh-TMS.md).

## Các bảng được chọn

| Nhóm | Số bảng | Các bảng |
|---|---:|---|
| Tài khoản và vai trò | 2 | identity_users, identity_roles |
| Dự án, thành viên, mốc và báo cáo | 4 | projects, project_memberships, milestones, project_management_reports |
| Đợt kiểm thử, test case và kết quả | 10 | testing_features, feature_test_versions, feature_test_environments, import_batches, import_rows, test_cases, test_case_revisions, test_document_assignments, test_document_case_contexts, test_document_result_executions |
| Ticket Bug/QA | 8 | work_items, work_item_statuses, work_item_feature_context, work_item_feature_history, bug_details, qa_details, ticket_comment_attachments, ticket_milestones |
| Kho và bàn giao thiết bị | 2 | device_assets, device_allocations |

Giữ các bảng này để thể hiện luồng người dùng tham gia dự án, tổ chức đợt kiểm thử, nhập tài liệu và test case, phân công và ghi kết quả, theo dõi Bug/QA, báo cáo và bàn giao thiết bị.

So với bản 35 bảng, lược khỏi hình chín bảng: `identity_profiles`, `project_lifecycle_decisions`, `project_notes`, `project_audit`, `test_suites`, `test_document_owners`, `work_item_policy_versions`, `ticket_notifications`, `ticket_responsibilities`. Đây là các phần hồ sơ, lịch sử/quản trị, phân nhóm hoặc hỗ trợ có thể giải thích ngoài sơ đồ tổng quan. Không khẳng định chúng không cần thiết trong implementation. Ví dụ `projects.archived_at` vẫn thể hiện trạng thái lưu trữ, còn lịch sử quyết định lưu trữ không trình bày trong bản này.

## Quan hệ ngoài phạm vi

Còn 16 FK từ các bảng được chọn tới bảng ngoài sơ đồ. Tài liệu ghi rõ từng FK, và `external-foreign-keys.json` giữ danh sách đối chiếu. Không vẽ bảng giả, không bỏ trường thật, không đổi đích FK để ép sơ đồ khép kín. Ví dụ `test_cases.suite_id` vẫn tham chiếu `test_suites`; `test_document_result_executions.audit_id` vẫn tham chiếu `project_audit`, dù hai bảng đích không xuất hiện trên hình rút gọn.

CHECK/công thức cột sinh được ghi trong note DBML và trong bảng mô tả. Không dùng DBML thay migration Flyway. Bản 35 và 104 bảng vẫn được giữ tại [dsd-core-v47](../dsd-core-v47/README.md) và [dsd-v47](../dsd-v47/README.md).

## Kiểm chứng

Đã parse bằng `@dbml/core 12.1.0` và đối chiếu tên bảng/trường, kiểu dữ liệu, NULL/NOT NULL, đầu mút/thứ tự FK ghép và ON DELETE/ON UPDATE với metadata V47. Word có đúng 26 bảng mô tả và 304 trường; PDF xuất bằng Microsoft Word có đủ tên 26 bảng. Chưa kiểm tra bố cục tự động trên website dbdiagram.io. Không chạy migration, không thay đổi dữ liệu, không commit/push. Skill dùng: documentation-and-adrs, verification-before-completion.
