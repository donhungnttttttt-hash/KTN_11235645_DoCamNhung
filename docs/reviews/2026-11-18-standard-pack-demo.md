# DEMO47: năm dự án từ 13 workbook Pack tiêu chuẩn

## Phạm vi và kết quả

Yêu cầu: tạo khoảng năm dự án mẫu có các tình huống nghiệp vụ chính, một dự án hoàn thành và lưu trữ; đóng gói bằng Flyway để máy khác có cùng bộ dữ liệu ban đầu. Thực hiện trên nhánh `system-design`, nền HEAD `45c052b`. Không commit/push, không đổi stack hoặc luồng giao diện.

Đã thêm `db.demo.V47__standard_pack_projects`, 27 resource (13 bản gốc, 13 bản chuẩn hóa, một manifest), script chuẩn bị workbook và hai lớp kiểm thử. Migration độc lập với service nghiệp vụ đang phát triển; chỉ dùng JDBC, JSON và parser workbook đã đóng băng cho fixture. Hash manifest là checksum migration, từng workbook được kiểm checksum khi nạp. Không đổi V1–V46.

Đã áp dụng **một migration V47** vào MySQL local `tms` sau backup. `validate` đạt; lần chạy tiếp theo áp dụng **0 migration**. Từ 7 lên 12 dự án; tạo 14 tài khoản demo, 13 Đợt kiểm thử/tài liệu, 1.807 case và 230 ticket. Dự án 05 đã lưu trữ.

| Dự án | Tổng case | OK | NG | P | NA | Unexecuted | Ticket |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| TMS-DEMO47-01 | 539 | 0 | 0 | 0 | 0 | 539 | 0 |
| TMS-DEMO47-02 | 706 | 363 | 105 | 68 | 34 | 136 | 108 |
| TMS-DEMO47-03 | 327 | 138 | 84 | 45 | 15 | 45 | 92 |
| TMS-DEMO47-04 | 167 | 146 | 0 | 7 | 7 | 7 | 20 |
| TMS-DEMO47-05 | 68 | 68 | 0 | 0 | 0 | 0 | 10 |

Kết quả, lỗi và lịch sử là giả lập, được đánh dấu DEMO; giữ nội dung test case từ tài liệu. Không suy diễn nghiệm thu thật hoặc đồng bộ Redmine. Bộ dữ liệu bao phủ luồng hiện có phù hợp yêu cầu, không có nghĩa bao phủ mọi nhánh lỗi của toàn bộ phần mềm.

## Kiểm chứng thực thi

- RED trước implementation: workbook test đạt; native fresh test thất bại vì chưa tìm thấy V47. `Backend/target/demo47-red.log` ghi 2 test, 1 failure, 0 error/skip.
- GREEN cuối: `mvn -B -ntp '-Dtest=Demo47WorkbookTest,NativeDemo47MigrationTest' test`: **4 test, 0 failure, 0 error, 0 skip**, hoàn tất 23:57:03 ngày 18/11/2026. Log: `Backend/target/demo47-green.log`.
- Native chạy trên **ba schema cô lập**, không chạy test ghi/xóa vào `tms`: fresh local; nâng cấp V46 và kiểm rollback khi thiết bị trùng namespace; release không có demo. Sau khi nâng cấp, chạy lại không tạo dữ liệu hoặc audit trùng.
- Kiểm tra FK và số lượng, năm trạng thái test, chín tổ hợp trạng thái/lý do đóng Ticket, mọi NG có Bug, kết quả có version/môi trường/audit. Dự án lưu trữ không còn case chưa OK, ticket chưa kết thúc hoặc thiết bị chưa trả; có quyết định lưu trữ. Không tạo ADMIN mới.
- `TestDocumentService` đọc và xuất đủ 13 tài liệu; từng ô của chín cột nguồn trên 1.807 dòng được đối chiếu bản chuẩn hóa. Tải nguồn trả đúng byte; xuất bảng gồm 13 cột. Trong test này `ProjectService` kiểm quyền được mock; không coi đây là bằng chứng quyền truy cập.
- Sau nạp local, đăng nhập thật qua HTTP cho năm PM, một USER và một Khách. Đọc đủ 1.807 dòng, đủ 13 Đợt kiểm thử; đọc board, chi tiết Ticket, summary báo cáo từng dự án; USER thấy cả năm dự án; dashboard Khách trả 200. **61 response được ghi nhận trả 200**, cùng năm bản tổng hợp số case trong `var/demo47/http-smoke.json`. Các lần đăng nhập tạo session/audit; không gọi API sửa dữ liệu nghiệp vụ.
- `mvn -B -ntp -DskipTests package` đạt. Kiểm JAR có lớp V47 và đủ 27 resource giống byte bản nguồn; tổng resource 662.778 byte. Không cần Excel nguồn/Python/đường dẫn máy cũ khi chạy backend máy khác.
- `git diff --check` đạt. Không đo coverage, không chạy lại toàn bộ suite/frontend và chưa quan sát trực tiếp bố cục trên trình duyệt. Không thay đổi UI trong nhiệm vụ này.

