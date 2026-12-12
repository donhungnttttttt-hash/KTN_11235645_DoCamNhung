# Người tạo cùng hàng Thiết bị phát hiện — 22/11/2026

DONE trên `system-design`, theo ảnh và yêu cầu mới nhất.

- Chuyển tên và avatar người tạo từ đầu nội dung Ticket vào ô phải cùng hàng **Thiết bị phát hiện** trong **Ghi chú bổ sung**. Theo yêu cầu tiếp theo, bỏ in đậm tên (font-weight 400); giữ avatar chữ viết tắt màu xanh, 28px đồng bộ kích thước với người phụ trách.
- Ngày tạo chuyển từ dưới tên người tạo xuống ngay dưới tiêu đề phiếu, chữ 13px, font-weight 400, màu #657b73. Hiển thị một lần, theo múi giờ Việt Nam; mobile đặt trước các nút thao tác.
- Thiết bị phát hiện dùng một ô thay vì chiếm hai cột. Người phụ trách vẫn ở ô phải cùng hàng File test case. Mobile theo bố cục một cột: người tạo nằm ngay sau thiết bị phát hiện.
- Giữ hàm định dạng thời gian hiện có tại phần tiêu đề, dùng thẻ time với datetime gốc. Bỏ prop thời gian của bảng ghi chú và CSS không còn dùng, không đổi API, quyền hay dữ liệu.

Kiểm chứng sau chỉnh sửa cuối: 29 test `FeatureIssueDetail` PASS, gồm thông tin người tạo/ngày tạo và phân biệt với người phụ trách; cập nhật kiểm thử sẵn có để xác nhận ngày tạo ở tiêu đề và không lặp trong ô người tạo. Vite build PASS, còn cảnh báo bundle lớn có sẵn. `git diff --check` PASS. Không thêm test chỉ để lặp lại CSS.

Chrome thật, Ticket 5: lượt kiểm tra vị trí đầu xác nhận ở 1440/930px người tạo và thiết bị cùng hàng, người phụ trách/File test case vẫn cùng hàng; 390/320px xếp đúng thứ tự. Lượt cuối trên cả bốn kích thước xác nhận tên người tạo và ngày tạo có weight 400, ngày tạo 13px nằm dưới tiêu đề, avatar 28px, không tràn ngang. Tên và timestamp khớp API. Đã xem ảnh tiêu đề desktop/mobile và bảng ghi chú cuối cùng. Browser không ghi dữ liệu.

Bằng chứng cuối: `var/legacy-ticket-20261121/ticket-creator-light.json`, `ticket-creator-light-title-{1440,390}.png`, `ticket-creator-light-notes.png`, `var/ticket-creator-light-{tests,build}.log`. Bằng chứng vị trí trước chỉnh chữ/ngày tạo: `ticket-creator-device-row.json`, `ticket-creator-device-row-{1440,390}.png` và các log cùng tên.

Skill đã áp dụng trong luồng này: frontend-ui-engineering, browser-testing-with-devtools (CDP fallback), verification-before-completion. Coverage NOT_MEASURED; không chạy toàn bộ suite/backend cho thay đổi bố cục. Không restart backend, migration, commit/push/merge/deploy; giữ các thay đổi có sẵn. Không còn việc trong phạm vi.
