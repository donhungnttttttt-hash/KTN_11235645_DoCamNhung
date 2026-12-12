# Sequence Diagram và nhận xét để duyệt — 10/12/2026

DONE trong phạm vi tài liệu được phép. Yêu cầu mới nhất giới hạn chỉnh sửa **chỉ mục 3.2.4**; những lỗi ở phần còn lại phải liệt kê để chủ đề tài duyệt trước. Không tiếp tục áp dụng các bản thử sửa toàn báo cáo.

## Quy tắc đã chốt

- Không so phiên bản kiểm thử lại với phiên bản bản sửa. Phân biệt với phiên bản bản ghi phục vụ chống cập nhật đồng thời.
- Tester được chọn Fixed thủ công.
- Tạo QA không tự đặt P. Chọn P cần QA ở Xác nhận spec **hoặc** lý do tạm hoãn có nội dung; thiếu cả hai thì từ chối.
- P chỉ do QA: chỉ tự OK khi không còn QA chưa kết thúc và không có căn cứ tạm hoãn khác. P do căn cứ khác cần giải quyết căn cứ rồi để người dùng tự đổi; không tự đổi chỉ vì xóa lý do.
- **Chuyển QA thành Bug** sau khi khách xác nhận là lỗi: đóng QA gốc, tạo Bug mã mới, liên kết Bug mới với case, **case P chuyển NG**. Không xét QA vừa đóng để tự OK; không có bước trung gian OK. Các cập nhật hoàn tất cùng một giao dịch.
- Chỉ tự Fixed khi tập Bug không rỗng và tất cả đều Đóng – Đã sửa. Đóng – Đã xử lý còn chờ xác nhận; lý do đóng khác không đủ. Kiểm tra riêng từng case, gồm tham chiếu nguồn và liên kết bổ sung.
- Tiến độ tính trực tiếp từ dữ liệu gốc khi xem; lỗi đọc tiến độ không hủy kết quả đã lưu thành công.
- Không suy ra toàn case NA chỉ từ một Bug Không xử lý khi còn các Bug khác chưa được kết luận.

## Bàn giao

- Nguồn giữ nguyên: `E:/KLTN/Diagram/11235645_Do_Cam_Nhung_TMScuoi.docx`.
- `11235645_Do_Cam_Nhung_TMS_chi_sua_muc_3_2_4.docx` và PDF trong cùng thư mục: 124 trang; mục 3.2.4 ở trang in 75–83. Chỉ thay section này và cập nhật mục lục tự sinh, không sửa cả bảng UC_06.
- `Nhan_xet_chi_tiet_de_duyet.docx` và PDF: 38 nhận xét, 15 trang; vị trí, trích đoạn, vấn đề, căn cứ và đề xuất để duyệt. Phân biệt lỗi xác định, chênh lệch code, điểm cần bằng chứng và đề xuất trình bày. Có thêm 15 vị trí lỗi chữ để tìm nhanh.
- Ba `SQ*.drawio.xml` cập nhật; `Sequence-hoan-thien` có draw.io/SVG/PNG/PDF và bản trích mục 3.2.4 PDF 9 trang.
- Các bản thử toàn báo cáo, bộ hình đề xuất ngoài Sequence và bản giao cũ chuyển vào `nhap_chua_duyet_ngoai_3_2_4`, có ghi chú chưa duyệt. Giữ nguyên hai thư mục backup.

## Kiểm chứng

- PASS trước Word: 768 phần tử XML ngoài section được giữ nguyên khi tạo từ nguồn; không còn bốn chỉnh sửa UC_06 của bản giao trước.
- PASS sau Word: 612 phần tử ngoài section, không tính mục lục tự sinh, không khác nội dung; tham chiếu ảnh ngoài section trỏ đúng dữ liệu ảnh như nguồn. 37 ảnh nguồn giữ nguyên dữ liệu.
- PASS: hash bản gốc `3fe1c955a9714ac3b11d7b8c238df7e37011bfaf570f861398b4b12a82b29798` không đổi.
- PASS: mở/lưu/xuất bằng Word, cập nhật ba mục lục. Đối chiếu 76 dòng mục lục nội dung và 76 dòng danh mục hình/bảng với PDF; các trang đầu La Mã kiểm riêng.
- PASS: 38 hình, 38 bảng liên tục theo chương; Heading 5 cho hình, Heading 6 cho bảng. Hình 3.23/3.24/3.25 ở trang in 75/78/81.
- PASS: ZIP/XML, ba ảnh nhúng trùng byte với bản xuất, không trùng ID draw.io, tọa độ hình hợp lệ, bỏ tên `sd SQ...`. Xem trực quan SQ1–SQ3, Word PDF và tài liệu nhận xét.
- Ký pháp: lời gọi/phản hồi, đường sống, self-message, alt/opt/break; break phủ đủ đường sống; QA chuyển Bug tách khỏi đóng QA thông thường. Lỗi ghi giải thích ở thuyết minh, không tự đặt toán tử UML.
- Tham khảo [OMG UML 2.5.1](https://www.omg.org/spec/UML/2.5.1) và [OMG ISO/IEC 19505-2](https://www.omg.org/spec/UML/ISO/19505-2/PDF); bố cục mục 3.2.3 báo cáo Nguyễn Thị Huyền.

## Giới hạn và phần chưa triển khai

Đọc tĩnh TestDocumentService, CaseResultRules, FeatureIssueService, TicketCommands, TicketQaConversion, TicketWorkflow, ReportMetrics, AiAccess, AiPortfolioContext, TicketNotifications và nhật ký kiểm chứng. Chưa tìm thấy đầy đủ chốt P, đồng bộ đóng Ticket sang case và P→NG trong đường chuyển QA thành Bug đã đọc. SQ3 là thiết kế nghiệp vụ, không phải bằng chứng đã triển khai. TC05 có bằng chứng tạo Bug riêng/đóng QA nhưng chưa chứng minh yêu cầu P→NG mới.

NOT_RUN: test ứng dụng/backend/frontend/runtime. Coverage NOT_MEASURED. Không sửa code/database/migration, không commit/push/merge/deploy. Phát hiện ngoài 3.2.4 chỉ thực hiện khi người dùng yêu cầu sửa theo mã.

Skill: documentation-and-adrs; verification-before-completion. Agent chính tự rà soát, không có review độc lập hoặc sub-agent.

Bằng chứng hiện hành: `var/sequence-review-20261210/{build_diagrams,build_report,build_findings,export_word,verify_restricted}.py`, `restricted-verification.json`, `audit/findings-for-approval.json`, các ảnh `restricted-page-*`, `findings-page-*`. Script/bản kiểm chứng cũ chỉ dùng truy vết.
