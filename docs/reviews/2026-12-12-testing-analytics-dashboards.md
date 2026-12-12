# Dashboard kiểm thử — 12/12/2026

Theo yêu cầu đã duyệt: thêm năm dashboard vào Tổng hợp & Phân tích, giữ trình soạn/lưu/xuất/công bố báo cáo hiện có.

- Tiến độ các đợt trong toàn dự án: đã test/tổng case, thanh tiến độ.
- Mỗi thành viên một thanh ngang theo ngày/tuần/tháng. Tổng thanh là case đã test; phần đỏ và nhãn là case có Bug/case đã test. Một case được tính một lần cho mỗi người trong kỳ, theo kết quả cuối của người đó trong kỳ. Không cộng số ticket vào độ dài thanh case.
- Cột đứng số Bug theo trạng thái/lý do đóng trong phạm vi; không gộp QA thành Bug.
- Phân bổ hiện tại: case giao cho từng người, đã test/còn lại, nhóm chưa phân công.
- Lịch sử Bug mở lại sau CLOSED/FIXED sang trạng thái hoạt động; tester trả lại từ WAITING_CONFIRM hoặc CLOSED/PROCESSED về NEW, actor phải là verifier tại thời điểm đó. Hai nhóm đếm ticket khác nhau riêng; tổng chung khử trùng ticket và hiển thị số sự kiện. Bảng 10 sự kiện/trang, lọc từng nhóm. Mở lại không tự kết luận nguyên nhân regression.

API GET `/api/v1/projects/{projectId}/management-reports/analytics?from=YYYY-MM-DD&to=YYYY-MM-DD&featureId=…`. Chỉ thành viên USER dự án hoặc PM/ADMIN có quyền reporting; từ chối GUEST và người ngoài dự án trước truy vấn dữ liệu. Kiểm tra feature trong dự án và khoảng ngày tối đa 366 ngày. SQL tham số hóa, chỉ đọc, không migration.

Ngày test lấy execution.executed_on, dự phòng ngày audit giờ Việt Nam. Lịch sử ticket dùng created_at UTC với biên ngày Việt Nam. Tiến độ/phân bổ/trạng thái là hiện tại; kỳ chỉ lọc hoạt động test và lịch sử trả lại. Case/đợt/file lưu trữ bị loại. Liên kết Bug dùng liên kết hiện còn và Bug tạo trước cuối kỳ, không phục dựng liên kết đã xóa. Không suy diễn hoạt động khi thiếu audit; thành viên không có hoạt động trong kỳ không có thanh.

Kiểm chứng: test RED trước implementation (thiếu service/component); backend unit kiểm tra khử trùng, trạng thái cuối UNEXECUTED, phân loại reopen/reject, khoảng ngày, quyền truy cập. Chrome thật qua Playwright profile tách biệt vì không có Chrome DevTools MCP trong phiên. Đọc dữ liệu native, không tạo/sửa/xóa fixture trên DB. PM và tester đều xem được; HTTP 200 toàn dự án và feature15, khoảng ngày sai422, feature không tồn tại404. Các viewport1440/768/390 không tràn ngang trang. Tháng11 feature15: tester01 79 case/20 case có Bug; tester02 78/10. Tháng12 có2 case của PM và không có sự kiện trả lại; UI hiển thị0 đúng dữ liệu. Unit fixture kiểm chứng cả hai loại sự kiện, không ghi chúng lên DB.

Kết quả cuối: 112/112 frontend reporting tests, 8/8 backend unit tests PASS; frontend production build PASS. Backend local đã khởi động lại bản mới, endpoint tiếp tục trả200. Script `var/analysis-user-20261212/check-analytics.cjs` và `check-analytics-tester.cjs`; ảnh `analytics-1440.png`, `analytics-768.png`, `analytics-390.png`.

Skills: brainstorming, frontend-ui-engineering, tdd-workflow, security-and-hardening, browser-testing-with-devtools, verification-before-completion. Coverage NOT_MEASURED. Không commit/push/merge/deploy. Cảnh báo bundle >500kB hiện hữu vẫn còn.
