# Pending và NA trên biểu đồ thời gian — 12/12/2026

Theo yêu cầu, biểu đồ **Số lỗi và kết quả test theo thời gian** có thêm Case Pending màu vàng `#ffca4d` và Case NA màu xám đậm `#65696f`, bên cạnh Bug mới và Case OK. Cả bốn đường dùng chung trục tỷ lệ, bộ lọc ngày/đợt kiểm thử, đường dọc khi rê chuột và tooltip. Tooltip/focus hiển thị đủ bốn số liệu; ngày trống có giá trị 0, payload cũ thiếu trường mới cũng hiển thị 0.

API analytics bổ sung `pending` và `na` cho từng ngày. Giữ nguyên quy tắc lấy kết quả cuối cùng của mỗi case trong ngày thực hiện, khử lặp giữa các thành viên; P được tính vào Pending. Không dùng số lượng ticket để suy ra kết quả case, không tính cộng dồn. Quyền truy cập và câu truy vấn phạm vi không đổi; không có migration hay cập nhật dữ liệu nghiệp vụ.

Kiểm tra thực tế phát hiện thay đổi đợt làm component dashboard bị gỡ trong lúc tải summary, khiến kỳ hoạt động trở về 1 tháng. Đã giữ component trong wrapper ẩn khi summary đang tải, bảo toàn kỳ được chọn và không hiển thị số liệu summary cũ. Có test với response summary trì hoãn chứng minh lỗi trước sửa và kết quả sau sửa.

## Kiểm chứng

- RED: 3 test frontend thất bại do thiếu hai trường/đường mới; 1 test backend thất bại do thiếu đếm P/NA. Test riêng bảo toàn kỳ thất bại trước sửa.
- GREEN: toàn bộ 122 test frontend trong thư mục reports PASS; 6 TestAnalyticsTest backend PASS. Bao gồm ngày trống, cập nhật lặp, trạng thái bị thay thế, NA về UNEXECUTED, ngày chỉ có Bug, dữ liệu cũ và chuyển phạm vi.
- `npm.cmd run build` PASS; còn cảnh báo chunk lớn có từ trước. Maven test biên dịch backend thành công; đã khởi động lại backend local.
- Chrome thật qua Playwright: 4 đường đúng màu, tooltip qua focus và pointer, giữ kỳ Toàn bộ khi chuyển cả 3 đợt và quay lại toàn dự án; số liệu từng đợt cộng lại khớp từng ngày cho cả 4 chỉ số. Ví dụ toàn dự án ngày 10/11/2026: OK 363, Pending 68, NA 34, Bug mới 105.
- Desktop 1440px và mobile 390px không tràn ngang trang; màn nhỏ cuộn ngang trong biểu đồ như trước. Đã xem screenshot `var/analysis-user-20261212/trend-pending-na-1440.png` và `trend-pending-na-390.png`; không có lỗi JavaScript hay thông báo lỗi trên trang.

Skill: frontend-ui-engineering, tdd-workflow, systematic-debugging; tiếp tục kiểm tra trình duyệt theo browser-testing-with-devtools. Không đo coverage; không chạy test ghi/xóa trên database đang sử dụng. API và kiểm chứng dữ liệu là chỉ đọc. Không commit/push/merge/deploy. Không còn việc bắt buộc trong phạm vi.
