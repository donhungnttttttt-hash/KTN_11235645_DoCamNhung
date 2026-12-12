# Thu gọn thanh đầu trang quản trị — 21/11/2026

## Yêu cầu và thay đổi

Người dùng yêu cầu giảm chiều cao thanh đầu trang để tăng diện tích thao tác bên dưới. Chỉnh `Frontend/src/app/features/admin/admin.css`: giảm padding dọc desktop từ 18px xuống 6px; màn hình tối đa 768px giảm padding từ 16px xuống `6px 12px`, gap còn 8px. Giữ cỡ chữ đã chốt và kích thước các nút hiện có.

## Kiểm chứng

- Chrome headless thật qua CDP, đăng nhập tài khoản quản trị local. Đo trước/sau tại cùng viewport cao 900px; ảnh desktop 1440px và mobile 390px đã được xem trực tiếp.
- Chiều cao header: 1440px và 1024px: **77 → 53px**; 768px: **77 → 57px**; 390px: **133 → 109px**; 320px: **189 → 109px**. Vùng main tăng tương ứng; không tràn ngang trang hoặc cắt chữ trong các nút header ở năm kích thước đã kiểm tra.
- `npm.cmd test -- src/app/features/admin/AdminLayout.navigation.test.jsx`: **7/7 PASS**.
- `npm.cmd run build`: **PASS**, còn cảnh báo bundle trên 500kB đã có trước.
- Bằng chứng local được bỏ qua bởi Git: `var/workspace-ui-browser/admin-header-20261121/{before,after}.json` và ảnh `{before,after}-{1440,390}.png`.

Skill áp dụng: `frontend-ui-engineering`, `browser-testing-with-devtools`, `verification-before-completion`. Không có DevTools MCP trong phiên này nên dùng Chrome CDP trực tiếp. Không đo coverage; kiểm tra trình duyệt tập trung vào bố cục header, không kiểm thử lại toàn bộ nghiệp vụ. Không đổi backend/database; chưa commit/push.

## Thu gọn khoảng trống đầu màn Tổng quan theo yêu cầu tiếp theo

- `AdminLayout.jsx` thêm class riêng cho main tại `/admin`; `admin.css` đặt padding trên 12px, khoảng cách tiêu đề–dòng cập nhật 4px và dòng cập nhật–thẻ thống kê 12px. Giữ nguyên cỡ chữ và lề ngang.
- Đo Chrome trước/sau tại viewport 1440px: khoảng từ đầu main tới các thẻ thống kê **121,19 → 81,19px** (giảm 40px); tại 1024px giảm 32px và 390px giảm 28px. Khoảng cách dòng cập nhật tới thẻ **30 → 12px**. Đã xem ảnh desktop/mobile; không tràn ngang ở ba kích thước kiểm tra.
- Đối chiếu trang danh sách dự án ở cùng ba kích thước: padding và chiều cao phần tiêu đề không đổi.
- Chạy lại `AdminLayout.navigation.test.jsx` và `AdminDashboardPresentation.test.jsx`: **9/9 PASS**; build **PASS**, còn cảnh báo bundle lớn đã có trước. Không đo coverage.
- Bằng chứng local: `var/workspace-ui-browser/admin-overview-spacing-20261121/` chứa phép đo JSON trước/sau và ảnh 1440px/390px; thư mục được bỏ qua bởi Git.
