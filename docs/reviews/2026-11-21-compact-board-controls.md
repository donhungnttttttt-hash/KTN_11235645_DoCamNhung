# Thu gọn phần đầu Bảng trạng thái — 21/11/2026

## Yêu cầu và thay đổi

Người dùng yêu cầu sắp xếp khu vực tiêu đề/bộ lọc của Kanban để bớt khoảng trống và dành thêm chỗ cho Ticket.

- Đưa Kanban/Danh sách vào cùng header với tiêu đề và tổng Ticket; dùng bố cục flex có xuống dòng, bỏ định vị tuyệt đối và khoảng chừa bên phải cố định 230px.
- Tiêu đề và tổng Ticket nằm cùng hàng khi đủ rộng. Giữ cỡ chữ tiêu đề/nội dung đã có; chú thích dùng token 13px.
- Padding phía trên trang còn 12px; khoảng cách giữa header, bộ lọc và bảng được thu gọn. Ô nhập/chọn trên desktop cao tối thiểu 36px; màn hình nhỏ hoặc thao tác chạm giữ tối thiểu 44px.
- Bộ lọc Kanban giữ hai trường với tỷ lệ ngang 2:1 (Đợt kiểm thử / Tìm ticket), loại bỏ cột grid trống. Danh sách vẫn giữ cả bốn trường lọc.
- Không đổi dữ liệu, quyền, API, tìm kiếm, điều hướng hay thao tác trên Ticket.

## Kiểm chứng

- `npm test -- src/app/features/work-items/FeatureIssuesPage.test.jsx src/app/features/work-items/TicketWorkflow.test.jsx`: **40 test / 2 file PASS**. Không thêm test chỉ kiểm tra CSS.
- `npm run build`: **PASS**; còn cảnh báo kích thước bundle đã có.
- Chrome headless, profile riêng không đăng nhập: fixture sử dụng component/CSS thật và dữ liệu mô phỏng 16 Ticket. Đo từ đầu vùng trang đến đầu các cột:

| Chiều rộng viewport | Trước | Sau | Giảm |
| --- | ---: | ---: | ---: |
| 1440 / 1024px | 229,84px | 169,25px | 60,59px |
| 768px | 229,84px | 185,25px | 44,59px |
| 390px | 407,19px | 353px | 54,19px |
| 320px | 428,78px | 353px | 75,78px |

- Kanban không tràn ngang toàn trang ở cả năm kích thước; cuộn ngang được giới hạn trong bảng. Xem ảnh desktop/mobile xác nhận chữ rõ và không chồng nhau.
- Danh sách kiểm tra tại 1440/768/390/320px: đủ bốn bộ lọc, không chồng với nút chuyển chế độ, không tràn ngang toàn trang. Tìm kiếm, mở popup chọn Đợt kiểm thử và chuyển Danh sách → Kanban giữ từ khóa đều đạt.
- `git diff --check`: **PASS**. Fixture tạm đã xóa khỏi Frontend sau khi kiểm tra; ảnh, mã fixture và số đo lưu ở thư mục ignored `var/workspace-ui-browser/compact-board-20261121/`.

## Giới hạn

Kiểm tra trình duyệt là fixture component với dữ liệu mô phỏng, không phải phiên đăng nhập vào dữ liệu thật. Không đo coverage mới và không chạy toàn bộ frontend suite. Chưa commit/push.

Skills: `brainstorming` (xác định bố cục trong phạm vi người dùng yêu cầu), `frontend-ui-engineering`, `browser-testing-with-devtools`, `git-workflow-and-versioning`, `verification-before-completion`.