## Bảo toàn dữ liệu

Backup trước nâng cấp: `var/demo47/before-v47.sql`, 5.109.962 byte, SHA-256 `d32e6fbe2c38e4ca24728efa50b3a6368db1efc3f043d2cc556dad03402ff17b`. Snapshot sau: `var/demo47/after-v47.sql`; biên bản đối chiếu: `var/demo47/preservation.json`.

So sánh 5.468 INSERT của snapshot cũ với snapshot mới: **0 bản ghi nghiệp vụ cũ bị mất/thay đổi**. Một dòng `spring_session` thay đổi do backend đang hoạt động; bảng phiên đăng nhập được tách khỏi kết luận bảo toàn nghiệp vụ. Không sửa mật khẩu tài khoản cũ, không đổi database đang dùng hoặc reset dữ liệu khách hàng. Việc nạp V47 dùng Flyway trực tiếp, không khởi động bootstrap/scheduler mới.

File chứa credential test, backup và script kiểm tra local nằm trong `var/demo47/`, được `.gitignore` loại khỏi Git. Script chuẩn bị workbook được ngoại lệ khỏi rule `*.py` để đi cùng resource. Ba schema test có tên riêng và guard regex; không dùng tên `tms` trong native test.

Hai vấn đề nguồn đã xử lý trên bản sao: ID trắng tại A12 của Danh sách ảnh → No 11; ID 6 lặp tại A26 của Cài đặt hiển thị → `6-R26`. Giữ nguyên bản gốc; lưu trước/sau trong manifest. Tải nguồn từ ứng dụng là bản chuẩn hóa, không tuyên bố đó là workbook người dùng nguyên trạng.

## Giới hạn và việc tiếp theo

- Flyway hiện cảnh báo MySQL 26.7 mới hơn dải phiên bản đã được thư viện kiểm chứng. Các thao tác native nêu trên thực tế đạt trên máy này; không suy rộng thành chứng nhận mọi cấu hình MySQL.
- Chưa thử trên máy vật lý thứ hai. Tính di chuyển được kiểm bằng fresh database, migration nâng cấp và resource trong JAR; profile local phải được bật, máy đích cần kết nối MySQL hợp lệ.
- Chưa commit/push theo giới hạn tác vụ. Khi chuyển qua Git, cần đưa toàn bộ migration, resource, test và tài liệu lên cùng nhau. Những chỉnh sửa demo phát sinh sau migration không tự truyền sang máy khác.
- V47/resource đã được áp dụng local: không sửa tiếp nội dung; yêu cầu bổ sung dùng migration mới.

Skill áp dụng: brainstorming (chốt năm kịch bản từ yêu cầu và code), tdd-workflow (RED/GREEN trên MySQL cô lập), git-workflow-and-versioning (giữ nhánh, không commit/push, loại credential), verification-before-completion (kiểm migration/test/HTTP/package trước kết luận).

[Hướng dẫn dữ liệu, tài khoản và chạy trên máy khác](../database/demo-v47.md).
