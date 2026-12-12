# Hiển thị người phụ trách hiện tại của Ticket — 22/11/2026

DONE trên nhánh `system-design`, theo phản hồi người dùng không nhận ra ai đang được giao phiếu.

- Đọc API thật `GET /api/v1/projects/6/issues/5`: `TMS-DEMO34-MOBILE-5` được giao cho `DEMO34 · DEV · dev01` (membership 198, version 4); người tạo là `DEMO34 · TESTER · tester01`.
- Hiển thị **Người phụ trách** cạnh mã/trạng thái ở đầu phiếu, kể cả người xem chỉ có quyền đọc; chưa được giao thì hiện **Chưa phân công**. Ghi nhãn **Người tạo** cạnh tác giả để phân biệt hai vai trò.
- Lựa chọn mặc định trong form hiện `Giữ nguyên: <người hiện tại>`. Vẫn dùng giá trị rỗng: gửi bình luận không tự ghi lại phân công. Tên ở đầu phiếu phản ánh dữ liệu server, không thay bằng người đang chọn trong bản nháp. Giữ luồng xác nhận phân công và chuyển QA thành Bug hiện có.
- Dùng `item.assignee` từ API sẵn có; không cần tải danh sách người nhận để hiển thị, không đổi API/database. CSS gọn, xuống dòng theo chiều rộng; giữ các chỉnh sửa có sẵn trong working tree.

## Kiểm chứng

- RED: ba kiểm thử mới thất bại đúng vì thiếu thông tin phân công hiện tại và tên trong lựa chọn giữ nguyên (`var/ticket-assignee-red.log`).
- GREEN: `npm.cmd test -- src/app/features/work-items/FeatureIssueDetail.test.jsx src/app/features/work-items/TicketWorkflow.test.jsx`: **50 PASS**. Bao gồm quyền chỉ đọc, chưa phân công, bình luận không đổi người nhận, bản nháp chưa làm đổi tên và phản hồi server sau xác nhận phân công.
- `npm.cmd run build`: PASS, còn cảnh báo bundle lớn có sẵn. `git diff --check` với các file của thay đổi này: PASS.
- Chrome thật qua CDP, PM DEMO34, Ticket 5 ở 1440/930/390/320px: hiển thị đúng người phụ trách và người tạo; không tràn ngang. Mở form và menu người nhận bằng chuột: lựa chọn giữ nguyên có tên đúng, giá trị vẫn rỗng, nút Đăng vô hiệu khi chưa có thay đổi; menu nằm trong màn hình. Đã xem ảnh desktop/mobile.
- Đối chiếu API trước/sau: membership 198 và version 4 giữ nguyên; không lưu dữ liệu thử. Bằng chứng riêng: `var/legacy-ticket-20261121/ticket-assignee-browser.json`, `ticket-assignee-{1440,390}.png`; log test/build tại `var/ticket-assignee-{tests,build}.log`.
- Coverage NOT_MEASURED; không chạy toàn bộ suite/backend vì chỉ thay hiển thị frontend và dùng contract sẵn có.

Skill: frontend-ui-engineering, tdd-workflow, browser-testing-with-devtools (CDP fallback do không có MCP trình duyệt), verification-before-completion. Không migration, restart backend, commit/push/merge/deploy. Không còn việc trong phạm vi.
