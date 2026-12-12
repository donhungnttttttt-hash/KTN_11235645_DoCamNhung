# Thu gọn chiều dọc Chi tiết Ticket — 22/11/2026

DONE trên nhánh `system-design`, theo ảnh và yêu cầu giảm khoảng trống theo chiều dọc của người dùng.

- Thu gọn khung tiêu đề dialog và padding các lớp bao quanh nội dung. Quy tắc khung chỉ áp dụng cho dialog chứa `FeatureIssueDetail`.
- Đưa nút Chỉnh sửa lên hàng mã/trạng thái trên desktop; tiêu đề nằm bên dưới và dùng thang chữ của hệ thống. Mobile giữ nút ở hàng riêng để không ép chữ hoặc giảm vùng bấm.
- Người tạo/ngày tạo nằm cùng hàng khi đủ chỗ, avatar 32px. Khoảng cách khối nội dung giảm từ 26–34px còn 12px; đường phân cách và tiêu đề phần được thu gọn. Cỡ chữ nội dung 14,5px được giữ, line-height từ 1,85 còn 1,6.
- Dòng Ghi chú bổ sung có padding 8px/min-height 44px thay cho 16px/65px. Cân lại vị trí sticky của khung bình luận theo padding mới. Không ẩn nội dung, không đổi API hay dữ liệu.
- Hai file ứng dụng thay đổi: `Frontend/src/app/features/work-items/workspace-presentation.css`, `Frontend/src/app/features/work-items/work-item-modal.css`. Giữ các thay đổi có sẵn trong working tree.

## Kiểm chứng

Chrome thực, PM DEMO34, Ticket `TMS-DEMO34-MOBILE-6`, viewport cao 1000px. Đo trước và sau với cùng nội dung:

| Rộng màn hình | Chiều cao vùng cuộn trước → sau | Vị trí Y của Kết quả mong đợi trước → sau |
| --- | --- | --- |
| 1440 | 1844 → 1314 px | 706 → 484 px |
| 1024 | 1937 → 1438 px | 733 → 535 px |
| 930 | 2023 → 1457 px | 769 → 535 px |
| 768 | 2548 → 1607 px | 831 → 535 px |
| 390 | 2484 → 1867 px | 839 → 633 px |
| 320 | 2799 → 2152 px | 1005 → 758 px |

- Không tràn ngang ở cả sáu kích thước; so sánh nội dung text và cỡ chữ trước/sau không thay đổi. Đã xem ảnh desktop/mobile.
- Chuột thật qua CDP: mở chỉnh sửa, autofocus tiêu đề, hủy sửa tại 1440/390px; không lưu dữ liệu thử. Thu nhỏ dialog về 1040px và phóng lại không tràn; Tab giữ focus trong dialog.
- 25 test `FeatureIssueDetail.test.jsx` + 2 test `modal-expand.test.jsx` PASS. Vite build PASS; cảnh báo bundle lớn có sẵn. `git diff --check` PASS.
- Đây là thay đổi CSS có thể hoàn tác; không thêm test chỉ để lặp lại khai báo CSS. Dùng số đo browser trước/sau và regression hành vi hiện có. Coverage NOT_MEASURED, không chạy toàn bộ suite/backend.
- Bằng chứng riêng: `var/legacy-ticket-20261121/ticket-density-{before,after}.json`, ảnh `ticket-density-{before,after}-{1440,390}.png`, `ticket-density-actions.json`. Log tại `var/ticket-density-tests.log`, `var/ticket-density-modal-tests.log`, `var/ticket-density-build.log`.

Skill: frontend-ui-engineering (spacing, typography, responsive), browser-testing-with-devtools (Chrome CDP fallback do MCP không có), verification-before-completion (test/build/số đo thực). Tự review phạm vi CSS và các điều khiển tương tác. Không có migration, restart backend, commit/push/merge/deploy. Không còn việc trong phạm vi yêu cầu.
