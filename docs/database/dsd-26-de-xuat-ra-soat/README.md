# DSD 26 bảng — đề xuất thu gọn độ dài

BẢN THIẾT KẾ ĐỀ XUẤT — 26 bảng chính, 304 trường. Bản này điều chỉnh độ dài của 26 trường chuỗi trên nền schema V47 để phục vụ báo cáo DSD. Theo xác nhận của người dùng, các điều chỉnh chỉ dành cho báo cáo; giữ nguyên Flyway, backend, frontend và database đang chạy. Tên bảng, trường, PK/FK, tính bắt buộc, chỉ mục và CHECK giữ như bản gốc. Chỉ vẽ 82 FK nội bộ; 16 FK tới bảng ngoài phạm vi được ghi riêng. Bản mô tả đúng database hiện tại được giữ ở ../dsd-26-v47/.

Giới hạn độ dài được lựa chọn để trình bày thiết kế trong báo cáo, không thay thế giới hạn nhập liệu của phần mềm. Căn cứ là mục đích của từng trường, luồng nhập liệu trong giao diện và các tình huống sử dụng minh họa; không phải kết quả phỏng vấn hay đo hành vi người dùng thực tế. Số liệu MAX(CHAR_LENGTH) chỉ phản ánh database local ngày 19/11/2026, phần lớn là dữ liệu demo; được dùng để đối chiếu bổ sung, không lấy làm chuẩn quyết định độ dài. Các ví dụ là minh họa sử dụng, không phải dữ liệu cá nhân được trích xuất. Không có kế hoạch áp dụng các độ dài này vào hệ thống trong phạm vi công việc này.

Giữ UUID varchar(36)/char(36), mật khẩu băm varchar(255), mã băm 64 ký tự, tên dự án và tên model thiết bị varchar(100), tên tệp varchar(255), tiêu đề Ticket varchar(300), mã nghiệp vụ/trạng thái và các khóa liên kết. Giữ nguyên các trường TEXT/JSON, bigint, tinyint(1), datetime(6); đây không phải các chuỗi có thể thu ngắn tùy ý. Họ tên được thu gọn còn 50 ký tự trên báo cáo; tên dự án/model giữ 100 để chứa tên ghép và biến thể sản phẩm. Tiêu đề Ticket 300 ký tự để chứa [đối tượng test][tệp test case][số Bug] và mô tả. Tên tệp tiếng Nhật/Việt có thể dài nên giữ 255; nội dung điều kiện, bước thực hiện và kết quả nhiều dòng giữ TEXT. Riêng các cột nội dung nhập của test_case_revisions và test_object giữ LONGTEXT theo V43 để bảo toàn nội dung ô test case. Mã máy sinh, mã trạng thái, request_key và các tham chiếu giữ nguyên để tránh tạo giới hạn không có căn cứ. Không giới hạn mật khẩu băm theo độ dài mật khẩu người dùng nhập.

## Tệp sử dụng

- `TMS-DSD-26-bang-chinh-de-xuat.dbml`: sao chép vào dbdiagram.io.
- `Xac-dinh-26-bang-chinh-TMS-de-xuat.docx`: bảng mô tả bốn cột theo mẫu, kèm phụ lục độ dài hiện tại/đề xuất.
- Bản PDF cùng tên để xem nhanh; bản Markdown để tìm kiếm.
- `length-changes.json`: từng thay đổi và thống kê tổng hợp; không chứa giá trị dữ liệu cá nhân.
- `field-review.json`: kết luận giữ/thu gọn và lý do cho cả 304 trường thuộc 26 bảng.
- `verification.json`: kết quả kiểm tra tệp.

## Căn cứ đối chiếu cách nhập liệu (chỉ đọc)

- `Frontend/src/app/features/work-items/FeatureIssueForm.jsx:78`: tiêu đề Ticket nhập một dòng; các trường tần suất, môi trường, thiết bị tại dòng 83; phiên bản lấy từ case hoặc nhập tay tại dòng 84.
- `Frontend/src/app/features/work-items/FeatureIssueDetail.jsx:92`: nội dung hiện tượng, bước và kết quả được trình bày riêng; không cần dồn vào các trường nhãn ngắn.

- `Backend/src/main/java/vn/syp/tms/identity/IdentityDtos.java`: regex username tối đa 64; bản đề xuất 50 cần sửa regex và thông báo.
- `Backend/src/main/java/vn/syp/tms/feature/FeatureDtos.java`: tên 255, môi trường 1000, mô tả 4000 hiện tại.
- `Backend/src/main/java/vn/syp/tms/workitem/FeatureIssueDtos.java`: frequency/environment/device 1000 và phiên bản nhập tay 255.
- `Backend/src/main/java/vn/syp/tms/workitem/WorkItemDtos.java`: lý do tạo Bug độc lập 1000.
- `Backend/src/main/java/vn/syp/tms/admin/DeviceInventoryDtos.java`: serial 100, phiên bản OS 50, ghi chú 1000.
- `Backend/src/main/java/vn/syp/tms/reporting/ManagementReportDtos.java`: tiêu đề báo cáo 255.
- `Backend/src/main/java/vn/syp/tms/testcase/TestCaseWorkbook.java:69`: tên sheet lấy từ workbook, đối chiếu giới hạn 31 ký tự tại [Microsoft Support](https://support.microsoft.com/en-us/excel/rename-a-worksheet).
- `Backend/src/main/resources/db/migration/V43__preserve_test_case_cell_content.sql:3`: bảo toàn nội dung test case bằng LONGTEXT; giữ nguyên.

Chỉ thu gọn các trường nhập mô tả trên báo cáo, không đổi kiểu các đầu FK. Giữ cả cột sinh `active_name` đồng bộ với `name`; giữ `test_version_name` đồng bộ tên phiên bản; giữ `published_title` đồng bộ tiêu đề báo cáo. Người dùng đã xác nhận giữ nguyên toàn bộ hệ thống thực tế. Các giới hạn backend liệt kê ở trên là hiện trạng, không phải danh sách việc cần sửa.

Skill áp dụng: documentation-and-adrs (phân biệt đề xuất với hiện trạng), verification-before-completion (đối chiếu DBML/Word/metadata). Không thay đổi ứng dụng hoặc chạy migration.
