# Người phụ trách và avatar trong Ghi chú bổ sung — 22/11/2026

DONE trên nhánh `system-design`, theo ảnh xác nhận vị trí mới nhất của người dùng.

- Theo ảnh chỉ vị trí cuối cùng, đặt **Người phụ trách** vào ô bên phải, **cùng hàng File test case** trong **Ghi chú bổ sung**. Bỏ dòng phân công riêng phía trên. Avatar tròn 28px nằm cạnh tên; giữ cách hiển thị người tạo riêng và lựa chọn giữ nguyên phân công đã sửa trước đó.
- Có ảnh hồ sơ thì tải ảnh thật của người đang được giao phiếu. Chưa có ảnh/tải lỗi thì dùng chữ viết tắt; chưa phân công thì hiện rõ trạng thái, không gắn ảnh giả. Đổi người hoặc version ảnh tạo lại avatar để không giữ trạng thái lỗi từ người trước.
- Bổ sung `assigneeAvatarUrl` vào dữ liệu Ticket và endpoint PNG theo dự án/Ticket/membership. Cùng quyền đọc Ticket, không mở hồ sơ liên hệ của người khác. Ảnh có private/no-store/nosniff; URL người nhận cũ bị từ chối khi đã đổi phân công. Không cần migration.
- Contract: `docs/api/ticket-workflow.md`, `docs/api/ticket-workflow.yaml`. Giữ các chỉnh sửa sẵn có trong working tree.

## Kiểm chứng

- Điều chỉnh vị trí cuối cùng: 29 test `FeatureIssueDetail` và Vite build PASS. Chrome 1440/930px đo cùng tọa độ Y cho File test case và Người phụ trách, phân công ở cột phải; 390/320px xếp ngay sau File test case theo bố cục một cột, không tràn ngang. Chỉ một dòng người phụ trách; avatar vẫn 28px. Đã xem ảnh desktop. Bằng chứng: `var/legacy-ticket-20261121/ticket-assignee-file-row.json`, `ticket-assignee-file-row-{1440,390}.png`, log `var/ticket-assignee-file-row-{tests,build}.log`. Chỉ sửa bố cục frontend; không đổi backend/database hay bổ sung test lặp lại khai báo giao diện.
- RED frontend: thiếu avatar; RED vị trí: thông tin còn nằm ở đầu phiếu thay vì Ghi chú bổ sung. Sau sửa, **51 frontend tests PASS** (`FeatureIssueDetail`, `TicketWorkflow`), gồm fallback khi ảnh lỗi, tên/ảnh sau cập nhật, chỉ đọc và chưa phân công.
- RED backend: chưa có trường URL ảnh (hai assertion thất bại và một lỗi vì thiếu trường). Sau sửa, **14 backend tests PASS**, không skip (`TicketAssigneeAvatarNativeTest`, `FeatureIssueServiceTest`, `NativeCaseTicketLinksTest`). Kiểm tra byte PNG/headers, thiếu ảnh, thay người, chưa đăng nhập, người ngoài dự án, Guest, dự án sai và Ticket đã xóa mềm.
- Native test chỉ chạy trên schema `tms_demo47_test_*` riêng, các thay đổi rollback; dùng cấu hình riêng `var/demo47/tests.properties`. Runner cũ không dùng được do thiếu cấu hình MySQL client; đã dùng Maven wrapper với cấu hình test riêng thay thế, không sửa cấu hình ứng dụng.
- Vite build và Maven package PASS. Còn cảnh báo bundle lớn có sẵn. `git diff --check` PASS. Coverage NOT_MEASURED; không chạy toàn bộ suite.
- Khởi động lại backend cục bộ bằng artifact đã kiểm tra, PID 39368, Flyway xác nhận 52 migrations; không migration mới, không ERROR trong log kiểm tra.
- Chrome thật, Ticket `TMS-DEMO34-MOBILE-5`, 1440/930/390/320px: avatar 28×28 cạnh tên đúng trong Ghi chú bổ sung, không tràn ngang. Đã xem ảnh desktop/mobile. Tài khoản `DEMO34 · DEV · dev01` hiện chưa có ảnh nên dùng avatar chữ viết tắt.
- Kiểm tra ảnh tải thành công bằng fixture chỉ đọc trong trình duyệt (ảnh PNG 64px, hiển thị 28px, object-fit cover); đã gỡ fixture và trở về dữ liệu thật. Endpoint đọc ảnh thật đã được kiểm chứng bằng test MySQL riêng. Không tải ảnh thử lên tài khoản thật; Ticket vẫn membership 198/version 4 trước và sau kiểm tra.
- Bằng chứng riêng: `var/ticket-avatar-{red,location-red,location-green,native-red,native-green,build,package}.log`, `var/legacy-ticket-20261121/ticket-avatar-browser.json`, `ticket-avatar-notes-{1440,390}.png`.

Skill: frontend-ui-engineering, tdd-workflow, api-and-interface-design, security-and-hardening, browser-testing-with-devtools (CDP fallback), verification-before-completion. Tự review phân quyền, dữ liệu và responsive. Không commit/push/merge/deploy. Không còn việc trong phạm vi yêu cầu.
