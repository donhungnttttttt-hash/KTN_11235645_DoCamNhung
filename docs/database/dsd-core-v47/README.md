# DSD rút gọn — 35 bảng chính

Theo yêu cầu ngày 19/11/2026, bản này chọn 35 bảng chính từ DSD vật lý V47 để trình bày trong báo cáo. Giữ nguyên tên và toàn bộ 369 trường của các bảng được chọn; vẽ 101 khóa ngoại giữa chúng. Không đổi schema hoặc dữ liệu trong MySQL.

## File dùng cho báo cáo

- [Mã DBML — 35 bảng](TMS-DSD-35-bang-chinh.dbml): mở bằng VS Code, Ctrl+A → Ctrl+C, dán toàn bộ vào vùng code DBML của dbdiagram.io.
- [Word — Xác định 35 bảng chính](Xac-dinh-35-bang-chinh-TMS.docx): bốn cột Tên trường / Kiểu dữ liệu / Ràng buộc / Mô tả, nền tiêu đề xanh nhạt theo mẫu; đánh số từ Bảng 3.10 đến 3.44.
- [PDF xem nhanh](Xac-dinh-35-bang-chinh-TMS.pdf).
- [Nội dung Markdown](Xac-dinh-35-bang-chinh-TMS.md).

## Những bảng được giữ

| Nhóm | Các bảng |
|---|---|
| Tài khoản — 3 | identity_users, identity_roles, identity_profiles |
| Dự án và báo cáo — 7 | projects, project_memberships, project_audit, project_lifecycle_decisions, milestones, project_notes, project_management_reports |
| Đợt kiểm thử và test case — 12 | testing_features, feature_test_versions, feature_test_environments, import_batches, import_rows, test_suites, test_cases, test_case_revisions, test_document_owners, test_document_assignments, test_document_case_contexts, test_document_result_executions |
| Ticket — 11 | work_items, work_item_statuses, work_item_policy_versions, work_item_feature_context, work_item_feature_history, bug_details, qa_details, ticket_comment_attachments, ticket_milestones, ticket_notifications, ticket_responsibilities |
| Kho thiết bị — 2 | device_assets, device_allocations |

Các bảng này thể hiện luồng tài khoản → thành viên dự án → đợt kiểm thử → tài liệu/case → phân công/kết quả → Bug/QA, cùng thiết bị, báo cáo và lưu trữ dự án. Các bảng danh mục và liên kết cần thiết vẫn được giữ để bảo toàn ý nghĩa quan hệ.

## Giới hạn rút gọn

Không vẽ các bảng phiên đăng nhập, biên nhận chống thao tác lặp, migration, AI/Redmine, dashboard phụ và phần lớn bảng của mô hình execution/retest cũ. Đây là lựa chọn trình bày, không phải kết luận các bảng đó dư thừa hoặc có thể xóa.

Có **13 FK đi từ bảng được chọn sang bảng ngoài phạm vi**. Những FK này được ghi trong phần mô tả dưới từng bảng và `external-foreign-keys.json`, nhưng không tạo đường nối hoặc bảng đích giả trong DBML. Đặc biệt không đổi liên kết `bug_details.environment_id` sang `feature_test_environments` hoặc `bug_details.device_id` sang `device_assets`, vì đó là các danh mục khác nhau trong schema thực tế.

100% trường của 35 bảng được giữ nguyên; do đó bản này rút gọn số bảng, không phải mô hình khái niệm chỉ gồm ID và tên. CHECK và công thức cột sinh nằm trong ghi chú DBML để tương thích bộ đọc, được diễn giải đầy đủ trong tài liệu. View `ticket_workflow_metrics` không nằm trong phạm vi này.

## Kiểm chứng

- DBML parse đạt bằng `@dbml/core 12.1.0`: 35 bảng, 101 FK; không có tham chiếu đến bảng chưa khai báo.
- Đối chiếu tên trường, kiểu dữ liệu, NULL/NOT NULL, đầu mút/thứ tự khóa ngoại ghép và ON DELETE/ON UPDATE với metadata V47.
- Word có đúng 35 bảng mô tả, tổng 369 trường; đủ ghi chú 13 FK ngoài phạm vi.
- PDF được xuất bằng Microsoft Word. Chưa kiểm tra bố cục tự động trên tài khoản dbdiagram.io của người dùng.
- Không chạy migration, không sửa code ứng dụng hoặc database, không commit/push.

Bản đầy đủ 104 bảng được giữ tại [dsd-v47](../dsd-v47/README.md). Skill áp dụng: documentation-and-adrs, verification-before-completion.
