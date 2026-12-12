# Lịch sử Status trong ô ID và kiểu nút trạng thái

Màu chữ theo phản hồi mới nhất: chữ cùng màu viền ở từng trạng thái, dùng `currentColor` cho viền và bỏ ngoại lệ chữ trắng của NA. Nền vẫn 48%, viền 4px, chữ opacity 1. Chrome xác nhận trên 10 nút đủ OK/NG/P/NA/Unexecuted; bằng chứng `status-text-border-verification.json`. `git diff --check` đạt.

Phản hồi mới nhất: giảm nền còn **48%**, giữ viền 4px và chữ opacity 1. Đã kiểm tra trên 10 nút trạng thái trong Chrome; bằng chứng `status-48-verification.json`. `git diff --check` đạt.

Cập nhật theo phản hồi tiếp theo: nền giảm còn **65%**, viền tăng **4px** và pha thêm 15% đen từ màu trạng thái để rõ hơn. Giữ chữ opacity 1 và kích thước nút. Chrome trên 10 nút trạng thái của file DEMO34 xác nhận nền .65, viền 4px, chữ không mờ; bằng chứng `status-65-verification.json`. Đây là chỉnh CSS, không đổi hành vi.

- DONE: chuyển lịch sử Status từ cột Status xuống mép dưới ô ID của từng testcase, hiển thị icon ba gạch. Tooltip và tên truy cập nêu rõ lịch sử/case; giữ khóa thao tác trong lúc lưu, dialog hiện có và trả focus về nút sau khi đóng.
- Các nút trạng thái giữ palette hiện hành, nền alpha 75% riêng bằng `color-mix`, opacity của nút/chữ là 1; viền 3px nguyên màu, bo 10px, chữ 16px đậm 700. Giữ kích thước nút 72px và logic đổi kết quả hiện có.
- Icon neo cách đáy ô khoảng 6px, dành khoảng trống để không đè ID; vùng bấm 32px desktop, 44px với thiết bị cảm ứng.
- Kiểm thử hành vi RED khi chưa có lịch sử ở ô ID; GREEN 19/19 qua TestingDocumentPage, StatusLayout và TestingReadOnly. Kiểm tra đúng row gọi lịch sử, không ghi kết quả, đóng và trả focus. Build Vite PASS; còn cảnh báo chunk lớn có sẵn.
- Chrome headless cục bộ bằng profile kiểm tra riêng: PM thật, file DEMO34; 1440/390px không tràn trang, lịch sử nằm trong ô ID cách đáy 6px và không đè chữ. Cả OK/NG/P/NA/Unexecuted có nền alpha .75, chữ opacity 1, viền/bo/cỡ chữ đúng. Mở lịch sử đúng case và trả focus đạt; không đổi Status trong dữ liệu thật. Ảnh/receipt trong `var/legacy-ticket-20261121/status-id-*` và `status-controls-final.png`.
- Skill: frontend-ui-engineering, browser-testing-with-devtools (fallback Chrome CDP cục bộ do không có MCP), tdd-workflow và verification-before-completion. Review tự thực hiện; giữ các thay đổi cỡ chữ đang có trong working tree.
- Không đo coverage mới, không chạy toàn bộ frontend suite. Không thay backend/database, commit hoặc push. Không còn việc trong phạm vi yêu cầu.
