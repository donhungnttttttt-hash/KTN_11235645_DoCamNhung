# Thao tác file và phân công case — 12/12/2026

Đã đưa Xuất Excel và Tải file gốc ra từng dòng danh sách file, bỏ hai nút trong chi tiết. Bộ lọc kết quả được đặt trực tiếp dưới tiêu đề cột Trạng thái, dùng menu portal để không bị vùng cuộn bảng che. Tải bản gốc chỉ hiện khi file có workbook nguồn; lỗi tải hiện ngay tại dòng file và cho phép thử lại.

Nguyên nhân lỗi “Chưa phân công”: API danh sách chỉ trả người phụ trách từ `test_document_owners`; người nhận case nằm trong `test_document_assignments`. Tái hiện trên project 9, feature 15, document 33: không có owner file nhưng Nguyễn Minh Anh đang nhận 38 case, thứ tự 3–40. API bổ sung caseAssignees từ phân công hiện tại, phạm vi project/document, xử lý cả user identity và membership; UI gộp người phụ trách và người nhận case theo định danh, không gộp người khác nhau trùng tên. Không tự ghi owner khi người dùng nhận case.

Popup hiển thị người nhận cùng phạm vi case phía trên ô nhập, gộp số liên tiếp thành khoảng. Ô trống mặc định, lưu thành công báo “Phân công thành công.”, cập nhật danh sách/version, làm sạch ô và giữ popup để nhập tiếp. Nhận lượt tiếp theo cộng thêm vào các case của chính người đăng nhập. Không thay quyền hay semantics API self-assignment; expectedVersion vẫn ngăn ghi đè dữ liệu mới. Lỗi mạng giữ nội dung và requestKey để retry; conflict cho tải lại phân công và version, giữ nội dung nhập. Nhả case chuyển thành nút riêng có xác nhận, tránh ô trống sau lưu làm mất phân công.

Kiểm chứng:

- RED: test backend tái hiện thiếu caseAssignees dù có người nhận; test frontend tái hiện tên bị hiện “Chưa phân công”; các test popup và bộ lọc tái hiện thiếu hành vi mới.
- 97 frontend tests PASS trong 17 file của features/testing; gồm nhận nhiều lượt, giữ phạm vi cũ, thông báo/xóa ô, compact range theo thứ tự khác rowId, conflict/retry, nhả có xác nhận, người trùng tên, filter và download/error/retry.
- 9 backend tests PASS: FeatureDocumentAssigneesTest, FeatureDocumentOrderTest và AssignmentPlanTest. Không thay code ghi phân công, không thêm migration.
- Frontend build PASS, còn cảnh báo chunk trên 500 kB có từ trước. Diff whitespace check PASS.
- Backend local khởi động lại; đọc API thật document33 thấy Nguyễn Minh Anh trong caseAssignees, 38 case vẫn được phân công. Chrome xác nhận tên trong danh sách, hai workbook tải được, lọc OK chỉ còn một dòng rồi Tất cả trả lại trang 20 dòng; bộ lọc ở cột Trạng thái, không còn nút tải trong chi tiết.
- Chrome dùng phản hồi ghi được chặn và mô phỏng riêng trong trình duyệt để kiểm tra hai lượt nhận thêm: 3–40 → 3–42 → 3–43; requestKey đổi, expectedVersion tăng, popup vẫn mở, thông báo thành công, input trống. Không gửi các lệnh thử này vào database đang dùng. Desktop1440/tablet768/mobile390 không tràn trang/modal; đã xem screenshot desktop và mobile, không có lỗi JavaScript.
- Checksum trước/sau của import_rows, test_document_assignments, test_document_assignment_changes, test_document_owners, test_document_result_executions không đổi. Không chạy test ghi/xóa lên database đang dùng.

Tiếp tục áp dụng systematic-debugging, tdd-workflow, frontend-ui-engineering, browser-testing-with-devtools và verification-before-completion. DevTools MCP không có sẵn nên dùng Chrome qua Playwright local. Coverage chưa đo; không chạy integration test MySQL riêng vì hạn chế CREATE DATABASE đã ghi trước đó. Bằng chứng local: `var/analysis-user-20261212/check-assignment-workflow.cjs`, `inspect-file-assignment.cjs`, `assignment-data-check.cjs`, `assignment-{files,status-filter,summary,success}-*.png`. Backend không chạy Flyway khi khởi động lại lần này. Chưa commit/push/merge/deploy. Không còn việc bắt buộc.
