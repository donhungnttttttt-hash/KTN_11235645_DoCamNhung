# Khôi phục hình tác giả — 11/12/2026

Yêu cầu mới nhất: **không được sửa hoặc vẽ lại bất kỳ hình nào của tác giả ngoài ba Sequence**. Quy tắc này thay thế phạm vi hình ở các vòng final/v2. Không lấy yêu cầu “đồng bộ logic” làm quyền thay hình khác.

Đã khôi phục13 hình từng bị thay (3.3,3.6,3.7,3.8,3.12,3.13,3.15,3.16,3.17,3.19,3.21,3.22,3.26). Đủ35 hình ngoài Sequence trong hai bản DOCX khớp byte ảnh nguồn `E:/KLTN/Diagram/11235645_Do_Cam_Nhung_TMS_chi_sua_muc_3_2_4.docx`. Giữ ảnh, kích thước và phần crop gốc; nguồn và bản v2 không bị ghi đè. Ba Sequence3.23–3.25 giữ bản hiện hành.

Tệp bàn giao tại `E:/KLTN/Diagram/Ban_khoi_phuc_hinh_goc_20261211`: Word/PDF đầy đủ, rút gọn và ghi chú đối chiếu A/B. Đây là bản khôi phục hình, **chưa phải bản đã thống nhất lại theo A**.

Đối chiếu trực tiếp hình gốc: Hình3.7 ghi lưu kết quả/cập nhật trạng thái/nhật ký/tính chỉ số trong cùng giao dịch, phù hợp cách A. A không có nghĩa lưu sẵn bảng tiến độ. Các khác biệt khác độc lập với A/B vẫn còn, ví dụ Hình3.8 gọi nhánh DEV chưa tái hiện là Không thể tái hiện trước khi Tester xác nhận; quy tắc mới gọi bước đó Chờ xác nhận. Giữ nguyên hình và nêu riêng, không tự sửa.

Người dùng đang hỏi A có khớp hình không, chưa xác nhận chuyển từ quyết định B trước đó sang A. Đã hỏi lại đúng quyết định này bằng công cụ câu hỏi bất đồng bộ. Trong lúc chờ, chỉ khôi phục hình; phần chữ và Sequence chưa đổi từ B sang A. Nếu người dùng chốt A: sửa phần chữ phụ thuộc và Sequence, giữ nguyên tất cả hình ngoài Sequence, cập nhật TOC và duy trì Tài liệu tham khảo số in92. Không tự sửa các vấn đề khác ngoài phạm vi được duyệt.

Kiểm chứng:35/35 hình tác giả,3/3 Sequence giữ nguyên,phần chữ ngoàiTOC không đổi;150/150 mục lục mỗi bản khớp trang;không lỗi field PDF;nguồnSHA không đổi. Rút gọn103 trang vật lý,tham khảo sốin92/TOC92/trangvật lý102;đầy đủ137 trang,tham khảo sốin126. Xem trực tiếp trang chứa Hình3.7 sau xuất Word. Bằng chứng ở `var/thesis-restore-20261211` và thư mục Doi_chieu trong bộ bàn giao.

Skills tiếp tục áp dụng:documentation-and-adrs,verification-before-completion. Không sửa app/database;không chạy kiểm thử ứng dụng hoặc đo coverage;không commit/push.
