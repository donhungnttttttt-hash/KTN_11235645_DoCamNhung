# Tăng chiều cao Kanban và thu gọn Ticket — 21/11/2026

## Yêu cầu và kết quả

Người dùng muốn khung Kanban chứa khoảng chín Ticket thay vì chỉ một–hai thẻ trước khi cuộn trong cột; đồng thời thu nhỏ avatar/tên người phụ trách và chiều cao thẻ.

- Chiều cao cột đổi từ giới hạn theo viewport `clamp(...)` sang `max(80rem, calc(100dvh - 16rem))`: tối thiểu **1280px** với cỡ chữ gốc hiện tại. Bỏ các ghi đè chiều cao thấp hơn ở workspace/mobile. Trên màn hình thấp, trang có thể cuộn để xem hết khung; đây là sức chứa của cột, không phải cam kết chín thẻ nằm trọn trong mọi viewport.
- Header cột và khoảng cách giữa thẻ được thu gọn. Padding thẻ 8px × 10px, khoảng cách giữa thẻ 8px; mã/loại ở hàng đầu, tiêu đề ở giữa, thông tin đợt kiểm thử và người phụ trách gom ở chân thẻ.
- Tiêu đề giữ **14,5px**, tối đa hai dòng. Mã Ticket và tên đợt kiểm thử dài có dấu rút gọn; thuộc tính `title` giữ nguyên nội dung đầy đủ để rê chuột xem. Nút mã/tiêu đề vẫn mở đúng Ticket.
- Avatar trong thẻ giảm **28 → 18px**, tên người phụ trách **13,5 → 12px** theo yêu cầu mới. Thay đổi được giới hạn trong Kanban, không làm nhỏ avatar ở màn chi tiết.
- Không sửa dữ liệu, trạng thái, quyền hay logic chuyển trạng thái.

## Kiểm chứng

- Chrome riêng không đăng nhập, fixture dùng component/CSS thật và 24 Ticket mô phỏng (12 QA, 10 Bug chưa xử lý và hai trạng thái khác), tiêu đề và tên đợt kiểm thử tương tự ảnh người dùng.
- Tại các viewport **1440×900, 1024×768, 390×844, 320×740**: cột trước đó cao 416–516px và chứa trọn 1–2 thẻ; sau sửa cao 1280px, cột mẫu chứa trọn **9 thẻ** trước khi cuộn nội bộ. Chiều cao thẻ mẫu giảm **180,09 → 128,78px**. Trang không bị tràn ngang ngoài vùng Kanban.
- Xác nhận avatar 18px, tên 12px, tiêu đề vẫn 14,5px/tối đa hai dòng và giữ văn bản đầy đủ. Xem ảnh bố cục desktop/mobile và khung chứa chín thẻ.
- Click mã/tiêu đề điều hướng đúng Ticket; menu chuyển trạng thái mở được, popup nằm trong viewport và chọn trạng thái gọi đúng điều hướng xử lý. Nhãn Chưa phân công còn đầy đủ; thuộc tính draggable vẫn theo quyền trả về. Không thực hiện thao tác ghi lên database thật.
- **60 test / 4 file PASS**: `FeatureIssuesPage`, `TicketWorkflow`, `TicketPresentation`, `TicketComposerFiles`. Không thêm test chỉ kiểm tra cấu trúc CSS.
- `npm run build`: **PASS**, còn cảnh báo bundle lớn đã có. `git diff --check`: **PASS**.
- Fixture tạm đã xóa khỏi Frontend. Bằng chứng, fixture và số đo lưu trong thư mục ignored `var/workspace-ui-browser/taller-kanban-20261121/`.

## Giới hạn và trạng thái

Số thẻ nhìn trọn phụ thuộc chiều dài nội dung, header/ghi chú của từng trạng thái và mức zoom; mục tiêu là khoảng chín thẻ trong khung cột. Browser dùng dữ liệu mô phỏng, chưa kiểm tra phiên đăng nhập với dữ liệu thật. Không đo coverage mới hoặc chạy toàn bộ frontend suite. Chưa commit/push.

Skills: `frontend-ui-engineering`, `browser-testing-with-devtools`, `git-workflow-and-versioning`, `verification-before-completion`; bố cục đã được thực hiện trong phạm vi người dùng yêu cầu.
