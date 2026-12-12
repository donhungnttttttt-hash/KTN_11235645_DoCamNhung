# Nhungchuan: hoàn chỉnh mục 3.1.2 và cập nhật đánh số

- Trạng thái: DONE trong phạm vi tài liệu.
- Nguồn: bản người dùng tự chỉnh `E:/KLTN/Diagram/Nhungchuan.docx`, sửa lúc 22:44:14 ngày 11/12/2026; SHA256 `78c456d45d5166f7ce450c40c90ff3e1c43e3e4d3ad44ea3b230d7ee10073321`.
- Đầu ra: `E:/KLTN/Diagram/Nhungchuan.docx` và `Nhungchuan.pdf`.
- Bản trước chỉnh sửa được sao lưu tại `E:/KLTN/Diagram/Sao_luu_Nhungchuan_truoc_viet_lai_3_1_2_20261211`.

## Phạm vi thực hiện

Viết hoàn chỉnh phần 3.1.2 theo các ý người dùng giữ lại: các bên và công cụ, quy định trạng thái, hạn chế hiện tại và quy trình cải tiến. Đánh số bốn tiểu mục 3.1.2.1–3.1.2.4. Phân biệt việc cập nhật thủ công giữa các công cụ hiện tại với việc TMS thực thi các quy tắc bằng kiểm tra và đồng bộ tự động.

Chuyển Bảng 3.4 cũ thành bảy đoạn văn thường, dùng dấu gạch ngang và giữ mã HC1–HC7 để đối chiếu với bảng giải pháp. Bỏ dẫn chiếu đến Hình 3.2 cũ mà người dùng đã xóa; diễn đạt lại thao tác cập nhật lặp để không dựa vào số lần ghi trên sơ đồ đã bỏ. Phần hạn chế nằm tại mục 3.1.2.3, trang in 27.

Giữ nguyên các hình còn lại; không khôi phục hai sơ đồ và tiểu mục người dùng đã xóa. Giữ trường SEQ động: chương 3 có 44 bảng, 30 hình; toàn báo cáo có 46 chú thích bảng và 36 chú thích hình. Bảng cải tiến cũ 3.5 trở thành 3.4. Cập nhật các dẫn chiếu trong 3.1.2 và cả ba mục lục bằng Microsoft Word. Giữ tiêu đề sáu giai đoạn cùng trang với hình tương ứng.

Các đề xuất trong báo cáo rà soát nội dung riêng trước đây vẫn chưa được áp dụng ngoài phạm vi được yêu cầu lần này.

## Kiểm chứng

- Skill áp dụng: `verification-before-completion`.
- Đối chiếu bản Word xuất cuối với nội dung sửa đã chuẩn bị: đạt.
- Văn bản ngoài 3.1.2 không đổi, ngoại trừ số chú thích bảng và hình.
- Toàn bộ 47 bảng còn lại giữ nguyên nội dung, bao gồm 26 bảng dữ liệu chi tiết.
- 39 phần ảnh nhúng giữ nguyên từng byte; kích thước hiển thị và vùng cắt giữ nguyên.
- Định nghĩa style, lề, kiểu đánh số trang giữ nguyên; hai bìa có ảnh render giống bản trước.
- Các đoạn HC dùng chữ thường cỡ 13, Times New Roman, giãn dòng Multiple 1.3; Word kế thừa các thuộc tính trùng với style Normal.
- Kiểm tra thứ tự tiêu đề, bảng và hình liên tục; các dẫn chiếu còn hiệu lực.
- 158/158 mục trong ba mục lục có liên kết và số trang khớp vị trí thực tế; không có lỗi trường.
- PDF 107 trang vật lý; Kết luận trang in 93, Tài liệu tham khảo trang in 96, Phụ lục trang in 97.
- Không có trang trắng hoặc văn bản vượt lề; đã xem bản render mục 3.1.2 và trang mục lục liên quan.
- SHA256 nguồn được kiểm tra trước khi bàn giao, không phát hiện chỉnh sửa đồng thời. Bản Word/PDF bàn giao khớp bản đã kiểm chứng.

Bằng chứng tại `var/nhungchuan-312-20261211`: snapshot nguồn, changes.json, verification.json, kết quả kiểm tra mục lục, PDF và ảnh render, delivery.json.

SHA256 Word: `9a84b70ed028779b1d23c8022e026f066bdbbc8f235ed157fd15ba664f62a3c0`.

SHA256 PDF: `f57aa7199946fd0cadc81c99e7dcfa112ca74b5a7f180d5aeb1775683e4def05`.

Không sửa hoặc kiểm thử ứng dụng/database. Không commit/push. Không còn công việc bắt buộc trong yêu cầu này.
