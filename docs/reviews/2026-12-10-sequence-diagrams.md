# Rà soát ba Sequence Diagram và báo cáo khóa luận — 10/12/2026

> Bản ghi lịch sử, đã được thay thế bởi [bản bàn giao giới hạn mục 3.2.4](2026-12-10-sequence-diagrams-final.md). Quy tắc nhiều Bug, Pending và QA chuyển Bug đã được chốt. Bản hiện hành giữ nguyên mọi nội dung ngoài 3.2.4; các thay đổi UC_06 và đề xuất toàn báo cáo không được áp dụng.

Đã tạo bộ tài liệu để chủ đề tài rà soát. Trạng thái IN_REVIEW vì quy tắc tổng hợp nhiều Bug trên một case chưa được xác nhận; không tự đặt quy tắc mới hoặc sửa ứng dụng.

## Phạm vi và nguồn

- Báo cáo nguồn: `E:/KLTN/Diagram/11235645_Do_Cam_Nhung_TMScuoi.docx`; SQ1–SQ3 trong cùng thư mục.
- Mẫu bố cục: mục 3.2.3 của báo cáo Nguyễn Thị Huyền, file `11235593_...docx` tại `E:/KLTN`.
- Bốn quy tắc người dùng xác nhận: không so phiên bản retest với bản sửa; Tester chọn Fixed thủ công được; tạo QA không tự gán P, chuyển P thủ công cần QA Xác nhận spec hoặc lý do tạm hoãn; tiến độ tính từ dữ liệu gốc khi xem.
- Đối chiếu `FeatureService`, `TestDocumentService`, `CaseResultRules`, `FeatureIssueService`, `TicketCommands`, `TicketWorkflow`, `ReportMetrics`, `ResultCycleButton` và các migration liên quan.
- Ký pháp tham khảo [OMG UML 2.5.1](https://www.omg.org/spec/UML/2.5.1) và phần Interactions của [OMG UML Superstructure/ISO 19505-2](https://www.omg.org/spec/UML/ISO/19505-2/PDF).

## Kết quả

- SQ1: điều kiện P và OK, Fixed thủ công; giao dịch lưu tách khỏi lượt đọc/tính tiến độ.
- SQ2: tạo phiếu không tự đổi case; bỏ hàng đợi đồng bộ ngoài và diễn đạt khóa ngoại hai chiều; bổ sung validation/chống lặp.
- SQ3: bỏ so phiên bản phần mềm; phân biệt Đã xử lý với Đã sửa; ánh xạ cơ bản P→OK, NG→Fixed, NG→NA có kiểm tra điều kiện liên kết; actor theo quyền đóng từng loại phiếu.
- Dùng đường sống, lời gọi/phản hồi, self-message, alt/opt/break. Không dùng “giao dịch nguyên tử” làm toán tử UML tự đặt. `else` là nhánh bù; break phủ đủ bốn đường sống.
- Mục 3.2.4 trình bày theo mẫu: hình/chú thích, giới thiệu UC, đối tượng, bốn giai đoạn. Times New Roman 13pt, giãn dòng 1,3; tiêu đề giai đoạn nghiêng, danh sách gạch ngang. Chú thích giữ Heading 5 và số 3.23–3.25.
- Sửa bốn câu trực tiếp mâu thuẫn ở bảng UC_06; giữ phần thân báo cáo ngoài mục 3.2.4 và bảng này. Không ghi đè bản gốc đang mở trong Word.

## Bàn giao ngoài repository

- `E:/KLTN/Diagram/11235645_Do_Cam_Nhung_TMS_hoan_thien_Sequence.docx` và PDF cùng tên: 124 trang; mục 3.2.4 ở trang in 75–83.
- `E:/KLTN/Diagram/Nhan_xet_3_so_do_Sequence.docx` và PDF: nhận xét 5 trang, phân biệt quy tắc thiết kế và code đã có.
- Ba `SQ*.drawio.xml` tại thư mục Diagram đã cập nhật; `Sequence-hoan-thien` có .drawio, SVG, PNG, PDF và trích mục 3.2.4 PDF 9 trang.
- Backup bốn file gốc tại `E:/KLTN/Diagram/backup-truoc-sua-20261210`.

## Kiểm chứng

- PASS: Word mở/lưu/xuất PDF; cập nhật cả ba mục lục và đối chiếu trang: Hình 3.23 ở 75, 3.24 ở 78, 3.25 ở 81. Không có lỗi bookmark/reference trong nội dung.
- PASS: DOCX ZIP/XML hợp lệ; ba ảnh nhúng khớp byte với bản xuất cuối; hình nằm trong lề, chú thích cùng trang, không trùng ID trong draw.io; hình có bản vector.
- PASS: 465 phần tử văn bản thân báo cáo ngoài mục Sequence giữ nguyên, ngoại trừ đúng bảng UC_06 đã sửa bốn câu; hash bản báo cáo gốc khớp backup.
- PASS: rà soát trực quan hình/nhánh và PDF Word; giải quyết đoạn văn bị cắt ngay sau hình bằng keep-lines, giữ chú thích cùng hình.
- Bằng chứng/script riêng: `var/sequence-review-20261210/{inspect_docs,build_diagrams,build_report,build_review,export_word,check_report,final_verify}.py`; `final-verification.json`, `word-export.json`, `word-export-review.json`, ảnh các trang liên quan.
- NOT_RUN: test nghiệp vụ/runtime/backend/frontend vì chỉ sửa tài liệu. Coverage NOT_MEASURED. Không dùng kiểm tra tài liệu để kết luận chức năng nghiệp vụ đã đạt.

## Chênh lệch cần theo dõi

1. Chưa tìm thấy đầy đủ điều kiện P trong đường ghi kết quả hiện tại.
2. Chưa tìm thấy cập nhật `import_rows.result_status` trong đường đóng Ticket của `TicketCommands.execute`; SQ3 là thiết kế nghiệp vụ cần có, không phải bằng chứng code đã triển khai.
3. TC01 trong báo cáo ghi đồng bộ case là Đạt: cần đối chiếu lại commit/môi trường/test evidence. Không tự sửa trạng thái kết quả kiểm thử dựa trên suy đoán.
4. Nhiều Bug trên cùng case: chưa chốt có phải chờ mọi Bug kết thúc và cách xử lý các lý do đóng khác nhau. Đã gửi câu hỏi; không coi im lặng là phê duyệt. Sơ đồ/thuyết minh nêu giới hạn thay vì tự gán kết quả cho mọi trường hợp.

Skill: documentation-and-adrs (đối chiếu quyết định/nghiệp vụ/code và ghi giới hạn), verification-before-completion (kiểm tra file, Word/PDF, mục lục, ảnh và bảo toàn nội dung). Rà soát do agent chính thực hiện, không phải review độc lập. Không đổi code/database, migration, commit/push/merge/deploy.
