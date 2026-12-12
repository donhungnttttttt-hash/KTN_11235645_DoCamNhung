# Sửa mật khẩu mặc định dữ liệu demo

Người dùng nhắc lại quy ước: mật khẩu mặc định demo là `@test1234`. V34 và V47 trước đây dùng giá trị khác. Đã sửa dữ liệu local bằng V51, cập nhật hướng dẫn đăng nhập và ghi quy ước vào AGENTS.md.

- Migration Java V51 nằm trong `db/demo`, chỉ được nạp khi bật dữ liệu local. Giữ nguyên các migration lịch sử V34/V47. Database mới chạy hết migration local sẽ nhận mật khẩu chuẩn.
- Nhận diện tài khoản từ audit `DEMO_SEED` của V34/V47; chỉ đổi khi hash khớp mặc định cũ. Không dựa vào tên đăng nhập và không thay mật khẩu đã tự đổi. Mỗi tài khoản có salt PBKDF2 riêng, tăng lock version, thu hồi phiên và ghi `USER_PASSWORD_RESET` với actor hệ thống.
- Migration có transaction/rollback, bảo toàn transaction do bên gọi sở hữu, không đổi quyền hoặc trạng thái khóa của tài khoản. Chạy lại không tiếp tục đổi hash/audit.
- RED: kiểm thử native thất bại do chưa có V51. GREEN: kiểm thử trong schema riêng xác nhận 19 thay đổi sau khi giữ lại một mật khẩu tự chọn, giữ tài khoản ngoài phạm vi dù dùng cùng mật khẩu cũ, giữ trạng thái khóa, 19 salt riêng, thu hồi đúng phiên, ghi audit, giữ sáu checksum nghiệp vụ và không đổi lần hai. Fixture rollback sau test, chạy được trên schema V50/V51.
- JAR package PASS. Migration-only job trên schema thử nghiệm V50 → V51 PASS; lần hai áp dụng 0 migration, validate PASS. Profile release không nạp thư mục demo; không thay policy mật khẩu của API tạo/reset tài khoản thật.
- Trước khi sửa local `tms`, đã tạo backup và snapshot riêng trong thư mục được ignore `var/legacy-ticket-20261121/`. Bản local lên V51: **19 tài khoản đổi**, **107 tài khoản giữ nguyên**. Chỉ hash và lock version thay đổi trên các tài khoản thuộc phạm vi; checksum các bảng nghiệp vụ và lịch sử Flyway qua V50 giữ nguyên. Phiên cũ của các tài khoản được đổi đã bị thu hồi.
- HTTP thực tế: `syp.demo47.pm1` và `syp.demo34.pm` đăng nhập bằng `@test1234` trả 200, `/me` xác nhận đúng PM; đã đăng xuất phiên kiểm tra. Mật khẩu mặc định V47 cũ trả 401.
- Skill: `tdd-workflow`, `security-and-hardening`, `verification-before-completion`, quy tắc Git của tác vụ trước. Review tự thực hiện; không dùng subagent.
- Không chạy toàn bộ backend suite hoặc đo coverage mới. Giữ cảnh báo Flyway về MySQL mới hơn phiên bản được kiểm chứng. Chưa commit/push. Không còn việc trong phạm vi sửa mật khẩu mặc định.
