# Sửa popup Ticket, thêm Fixed và điều kiện QA

Hoàn tất ngày 21/11/2026 trên `system-design`, theo phản hồi và xác nhận của người dùng.

## Thay đổi

- Popup cũ chèn `margin-right:336px` và tự tăng `scrollLeft`. Đã bỏ cả hai; popup dùng portal/fixed, chuyển sang trái khi thiếu khoảng trống bên phải, giới hạn trong viewport. Hai nút chọn/tạo Ticket xếp dọc, cao 40px, cách nhau 8px, trong footer riêng. Giữ xử lý bàn phím/Escape và focus.
- Vòng Status: `Unexecuted → OK → NG → P → Fixed → NA → Unexecuted`. Fixed được chấp nhận ở DTO và FeatureService; filter dùng mã `FIXED`, nhãn `Fixed`. Giữ nền 48%, chữ/viền đồng màu và viền 4px trên bảng testcase. DB đã hỗ trợ FIXED nên không thêm migration.
- Fixed tính vào số đã test, tách khỏi OK và Unexecuted. Đồng bộ FeatureFacts, thống kê quản trị, biểu đồ khách hàng/quản lý, chú giải và bản Nhật. Chỉ OK được tính là đạt.
- `CaseResultRules` kiểm tra QA chưa kết thúc trước khi ghi OK; dùng cho cập nhật trực tiếp và đồng bộ kết quả từ execution cũ. Kiểm tra cả nguồn và liên kết bổ sung qua `test_case_ticket_links`. Khóa project đồng bộ với thao tác liên kết/chuyển Ticket.
- Backend chặn tạo QA từ case OK, gắn QA chưa kết thúc vào case OK, mở lại QA nếu còn liên kết tới case OK. Form/picker hiển thị giới hạn tương ứng. API nguồn bổ sung `resultStatus`, danh sách liên kết bổ sung `caseResultStatus`; metrics bổ sung `fixed`. Các trường cũ được giữ.
- QA kết thúc vẫn được tra cứu, Bug chờ kiểm tra lại vẫn được tính trên badge. Dữ liệu cũ có OK + QA mở được giữ để đối chiếu, không tự đổi kết quả hoặc xóa Ticket. Điều kiện áp dụng cho thao tác ghi mới.

## Kiểm chứng

- RED: 4 frontend failure đúng nguyên nhân cuộn/vị trí/vòng P; backend từ chối FIXED 422 và cho OK có QA 200 trái yêu cầu; picker chưa khóa QA mở; metrics chưa có Fixed. Đã chỉnh fixture version test tùy chọn trước khi xác nhận RED backend.
- Frontend: 72 test khác nhau trong 9 file đạt sau sửa. Lượt 9 file có 71 PASS/1 lỗi helper chọn native option; sửa test gửi sự kiện change và chạy lại toàn bộ TestingDocumentPage: 20 PASS. Bao gồm preview, picker, form, vòng trạng thái, filter Fixed, rollback hiển thị khi QA chặn OK, admin và guest charts. Không có test còn lỗi.
- Backend: 16 test PASS trong NativeCaseTicketLinksTest, ReportMetricsTest và AdminOverviewServiceTest; sau đó bổ sung 2 test cho liên kết QA nguồn/đồng bộ execution cũ và Fixed ở admin overview, đều PASS. Tổng 18 test khác nhau. Native tests chỉ chạy trên schema MySQL riêng `tms_demo47_test_*`, transaction rollback; không chạy test ghi trên DB sử dụng. Test đường mirror gọi trực tiếp phương thức nội bộ trong transaction test, không giả định đã kiểm thử lại toàn bộ luồng execution cũ qua HTTP.
- Vite build và Maven package PASS. `git diff --check` PASS. Không đo coverage mới, không chạy toàn bộ suite; cảnh báo bundle lớn có sẵn.
- Chrome thực, đăng nhập PM, file DEMO34: mở bằng chuột ở 1440/930/390px. `scrollLeft` trước/sau lần lượt 612/612, 1122/1122, 1626/1626; chiều rộng bảng và scrollWidth luôn 2034px, vị trí nút không đổi. Popup không tràn viewport, nút rộng 286px/cao 40px/cách 8px. Kiểm tra cả chọn Ticket và tạo Ticket; 6 QA mở không chọn được ở case OK, option tạo QA bị khóa; có filter Fixed. Không ghi dữ liệu nghiệp vụ bằng browser test.
- Đã xem ảnh desktop hẹp và mobile. Receipt/ảnh tại `var/legacy-ticket-20261121/ticket-popup-fixed-browser.json` và `ticket-popup-fixed-{1440,930,390}.png`; log kiểm tra tại `var/ticket-*-green.log`, `var/qa-mirror-green.log`, `var/ticket-ui-build.log`, `var/ticket-fixed-package.log`.
- Khởi động lại backend cục bộ bằng artifact đã kiểm tra (PID 34252, port 8080), dùng helper native hiện có do launcher mặc định thiếu rtk. Log không có ERROR sau browser check; không có migration mới.

Skill áp dụng: systematic-debugging, tdd-workflow, frontend-ui-engineering, security-and-hardening, browser-testing-with-devtools (Chrome CDP fallback), verification-before-completion. Tự review các đường ghi/quyền và phạm vi dữ liệu. Không commit, push, merge hoặc deploy. Không còn việc triển khai trong yêu cầu; đối chiếu QA cũ cần quyết định kết quả nghiệp vụ tương ứng, không tự suy diễn.
