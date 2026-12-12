# Bộ lọc Đợt kiểm thử tự áp dụng và bố cục gọn

Yêu cầu ngày 21/11/2026: giảm khoảng trống phần Quản lý kiểm thử, bỏ nút Áp dụng, áp dụng bộ lọc khi thay đổi, đổi Xóa bộ lọc thành icon tải lại cùng hàng với các ô lọc.

## Thay đổi

- `FeatureListFilters.jsx`: ngày, sắp xếp và Đã lưu trữ áp dụng ngay; từ khóa tự áp dụng sau 300ms ngừng gõ và được trim trước khi gửi. Icon `RotateCcw` có tên truy cập và tooltip “Xóa bộ lọc”, đưa tất cả bộ lọc về mặc định, hủy tìm kiếm đang chờ.
- Khoảng ngày đảo ngược hoặc năm chưa hợp lệ không được gửi; lỗi liên kết với cả hai ô ngày. Không chuyển focus trong lúc người dùng đang nhập. Giữ phạm vi ngày và quy ước múi giờ của API hiện có.
- `TestingFeaturesPage.jsx`: callback ổn định, thay đổi bộ lọc đưa về trang đầu. Giữ cơ chế bỏ phản hồi cũ của `useTestingQuery`; vẫn được đổi bộ lọc trong khi đọc dữ liệu. Trong lúc lưu trữ/khôi phục, khóa các ô lọc; tìm kiếm đang chờ được tiếp tục khi thao tác xong.
- `testing.css`: giảm padding đầu trang, bỏ đường phân cách và khoảng đệm lớn dưới tiêu đề; thanh lọc dùng flex có xuống dòng khi thiếu chỗ. Đã lưu trữ và icon đặt lại nằm cùng hàng ở desktop. Control 36px trên desktop; mục tiêu chạm tối thiểu 44px trên màn hình nhỏ/cảm ứng. Giữ các cỡ chữ chung đã thống nhất.
- Phạm vi CSS thu gọn tiêu đề chỉ áp dụng danh sách Đợt kiểm thử, không đổi header chi tiết file/đợt kiểm thử. Không sửa backend, database, quyền hoặc trạng thái nghiệp vụ.

## Kiểm chứng

- RED: sửa test theo hành vi tự lọc trước implementation; 5 test thất bại, 6 test đạt. Các lỗi đúng nguyên nhân: còn nút Áp dụng, chưa tự gọi API, chưa tự kiểm tra ngày và chưa khóa lọc khi ghi dữ liệu.
- GREEN: 21 test trong 4 file đạt:
  - `TestingFeaturesPage.test.jsx` (13): tự lọc, phân trang, reset, debounce, ngày sai, năm ngoài giới hạn, phản hồi đọc cũ, ghi dữ liệu và các hành vi hiện có.
  - `TestingListRecovery.test.jsx`, `TestingReadOnly.test.jsx`, `services/api/features.test.js`: khôi phục đọc/lỗi thao tác, quyền chỉ đọc và tham số API.
- Lệnh: `npm test -- src/app/features/testing/TestingFeaturesPage.test.jsx src/app/features/testing/TestingListRecovery.test.jsx src/app/features/testing/TestingReadOnly.test.jsx src/app/services/api/features.test.js`.
- `npm run build`: PASS; còn cảnh báo bundle lớn hơn 500kB đã có từ trước.
- Chrome headless với profile trống, component React/CSS thật, API fixture tạm: kiểm tra 1440, 1024, 768, 390, 320px; không tràn ngang toàn trang. Thanh lọc cao khoảng 85px tại 1440/1024px, 170px tại 768px, 299px tại 390px, 377px tại 320px. Màn hình hẹp tự xuống hàng, bảng dữ liệu giữ vùng cuộn riêng.
- Thao tác chuột/bàn phím native trong Chrome: gõ từ khóa, chọn sắp xếp qua popup, bật Đã lưu trữ, bấm icon đặt lại trong lúc đang chờ tìm kiếm; tham số cuối trở về mặc định, không có truy vấn từ khóa cũ chạy lại.
- `git diff --check`: PASS.

## Bằng chứng và giới hạn

Bằng chứng cục bộ trong `var/workspace-ui-browser/auto-filters-20261121/`: `after.json`, ảnh các kích thước, `interactions.json`, `build.log` và bản lưu fixture. Đã xóa fixture tạm khỏi Frontend sau kiểm tra.

Kiểm tra trình duyệt dùng dữ liệu giả lập, không phải phiên đăng nhập hoặc dữ liệu thật. Không chạy toàn bộ suite frontend/backend và không đo coverage mới. Không commit/push trong tác vụ này.

Skill áp dụng: `frontend-ui-engineering`, `tdd-workflow`, `browser-testing-with-devtools` (qua Chrome CDP trực tiếp vì không có MCP tương ứng), `verification-before-completion`; giữ quy tắc Git và thay đổi có sẵn trong working tree.
