# Khôi phục backend local sau pull — 12/12/2026

Backend đã chạy lại bằng `mvn spring-boot:run` trên `system-design` tại source `82ed09a3`. HTTP readiness và `scripts/Check-System.ps1` PASS: MySQL native 3307, Flyway V53, 50 migration thành công, không có migration thất bại. Backend được giữ chạy tại `127.0.0.1:8080`, PID 28892 ở thời điểm kiểm tra.

## Nguyên nhân xác nhận

- Lệnh người dùng dùng là `mvn spring-boot:run`. Java 21.0.9, Maven và biên dịch không lỗi.
- Source mới đổi tên nguyên nội dung `V47__qa_to_separate_bug.sql` thành `V48__qa_to_separate_bug.sql`; V47 mới thuộc bộ demo riêng.
- Database máy này đã áp dụng QA migration V47 thành công ngày 21/11. Lần chạy ngày 12/12 lúc 18:19 tạo bản ghi V48 thất bại vì thao tác tạo bảng đã tồn tại. Tái hiện lúc 18:21: `Detected failed migration to version 48 (qa to separate bug)`.
- Hai bản ghi có cùng checksum `940830780`. Đối chiếu file cũ trong commit `2f641f39` và file V48 hiện tại cho nội dung giống nhau, kể cả SQL sau chuẩn hóa xuống dòng. Bảng `ticket_qa_bug_links`, các PK/unique/FK/check, cột kết quả và FK của `ticket_commands` đã đủ; có một liên kết QA–Bug được giữ lại.
- `target/classes` còn bản SQL V47 cũ. Cấu hình local đang chọn core và hai demo SQL V20/V22, không chọn bộ Java demo V47 mới; vì vậy lỗi trực tiếp là V48 thất bại, không phải hai migration V47 cùng được resolve.

## Cách xử lý đã thực hiện

1. Tạo và kiểm SHA-256 bản sao lưu `var/mysql-native/backups/2026-12-12T11-22-27-881Z-tms.sql`, kèm manifest. Backup giữ DDL và dữ liệu nghiệp vụ; bỏ các hàng session theo script backup hiện có.
2. Chuẩn bị helper cục bộ tại `var/mysql-native/recovery-20261212/`, chỉ chấp nhận đúng server/schema, nguồn SQL, checksum, cấu trúc bảng, cấu hình locations và cặp history đã xác nhận. Bước giao dịch được thử trên bảng tạm trong schema kiểm thử có sẵn, không ghi bảng ứng dụng.
3. Trong một transaction, xóa đúng bản ghi V48 thất bại ở installed_rank 47 và đổi version/script của bản ghi QA thành công ở installed_rank 46 từ V47 sang V48. Giữ checksum, thời điểm, người thực hiện, thời gian chạy và trạng thái thành công của lần áp dụng gốc. Đây là đối soát một lần cho migration được đổi tên, không chạy `flyway repair`, không vô hiệu hóa validation, không đánh dấu một thay đổi chưa tồn tại là đã chạy.
4. Đối chiếu số hàng và checksum toàn bộ 102 bảng nghiệp vụ ngay trước/sau giao dịch: không đổi. Lưu history trước sửa và receipt cục bộ. Sao lưu rồi loại đúng file V47 thừa trong `target/classes`; không xóa cả thư mục build hoặc sửa migration nguồn.
5. Khởi động bình thường. Flyway validate rồi áp dụng V49, V50, V52, V53 thành công. V49/V50 không có hàng local khớp điều kiện; V52 thêm bảng/view liên kết case, V53 thêm hai cột lựa chọn nullable. Giữ nguyên cấu hình local và không nạp các demo khác.

## Kiểm chứng và giới hạn

- Tái hiện lỗi khởi động trước khắc phục: FAIL đúng V48. `mvn -B -ntp -DskipTests test-compile`: PASS; không phải kết quả chạy unit test Java.
- Helper khôi phục: 8 kiểm tra điều kiện bảo vệ PASS; 2 kiểm tra giao dịch MySQL trên bảng tạm trong schema kiểm thử PASS, gồm từ chối checksum bị thay. Không chạy integration test ghi/xóa vào database ứng dụng.
- Sau khởi động: 100/102 bảng cũ giữ nguyên dữ liệu. Với `testing_features`, đã đối chiếu checksum của toàn bộ cột cũ qua bảng tạm trong schema kiểm thử; hai cột mới đều NULL. Bảng liên kết bổ sung vẫn trống. Hai bảng còn lại là snapshot dashboard: scheduler hiện có thêm 2 dòng ngày và cập nhật 6 dòng đánh giá rủi ro khi backend chạy. Không báo toàn database bất biến sau khi dịch vụ nền đã hoạt động.
- HTTP readiness và system status PASS; cổng 8080 nghe ở loopback. Runtime hiện V53 vì local giữ phạm vi migration riêng, không phải bộ demo fresh V60.
- Chưa chạy lại toàn bộ hồi quy frontend/backend, browser/UAT hay đo coverage; không sửa source ứng dụng. Cảnh báo Flyway về phiên bản MySQL mới hơn phạm vi đã kiểm thử vẫn xuất hiện, không chặn startup này.
- Skill: `verification-loop` cho tái hiện/build/runtime/dữ liệu và giới hạn; `tdd-workflow` cho các điều kiện bảo vệ helper. Review tự thực hiện. Không commit/push.

## Chạy lần sau

Trong thư mục `Backend`, tiếp tục dùng `mvn spring-boot:run`. Log của instance kiểm chứng nằm tại `var/mysql-native/recovery-20261212/backend.stdout.log` và `backend.stderr.log`. Không chạy lại helper đối soát vì database đã được khôi phục.

Cập nhật theo yêu cầu tiếp theo ngày 12/12: đã tắt backend PID 28892 để người dùng tự chạy. Cổng 8080 không còn listener; trạng thái UP/PID ở trên là bằng chứng kiểm chứng trước khi tắt. Không dừng MySQL hoặc frontend.
