# DSD và xác định các bảng — TMS V47

Ngày đối chiếu: 19/11/2026. Nguồn: metadata database MySQL local tại V47 và migration trong repository. Không thay đổi schema hoặc dữ liệu nghiệp vụ.

## File sử dụng

- **TMS-DSD-V47.dbml**: mã đầy đủ để sao chép vào dbdiagram.io; 104 bảng, 998 trường, 265 khóa ngoại, chia 10 nhóm.
- **Xac-dinh-cac-bang-TMS-V47.docx**: phần báo cáo Word, tiêu đề mục 3.3.2, chú thích bảng bắt đầu từ Bảng 3.10; bốn cột theo ảnh mẫu, đầu bảng nền xanh nhạt, font Times New Roman. Có đủ 104 bảng và phụ lục giải thích view.
- **Xac-dinh-cac-bang-TMS-V47.pdf**: bản xem nhanh được xuất bằng Microsoft Word.
- **Xac-dinh-cac-bang-TMS-V47.md**: nội dung văn bản để tìm kiếm và chỉnh sửa.
- **schema-metadata.json**: cấu trúc đọc từ information_schema, không có hàng dữ liệu người dùng.
- **verification.json**: biên bản kiểm tra số lượng và đối chiếu cấu trúc.

## Dán mã vào dbdiagram.io

1. Mở `TMS-DSD-V47.dbml` bằng VS Code hoặc trình soạn thảo văn bản.
2. Chọn toàn bộ nội dung và sao chép.
3. Tạo sơ đồ mới trên dbdiagram.io, chọn DBML và dán toàn bộ mã vào vùng code. File đã là mã DBML, không dán như lệnh SQL.
4. Sắp xếp các nhóm bảng và xuất hình theo bố cục báo cáo mong muốn. Sơ đồ đầy đủ rất lớn; có thể trình bày từng nhóm ở các trang khác nhau, nhưng bản mã gốc vẫn chứa toàn bộ quan hệ.

Không đổi tên bảng/cột cho giống bảng `profile` trong ảnh: ảnh là mẫu định dạng; bảng tài khoản thực tế của hệ thống là `identity_users`, hồ sơ là `identity_profiles`.

## Phạm vi và cách đọc

Đây là **DSD vật lý đầy đủ** của hệ thống đang có, bao gồm bảng nghiệp vụ, bảng kỹ thuật, lịch sử và các bảng hỗ trợ luồng cũ. Không phải sơ đồ rút gọn hay đề xuất thiết kế lại. View `ticket_workflow_metrics` không phải bảng thứ 105 và được giải thích riêng, tránh vẽ nhầm quan hệ khóa ngoại cho view.

PK/UNIQUE/FK ghép giữ đúng tập và thứ tự các trường. DBML có đủ 482 chỉ mục/khóa chính; khóa chính một trường được khai báo trực tiếp trên trường. 100 CHECK được giữ trong ghi chú bảng, công thức của sáu cột sinh nằm trong ghi chú cột để tương thích bộ đọc DBML đang kiểm chứng. Các ràng buộc này được viết đầy đủ trong Word/Markdown; DBML không phải migration thay thế Flyway.

Chỉ nối quan hệ FK thật. Các định danh đa hình như `project_audit.entity_id` không có FK cố định không được tự nối sang một bảng tùy đoán. Kiểu dữ liệu giữ nguyên từ MySQL, không thay `varchar(36)` bằng `uuid` hoặc tự thêm UNIQUE cho email/số điện thoại.

## Kiểm chứng và giới hạn

Đã parse bằng `@dbml/core 12.1.0`; đối chiếu đủ tên bảng, trường, kiểu dữ liệu, NULL/NOT NULL, khóa chính, thứ tự khóa ghép, chỉ mục duy nhất, đầu mút FK và hành vi ON DELETE/ON UPDATE với metadata. Word có 105 bảng trình bày: 104 bảng dữ liệu và một bảng mô tả các cột của view. Nội dung từng trường được kiểm tra khớp danh sách metadata; bản PDF được render bằng Microsoft Word và kiểm tra mẫu trang.

Chưa mở sơ đồ trên tài khoản dbdiagram.io của người dùng, nên chưa xác nhận bố cục tự động trên website. Không chạy test ứng dụng vì chỉ tạo tài liệu. Không commit/push.

Skill đã dùng: `documentation-and-adrs`, `verification-before-completion`.

Cú pháp đối chiếu: [DBML chính thức](https://dbml.dbdiagram.io/docs/), [bộ đọc @dbml/core](https://dbml.dbdiagram.io/js-module/core/).
