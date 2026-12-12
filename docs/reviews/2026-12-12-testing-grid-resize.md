# Sửa tràn cột bảng test case — 12/12/2026

## Yêu cầu tiếp theo: bỏ hai dòng ghi chú

Cập nhật cuối theo ảnh tiếp theo: bỏ nút “← File trong Đợt kiểm thử” cả khi tải/lỗi và khi bảng đã hiển thị; thanh tiêu đề chỉ còn tên file. Xóa props/callback nội bộ không còn dùng. Chạy lại 21 test TestingDocumentPage PASS, kiểm tra diff PASS.

Theo yêu cầu tiếp theo, đã bỏ thêm nhãn `Đợt kiểm thử #<id>` khỏi thanh tiêu đề của mọi bảng test case; giữ nút quay lại và tên file. Kiểm tra diff và chạy lại 21 test TestingDocumentPage PASS.

Đã bỏ dòng “Version/ngày áp dụng khi ghi kết quả từng case…” phía trên bảng và dòng “Ngày thực hiện: …” trong ô MT & Ver theo hai ảnh người dùng cung cấp. Giữ dữ liệu ngày thực hiện, ô chọn ngày trên toolbar và lịch sử. Cập nhật assertion hiện có: 21 test TestingDocumentPage PASS; `git diff --check` PASS. Thay đổi hiển thị nhỏ, không chạy lại build/browser riêng cho lần này.

## Nguyên nhân và thay đổi

Người dùng báo ô MT & Ver tràn vào Status/Người test khi co giãn. Tái hiện trên Chrome với dữ liệu DEMO47-02: tất cả cột cho thu nhỏ xuống 56px, nhưng khối context có min-width 180px và nút Status 72px. Khối context tràn 132px, Status tràn 24px. Ngay độ rộng mặc định 190px, context 180px cộng padding cũng không vừa.

- MT & Ver giới hạn tối thiểu 160px, Status 104px, Người test 96px; các cột nội dung giữ giới hạn 56px hiện hành. Kéo chuột, bàn phím và aria-valuemin dùng cùng giới hạn; bấm đúp khôi phục mặc định.
- Context dùng grid minmax(0, 1fr), min-width 0 và rộng theo ô; selector không ép chiều rộng nội dung. Ngày thực hiện/tên dài được xuống dòng trong ô; nhãn selector có ellipsis theo component hiện có.
- Giữ bảng cuộn ngang trên màn hình hẹp, kích thước Status hiện hành và mọi hành vi ghi dữ liệu. Không sửa backend/database. Bảo toàn thay đổi có sẵn trong working tree.

## Kiểm chứng

- RED: test hành vi thu nhỏ cột MT & Ver mong 160px nhưng nhận 56px. Script Chrome trước sửa ghi nhận chồng lấn ở cả 1440/1024/768/390/320px.
- PASS: `npm test -- --run src/app/features/testing src/app/features/test-cases/ResultCycleButton.test.jsx src/app/components/SearchableSelect.test.jsx`: 17 file, 85 test. Bao gồm giới hạn nhỏ nhất, thu/phóng bằng phím, đặt lại mặc định và không ghi kết quả khi đổi độ rộng.
- PASS: `npm run build`; còn cảnh báo bundle >500 kB hiện hữu.
- PASS: Chrome thật dùng tester DEMO47-02, feature 13/document đầu tiên, 20 hàng trên trang. Kéo chuột vượt giới hạn vẫn dừng đúng mức; Home/ArrowLeft không làm tràn. Đo 1440, 1024, 768, 390, 320px: không có control/context tràn ô, không có tràn ngang toàn trang. Dropdown môi trường tại 320px nằm trong viewport. Không đổi status/context trong database.
- PASS: `git diff --check`; tự review thay đổi nhỏ, listener cleanup, ràng buộc chuột/bàn phím và phạm vi CSS. Không phải review độc lập.

Bằng chứng: `var/analysis-user-20261212/check-grid.cjs`, `grid-before.json`, `grid-after.json`, `grid-before.png`, `grid-after.png`, `grid-mobile-after.png`.

Skill: systematic-debugging, frontend-ui-engineering, tdd-workflow, browser-testing-with-devtools (dùng Chrome/Playwright vì không có MCP), code-review-and-quality, verification-before-completion. Coverage NOT_MEASURED; không chạy backend suite vì không đổi backend. Kiểm tra browser ở kích thước CSS viewport, chưa kiểm tra thiết bị vật lý hoặc mọi mức zoom trình duyệt. Nhánh system-design; không commit/push/merge/deploy.
