# Tăng cỡ chữ hệ thống — 21/11/2026

## Mức chốt sau phản hồi người dùng

Thay thế mức tăng ban đầu bên dưới bằng **nội dung 14,5px; bảng 13,5px; nút chuẩn 14px; chú thích 13px**. Tiêu đề mục chung 16,5px, tiêu đề trang chung 20px, thương hiệu 22px và số liệu lớn 26px. Bảng tài liệu có thanh chỉnh cỡ chữ khởi tạo 14px. Các biến dùng `rem` với root mặc định 16px; menu 224px và các control đã chỉnh để vừa chữ được giữ lại.

Đồng bộ những nút/tab và bảng Admin trước đó kế thừa cỡ nội dung về `--text-control`/`--text-table`. Ngoại lệ sẵn có: ô nhập trên màn hình nhỏ vẫn 16px để tránh trình duyệt di động tự phóng khi nhập; các avatar/ký hiệu và tiêu đề riêng giữ phân cấp riêng.

Kiểm tra lại: **1.464/1.464 test, 165/165 file đạt; build và diff check đạt**. Chrome đo 15 tổ hợp trang/kích thước xác nhận body 14,5px, bảng 13,5px, nút chuẩn 14px, chú thích trạng thái 13px, tiêu đề tổng quan 20px; không phát hiện tràn ngang toàn trang hoặc control bị cắt theo phép đo. Chi tiết Ticket, khung cập nhật và bảng test case được kiểm thêm ở 1440/390px. Đã xem ảnh tổng quan cuối. Bằng chứng mới: `var/workspace-ui-browser/typography-balanced-20261121/` (ignored), gồm `matrix.json`, `details.json`, `frontend-tests.log`, `build.log` và ảnh PNG. Các giới hạn coverage/Khách bên dưới vẫn áp dụng.

## Lần tăng ban đầu, trước khi chốt lại cỡ chữ

Theo yêu cầu người dùng, tăng cỡ chữ trên các giao diện hiện có. Là thay đổi trình bày, không thay nghiệp vụ hoặc schema.

## Thay đổi

- Thang chữ chung trong `Frontend/src/app/styles/global.css`: chú thích 12 → 14px; bảng/nút 12 → 15px; nội dung 13 → 16px; tiêu đề mục 15 → 18px; tiêu đề trang 18 → 22px; thương hiệu 20 → 24px; số liệu lớn 24 → 28px. Các giá trị dùng `rem`, quy đổi với root mặc định 16px.
- Đưa các khai báo chữ nhỏ riêng ở Admin, Khách, Kanban, Ticket, bảng test case, tài khoản, dropdown và hộp xác nhận về các biến chữ dùng chung. Giữ các tiêu đề lớn và ký hiệu/avatar nhỏ có kích thước riêng.
- Nội dung giới thiệu dự án dùng rõ `--text-body`. Bảng tài liệu có thanh chỉnh cỡ chữ mặc định 15px, vẫn cho người dùng chỉnh tiếp.
- Menu dự án trên desktop rộng 224px để nhãn dễ đọc. Nút/ô nhập có chiều cao phù hợp; Status 72px giữ nguyên kích thước, cho nhãn dài và “Lịch sử Status” xuống dòng để không tràn.
- Cập nhật kiểm thử cỡ chữ mặc định. Kiểm thử màu khi chọn lý do đóng Ticket lấy màu `fixed` từ bảng màu hiện hành thay vì cố định xanh lá cũ; giữ nguyên các màu người dùng vừa sửa trong `ticketWorkflow.js`.

## Kiểm chứng

- `npm.cmd test`: **1.464/1.464 kiểm thử, 165/165 file đạt**. Lần đầu có hai kỳ vọng cũ (13px và màu xanh `#22c55e`); cập nhật kỳ vọng theo yêu cầu rồi chạy lại toàn bộ đạt. Không thêm kiểm thử mô phỏng CSS hoặc suy ra coverage từ số test.
- `npm.cmd run build`: **đạt**. Vite vẫn có cảnh báo bundle lớn hơn 500kB.
- `git diff --check`: **đạt**.
- Chrome headless riêng, điều khiển qua CDP trên localhost vì phiên này không có công cụ Chrome DevTools MCP. Đã đăng nhập bằng cấu hình local và kiểm tra dữ liệu thật; chỉ mở/xem giao diện, không lưu hay thay đổi dữ liệu nghiệp vụ.
- Tổng quan, Kanban, danh sách Ticket, danh sách đợt kiểm thử và danh sách dự án: đo ở **1440, 1024, 390px**. Không thấy tràn ngang toàn trang hoặc control bị cắt theo phép đo `scrollHeight/clientHeight`.
- Chi tiết Ticket, khung cập nhật Ticket và bảng test case: đo ở **1440 và 390px**. Nội dung Ticket 16px, ô bảng 15px, Status 14px; nhãn lịch sử nằm trong bề rộng 72px sau khi cho xuống dòng.
- Đã xem ảnh chụp tổng quan desktop/mobile, chi tiết Ticket, khung cập nhật và bảng test case. Đây là kiểm tra mẫu các màn trên, không phải nghiệm thu toàn bộ trạng thái của mọi màn.

Bằng chứng local trong thư mục được Git bỏ qua `var/workspace-ui-browser/typography-20261121/`: `matrix.json`, `details.json`, ảnh PNG, `frontend-tests-final.log`, `build-final.log`. Trình duyệt kiểm tra tách biệt với phiên của người dùng.

## Giới hạn và bàn giao

Chưa đo coverage mới hoặc kiểm tra trực tiếp tài khoản Khách trong trình duyệt; các thay đổi CSS Khách được kiểm cú pháp qua build. Không đổi backend, migration hoặc dữ liệu. Không commit/push.

Skill áp dụng: `frontend-ui-engineering` (thang chữ, responsive), `browser-testing-with-devtools` (quan sát trình duyệt, dùng CDP trực tiếp khi MCP không có), `git-workflow-and-versioning` (giữ nhánh và các thay đổi có sẵn), `verification-before-completion` (kiểm thử/build và giới hạn bằng chứng).
