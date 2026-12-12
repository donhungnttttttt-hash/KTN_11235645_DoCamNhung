# Nhungchuan — bản định dạng theo các điểm đã duyệt

Tạo riêng `E:\KLTN\Diagram\Nhungchuan.docx` và `Nhungchuan.pdf` từ `TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx`. Không ghi đè nguồn. Không thay đổi ứng dụng, dữ liệu hệ thống hoặc nội dung nghiệp vụ của khóa luận.

## Phạm vi người dùng chốt

- Giữ hai bìa và lề riêng, định dạng tiêu đề lớn/danh mục, cỡ chữ tên bảng và chú thích hình.
- Ngoài bìa: lề trên/dưới/phải 2,5 cm, trái 3,5 cm; số trang ở giữa đầu trang, giữ La Mã cho phần đầu và Ả Rập bắt đầu từ 1 cho nội dung.
- Văn bản Times New Roman 13, Multiple 1,3. Đối chiếu bản Huyền: văn bản thường trước đoạn 6 pt, sau 0 pt; danh mục trước 0 pt, sau 5 pt. Hình độc lập giữ cách bố trí dòng ảnh để tránh tạo khoảng trống theo chiều cao ảnh.
- Căn giữa và đưa bảng/hình vào chiều rộng 15 cm; giữ tỉ lệ ảnh và các cỡ chữ ngoại lệ đã được duyệt.
- Sắp 12 tài liệu chung theo ABC, trình bày số thứ tự và tác giả (năm) theo mẫu mới; giữ các đường dẫn, năm, ngày truy cập và nội dung nguồn. Tác giả Việt Nam xếp theo tên, tác giả nước ngoài theo họ, tổ chức theo tên.
- Giữ METI, Myers và tình trạng nguồn hình 1.3/1.5 theo quyết định của người dùng.
- Người dùng rút lại mục 11 trong lúc thực hiện: giữ nguyên 16 mục viết tắt và thứ tự, không thêm các thuật ngữ đề xuất.

## Bằng chứng kiểm chứng

- SHA-256 nguồn: `060c9710758b365bd6096811be9874da913f8bb58c7226c4dca3940fc37c24c5`, không đổi.
- SHA-256 bản Word mới: `199751fd07300ce4bb5bcee0c67d0787d213df4709aefac1d7dc805255655161`.
- 162/162 mục trong mục lục và danh mục bảng/hình khớp số trang thực tế khi mở bằng Microsoft Word.
- 2.294 đoạn có chữ sau bìa dùng Multiple 1,3, kiểm cả kế thừa style; giữ font tiêu đề/chú thích.
- 48 bảng Word giữ nguyên toàn bộ nội dung, gồm danh mục viết tắt và 26 bảng CSDL; 47 tên bảng và 38 tên hình không đổi.
- Tất cả đoạn ngoài tài liệu tham khảo và kết quả trường mục lục giữ nguyên. Lời mở đầu/kết luận không bị viết lại.
- 41 thành phần ảnh giữ nguyên từng byte, crop không đổi; 28 khung ảnh thu tỉ lệ để vừa lề. Tắt tự nén ảnh trong Word để bảo toàn JPEG gốc.
- Hai bìa PDF so sánh ảnh raster với PDF nguồn: giống nhau từng pixel.
- PDF 111 trang vật lý; tài liệu tham khảo một trang, số in 100; phụ lục số in 101, giữ ảnh nhận xét thực tập người dùng đã chèn.
- Không trang trống, không chữ vượt vùng lề theo kiểm tọa độ từ PDF; kiểm trực quan bìa, mục lục, bảng/ảnh, CSDL, tài liệu tham khảo, phụ lục.

Skill: `verification-before-completion`. Công cụ: OOXML/lxml, Microsoft Word COM, PyMuPDF. Script và manifest ở `var/nhungchuan-20261211/` (build, verify, export, kiểm TOC). Đây là kiểm chứng tài liệu, không phải chứng nhận hành vi phần mềm. Không commit/push/merge.
