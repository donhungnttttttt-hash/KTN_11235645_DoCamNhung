# Thu gọn thẻ và khoảng cách nội dung — 21/11/2026

## Phạm vi

Theo yêu cầu tiếp theo của người dùng: các thẻ thống kê còn quá cao, rà thêm các khối có khoảng trống dư. Giữ cỡ chữ đã chốt; chỉ chỉnh CSS tại các khu vực đã đối chiếu với trình duyệt.

- `Frontend/src/app/features/admin/admin.css`: thẻ KPI dùng padding dọc 12px, gap nội dung 4px, bỏ margin thừa của tiêu đề/chú thích; chỉnh line-height và khoảng cách giữa thẻ. Giảm padding/margin cho các thẻ biểu đồ trên Tổng quan hệ thống và khoảng cách giữa các dự án.
- `admin-overview-charts.css`: bỏ margin 14px trên/dưới từng hàng kết quả đang cộng dồn với grid gap; thu gọn khoảng quanh donut, hàng kho thiết bị và chú giải. Hàng thiết bị vẫn cao tối thiểu 44px.
- `admin-health-charts.css`: giảm padding thẻ từ 24px xuống 16px, khoảng cách phần tiêu đề, chú giải và các nhóm biểu đồ. Giữ kích thước vùng vẽ cột và phần dành cho nhãn trục.
- `admin-projects.css`: thu gọn bộ lọc, thanh số lượng, khoảng cách giữa các khối, padding hàng bảng và thanh phân trang. Tên dự án và thông tin ngày tạo vẫn đầy đủ.
- `Frontend/src/app/styles/project-overview.css`: thu gọn khung trạng thái Ticket và các dòng mốc phát hành; không đổi màu trạng thái, cỡ chữ, dữ liệu hoặc hành vi điều hướng.

Rà tĩnh thêm các nhóm KPI/báo cáo chung: `cat-kpi-block` đã dùng padding 8px nên giữ nguyên. Không thu ngắn khung nhập báo cáo/test case phục vụ thao tác. Không kết luận đã rà mọi màn hình hay mọi vai trò.

## Phép đo Chrome trước/sau

Số liệu dưới đây làm tròn theo CSS pixel; dữ liệu local thực tế, cùng viewport 1440 × 1000:

| Khối | Trước | Sau |
| --- | ---: | ---: |
| Mỗi thẻ KPI Tổng quan hệ thống | 181px | 129px |
| Nhóm hàng kết quả Status test case | 362px | 214px |
| Hàng kho thiết bị | 58px | 44px |
| Bộ lọc danh sách dự án | 145px | 129px |
| Thanh số lượng dự án | 65px | 49px |
| Hàng dự án một dòng tên trong mẫu | 109px | 88px |
| Khung trạng thái trong Tổng quan dự án | 446px | 398px |

Ở viewport 390px, nhóm bốn thẻ KPI giảm từ 715px xuống 470px, gồm cả khoảng cách giữa các thẻ. Kích thước thay đổi theo độ dài nội dung; không đặt chiều cao cố định hoặc giấu chú thích để đạt số đo.

## Kiểm chứng và giới hạn

- Chrome headless thật qua CDP, profile riêng: ba màn trên × bốn chiều rộng 1440/1024/390/320px, đo trước và sau. Không tràn ngang toàn trang hoặc cắt chữ trong tập selector kiểm tra. Bảng nhiều cột giữ cuộn ngang nội bộ.
- Kiểm tra thêm 13 thẻ biểu đồ tổng hợp/dự án ở 1440/390/320px; đã xem ảnh các biểu đồ và các màn chính desktop/mobile. Không thấy nhãn bị cắt trong tập selector kiểm tra.
- `npm.cmd test -- src/app/features/admin src/app/modules/ProjectOverview.layout.test.jsx`: **240/240 PASS, 31 file**.
- `npm.cmd run build`: **PASS**, còn cảnh báo bundle lớn hơn 500kB đã tồn tại.
- `git diff --check`: **PASS**. Không đo coverage; không chạy lại toàn bộ frontend/backend.
- Hồ sơ local được Git bỏ qua: `var/workspace-ui-browser/compact-cards-20261121/`, gồm `before.json`, `after.json`, `health.json`, script đo và ảnh.
- Skill: `frontend-ui-engineering`, `browser-testing-with-devtools`, `verification-before-completion`. Dùng Chrome CDP trực tiếp do phiên không có DevTools MCP.

Không đổi API, dữ liệu nghiệp vụ, backend hoặc database. Giữ nhánh hiện tại; chưa commit/push.

## Màu thanh tiến độ đã test — yêu cầu tiếp theo

Người dùng yêu cầu dùng màu thanh menu cho tỷ lệ đã test. `AdminDashboard.jsx` truyền tỷ lệ qua biến CSS `--project-progress`; `admin.css` tô riêng `.admin-project-progress > span` bằng `var(--color-sidebar-bg)` (**#147E75**). Chữ phần trăm dùng màu trắng trên phần đã tô và màu tối trên nền còn lại, có fallback chữ hệ thống cho forced colors. Công thức và tỷ lệ không đổi; màu kết quả OK giữ riêng.

Kiểm chứng mới: **8/8 test PASS** (`AdminDashboardPresentation.test.jsx`, `admin.test.jsx`), build **PASS**, còn cảnh báo bundle lớn có trước. Chrome thật tại 1440px và 390px xác nhận 11 thanh có màu `rgb(20,126,117)` giống menu, chiều rộng tương ứng đúng các giá trị 0/40/95/80.74/86.24/95.81%; màu OK vẫn là `rgb(13,212,76)`. Đã xem ảnh cả hai kích thước. Hồ sơ local: `var/workspace-ui-browser/progress-menu-color-20261121/`. Không đo coverage hoặc kiểm tra thêm trình duyệt khác.

## Membership chỉ hiển thị số người — yêu cầu tiếp theo

Bỏ thanh so sánh khỏi bảng Membership theo dự án. Component chỉ có một nơi sử dụng, đổi `MetricBars.jsx` thành `MetricTable.jsx`, loại phép tính tỷ lệ tương đối không còn dùng và CSS riêng của thanh. `AdminDashboard.jsx` giữ nguyên nguồn `activeMembers`; bảng vẫn có tên dự án và số lượng, giữ xử lý giá trị 0/rỗng và chú thích một người có thể tham gia nhiều dự án.

Kiểm chứng mới: **8/8 test PASS** (`AdminDashboardPresentation.test.jsx`, `admin.test.jsx`), build **PASS**, cảnh báo bundle lớn như trước. Chrome thật 1440px/390px: bảng có 11 dự án với số lượng `6,3,34,34,32,4,5,6,6,6,6`; không có thanh trong bảng Membership, 11 thanh tiến độ đã test vẫn còn. Đã xem ảnh desktop/mobile, không tràn ngang trang. Hồ sơ local: `var/workspace-ui-browser/member-counts-20261121/`. Không đo coverage. Không đổi API/database; chưa commit/push.
