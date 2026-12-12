# STT và phân trang danh sách file — 12/12/2026

Theo yêu cầu người dùng, thêm cột STT ở đầu bảng file của Đợt kiểm thử và giới hạn 5 file mỗi trang. STT tiếp nối giữa các trang (1–5, 6–10), tính lại từ 1 khi tìm kiếm. Dùng phân trang backend hiện có, giữ hành vi chuyển trang và điều chỉnh trang sau ẩn/khôi phục file. API frontend nhận tùy chọn size; mặc định 20 cho các nơi gọi khác. Không sửa backend hoặc database.

Kiểm chứng RED: test hành vi thất bại vì chưa có cột STT. Sau sửa, kiểm tra 5 dòng trang đầu, dòng thứ 6 ở trang sau, trạng thái nút chuyển trang và tìm kiếm về trang đầu đều PASS. Lệnh `npm test --prefix Frontend -- --run src/app/features/testing src/app/services/api src/app/routes/fixreports-navigation.test.jsx` PASS 185 test/30 file. `npm run build --prefix Frontend` PASS; còn cảnh báo chunk >500 kB hiện hữu. Coverage NOT_MEASURED.

Chrome đăng nhập PM trên hệ thống local: API danh sách Feature 15 gửi size=5, trả 4 file hiện có, totalPages=1; cột STT hiển thị đúng. Fixture trình duyệt 6 file kiểm tra trang 1 có STT 1–5, trang 2 có STT 6, nút tiếp vô hiệu ở trang cuối và quay lại hoạt động. Không ghi dữ liệu thử vào database. Kiểm tra độ rộng 1440/768/390px không tràn ngang toàn trang; cột STT giữ gọn. Script và ảnh: `var/analysis-user-20261212/check-file-pages.cjs`, `var/analysis-user-20261212/file-list-stt-live.png`.

Áp dụng tdd-workflow, frontend-ui-engineering, browser-testing-with-devtools và verification-before-completion đã đọc trong phiên. Tự review tham số API, CSS cột đầu và reset bộ lọc. Nhánh system-design; không commit/push/merge/deploy.
