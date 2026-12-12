# Đổi mã toàn bộ dự án — 12/12/2026

Yêu cầu: bỏ mã Demo trong dữ liệu đang hiển thị, dùng hệ S+, SPP, S+ Classic. Đã cập nhật cả 12 dự án local cùng các nhãn liên quan, không chỉ đổi chữ ở dropdown. [Bảng mã hiện tại và phạm vi](../database/project-product-codes.md).

V58 đổi mã/tên dự án và nhãn đang sử dụng, kiểm tra trùng mã trước khi ghi, tăng version phù hợp và ghi audit đổi dự án. V59 sửa các từ Demo đứng trước dấu câu trong mô tả, giữ nguyên định danh đăng nhập/email. V60 hoàn thiện 24 ghi chú thiết bị của bộ dữ liệu local. Mỗi lần bổ sung đều là migration tiếp nối, không sửa migration đã áp dụng. Form tạo dự án và validation backend hỗ trợ dấu `+` và khoảng trắng đơn, giới hạn 2–32 ký tự; tài liệu OpenAPI được đồng bộ.

Đã dùng frontend-ui-engineering, tdd-workflow, security-and-hardening, systematic-debugging, browser-testing-with-devtools và verification-before-completion. Chrome DevTools MCP không có sẵn nên dùng Chrome thật qua Playwright local.

Kiểm chứng:

- RED: mã `S+` bị validation cũ từ chối; bộ kiểm tra dấu câu tái hiện `DEMO.` còn nguyên trước sửa.
- 23 frontend tests PASS: project-form-recovery, admin-management và CreateProjectDialog.review. Build frontend PASS; còn cảnh báo chunk lớn có từ trước.
- 12 backend tests PASS: ProjectProductCodesTest (4), ProjectCodeValidationTest (1), ProjectLabelPunctuationTest (1), AdminProjectServiceTest (6). Có kiểm tra mã mới, ký tự không hợp lệ, mapping 12 dự án, alias ảnh công trình, collision trước ghi và database không thuộc bộ dữ liệu.
- Native MySQL: Flyway V58, V59, V60 success. Trước cập nhật đã sao lưu bằng mysqldump, exit 0, 12.364.137 bytes; chưa thử phục hồi. Backup và baseline nằm trong thư mục local bị git ignore.
- Script đọc database xác nhận 12 mã/tên mới; không còn Demo trong các trường hiện tại đã liệt kê của 22 bảng liên quan, tên hiển thị thành viên và nhãn thiết bị. Các trường lịch sử và định danh đăng nhập được giữ để truy vết.
- Đối chiếu checksum trước/sau: import_rows, test_document_result_executions, test_document_assignments, test_document_case_contexts, test_cases, test_case_revisions, project_memberships, device_allocations, project_counters và hai bảng lịch sử work item không đổi. ID/username/password hash/role/enabled, cờ archive, liên kết/trạng thái/người được giao ticket, số ticket/đợt kiểm thử cũng khớp. Model thiết bị chỉ đổi nhãn Demo đã xác định.
- Chrome desktop 1440 và mobile 390: năm dự án của tester01 hiện mã S+ mới; chuyển dự án và reload giữ lựa chọn; API analytics thành công, biểu đồ thời gian vẫn có hai đường OK/NG. Không lỗi JavaScript hay tràn ngang. Đã xem screenshot desktop.

Bằng chứng local: `var/analysis-user-20261212/verify-product-codes.cjs`, `check-product-codes.cjs`, `product-project-selector-{1440,390}.png`, log backend và bản sao lưu `before-product-codes.sql`. Không đưa nội dung baseline chứa hash tài khoản vào báo cáo.

Coverage chưa đo. Không chạy bộ test migration trong database riêng vì tài khoản native trước đó đã bị từ chối quyền CREATE DATABASE; không chạy test ghi/xóa trên database đang dùng. Việc ghi vào database đang dùng chỉ gồm migration dữ liệu người dùng yêu cầu; kiểm chứng còn lại là đọc. Không commit/push/merge/deploy. Không còn việc bắt buộc.
