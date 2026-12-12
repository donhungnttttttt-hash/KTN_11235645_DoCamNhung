# Nhungchuan — rút triển khai và rà soát nội dung riêng

Người dùng yêu cầu bỏ phiên bản/năm khỏi tên sơ đồ tổ chức, rút mục triển khai để bỏ trang chỉ còn hai dòng và đưa trang cuối về số 100, thay dấu gạch dài trong tài liệu tham khảo số 8, đồng thời nhận xét riêng nội dung lặp/thừa. Không áp dụng các đề xuất rà soát vào khóa luận.

## Thay đổi đã thực hiện

- Hình 1.2 bỏ `(phiên bản 1.0, 2023)` khỏi caption; giữ dòng nguồn và các thông tin tài liệu nội bộ trong tài liệu tham khảo.
- Mục 3.5.3 rút cách diễn đạt sáu bước, bỏ câu dẫn `Quy trình triển khai gồm sáu bước:`. Giữ các thao tác, lệnh dựng gói/migration, quyền tài khoản, sao lưu, ngừng ghi, kiểm tra, bàn giao và điều kiện tích hợp.
- Hai dấu `—` trong tài liệu tham khảo số 8 đổi thành `-`; không thay dấu gạch dài trên toàn bài.
- Cập nhật cả ba mục lục; cập nhật Word/PDF Nhungchuan sau khi sao lưu bản trước.
- Tạo riêng `Nhan_xet_noi_dung_Nhungchuan.docx/.pdf`: 12 mục nhận xét có vị trí, dẫn chứng, đề xuất; phân biệt lặp cần thiết của đặc tả với diễn giải có thể rút. Không sửa lời nói đầu/kết luận theo nhận xét.

## Kiểm chứng

- Nguồn đầu vào SHA-256: `199751fd07300ce4bb5bcee0c67d0787d213df4709aefac1d7dc805255655161`.
- Word sau chỉnh SHA-256: `21ac164330afefb0f81cd90c1533f993d46d49f910d122b6b415983bdc4c659b`.
- So sánh toàn bộ đoạn: chỉ có các sửa đã nêu; nội dung 48 bảng giữ nguyên. 41 thành phần ảnh, kích thước khung/crop, style và lề giữ nguyên. Hai bìa PDF giống nhau từng pixel.
- 162/162 mục trong mục lục/danh mục khớp đích bằng Microsoft Word.
- Toàn bộ sáu bước và câu kết bàn giao nằm ở trang in 95. Kết luận 96–98; tài liệu tham khảo một trang 99; phụ lục 100. PDF 110 trang vật lý, khác với số in của phần nội dung.
- Không trang trắng, không từ vượt lề theo tọa độ PDF. Đã xem trang triển khai, tài liệu tham khảo và danh mục hình.
- Nhận xét riêng 7 trang, đủ R01–R12; nội dung Word khớp bản soạn, không chữ tràn lề.
- Bằng chứng/script/manifest: `var/nhungchuan-polish-20261211/`.

Skill: verification-before-completion. Không thay ứng dụng, database, logic nghiệp vụ, không commit/push/merge. Bản trước lưu trong `E:\KLTN\Diagram\Sao_luu_Nhungchuan_truoc_chinh_3_5_20261211\`.
