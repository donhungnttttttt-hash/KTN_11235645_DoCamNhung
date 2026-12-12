# Hoàn thiện bản final khóa luận — 11/12/2026

Trạng thái: **DONE trong phạm vi tài liệu**. Không sửa ứng dụng hoặc cơ sở dữ liệu; không chạy test chức năng, không đo coverage; không commit/push. Các thay đổi code có sẵn trong worktree không thuộc tác vụ này.

## Nguồn, yêu cầu và quyết định cuối

Nguồn bất biến: `E:/KLTN/Diagram/Nhan_xet_chi_tiet_de_duyet.docx` và `11235645_Do_Cam_Nhung_TMS_chi_sua_muc_3_2_4.docx`. Snapshot tại `backup-quyet-dinh-va-ban-user-20261211`; SHA trong `var/thesis-final-20261211/input-manifest.json`.

Người dùng chốt cách B và yêu cầu bản final hoàn chỉnh, nhất quán. Cập nhật UC_06, UC_10, Bảng3.5, Hình3.7, SQ1 và diễn giải SQ3: ghi kết quả/ngữ cảnh/lịch sử rồi commit; tiến độ tính bằng yêu cầu đọc riêng từ dữ liệu gốc, không lưu bảng tổng hợp. Lỗi tải tiến độ không rollback kết quả đã lưu.

Lời nói đầu và Kết luận rút gọn giữ nguyên bản đầy đủ sau các sửa được duyệt. B08 giữ id/username/display_name 16/36/36; đã đồng bộ từ điển với DSD, không sửa database.

Các quy tắc nghiệp vụ giữ theo xác nhận: P có QA Xác nhận spec HOẶC lý do; tạo QA không tự P; P chỉ do QA tự OK khi hết QA chưa kết thúc; P có căn cứ khác do người dùng tự đổi sau giải quyết căn cứ; chuyển QA thành Bug mới làm case NG, không qua OK; autoFixed cần toàn bộ Bug Đóng–Hoàn thành, manualFixed vẫn được; không so phiên bản retest và bản sửa. Gắn Bug không tự mở lại; mở lại Bug về Sẵn sàng bắt đầu làm case NG. Xét riêng từng case và mọi liên kết.

## Kết quả bàn giao

Thư mục `E:/KLTN/Diagram/Ban_final_20261211`:

- `11235645_Do_Cam_Nhung_TMS_FINAL_day_du.docx/pdf`: 136 trang PDF, Tài liệu tham khảo bắt đầu số in125.
- `11235645_Do_Cam_Nhung_TMS_FINAL_rut_gon_92.docx/pdf`: 103 trang PDF; Tài liệu tham khảo số in92, mục lục92, trang vật lý102. Không đặt lại số tại Tài liệu tham khảo.
- `Ban_giao_va_doi_chieu_FINAL.docx/pdf`: quyết định, thay đổi, kết quả và phạm vi kiểm chứng.
- `So_do`: 16 hình được đồng bộ, có draw.io/SVG/PNG/PDF; DBML cho DSD.
- `Doi_chieu_ky_thuat` và `delivery-manifest.json`: kết quả đối chiếu, lịch sử thay đổi và SHA-256 các tệp bàn giao.

Giữ các bản rà soát cũ như lịch sử; bản final thay chúng làm bản bàn giao hiện tại. Hai tệp nguồn do tác giả gửi không bị ghi đè.

## Những điểm được khép lại ở vòng final

- Tách Chờ xác nhận và Đóng–Không thể tái hiện giữa vòng đời và bảng trạng thái; thể hiện QA gốc và Bug mới là hai đối tượng.
- Sửa quan hệ Use Case dùng extend để biểu diễn thứ tự; đồng bộ các tác nhân liên quan, bổ sung AI. Lưu trữ dự án thuộc Admin theo phân quyền và ProjectLifecycleService; PM chỉ tạo Tester khi được ủy quyền riêng.
- Đồng bộ phát biểu công cụ hiện trạng: chưa có hệ thống thống nhất case–phiếu–tiến độ, tránh phủ định việc đã dùng Redmine/Testmo.
- DSD đủ 26 bảng/304 trường và 82 FK nội bộ, giữ phạm vi lựa chọn; không trình bày thành toàn bộ lược đồ triển khai. Bảng chi tiết giữ207 trường, mô tả11 bảng hỗ trợ.
- Giữ các sửa A02–A14, B07, C01–C06/C09, D01/D04–D06 đã duyệt; C01–C05 bỏ phần Kiểm thử hệ thống và hai bảng tương ứng, đổi Cài đặt triển khai3.6→3.5. B01–B04/B06 được chỉnh tối thiểu phần hình/phân quyền để đáp ứng yêu cầu final nhất quán; không đổi các nghiệp vụ trạng thái đã chốt.
- Giữ ảnh tác giả Hình1.4, chú thích SharePoint, đoạn CodeRabbit theo lựa chọn; không suy từ số liệu trích dẫn thành kết quả kiểm thử hệ thống.

## Kiểm chứng hoàn tất

Skills: `documentation-and-adrs`, `verification-before-completion`.

- Word cập nhật trường, ba mục lục/danh mục, phân trang và xuất PDF.
- `check_toc.py`:150/150 mục từng bản khớp bookmark và số trang đích, gồm số La Mã.
- `verify_documents.py`: nguồn SHA không đổi; Lời nói đầu/Kết luận trùng giữa hai bản;11UC;38hình/36bảng liên tục;16 ảnh mới đúng hash;207 trường/kiểu bảo toàn; không lỗi trường Word/PDF.
- `check_content.py`:207 trường giữ ý nghĩa ràng buộc, mặc định, tham chiếu; mọi mã BR được giữ.
- `check_final_logic.py`:13 kiểm tra nội dung trọng yếu mỗi bản đạt;DSD26/304/82;SQ1alt+opt,SQ2alt,SQ3break+alt;không còn sdSQ góc trái. Đây là kiểm tra nội dung/biểu diễn, không phải chứng minh hình thức toàn bộ nghiệp vụ.
- `verify_layout.py`:số đề mục liên tục;không tham chiếu thiếu hình/bảng;không chữ ngoài khổ giấy. Xem trực tiếp bìa,TOC,danh mục bảng,3Sequence,DSD,từ điển,tài liệu tham khảo.
- Duy trì font TNR13/giãn1,3;hình Heading5,bảng Heading6;hàng tiêu đề bảng lặp. Rút diễn đạt và khoảng đệm ô, không thu nhỏ chữ để ép trang92.

Không còn việc bắt buộc trong phạm vi bàn giao tài liệu. Các khoảng trống triển khai/runtime đã ghi ở review hệ thống trước đây không tự được đóng bởi việc hoàn thiện luận văn; các gate sprint/UAT khác giữ nguyên.
