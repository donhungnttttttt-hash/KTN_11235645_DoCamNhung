# Bản final v2 — bổ sung và thống nhất trạng thái phiếu

Trạng thái: **DONE trong phạm vi tài liệu**. Nguồn là hai bản final đã giao; không ghi đè bản trước hoặc nguồn tác giả. Không sửa ứng dụng, migration hoặc database; không commit/push. Không chạy kiểm thử ứng dụng, không đo coverage trong tác vụ tài liệu này.

## Yêu cầu và quyết định

Người dùng hỏi tác động cách B đến BPMN/Use Case và yêu cầu đủ các trạng thái theo hình. Chốt Chờ xác nhận là DEV chưa tái hiện được, cần Tester kiểm tra lại; Đóng–Không thể tái hiện cần Tester xác nhận bằng bình luận. “Chờ Tester xác nhận lại” là bước nghiệp vụ, không thêm một trạng thái lưu riêng.

- Giữ cách B đã thống nhất trong UC_06/UC_10, Hình3.7 và SQ1: chốt lưu kết quả/ngữ cảnh/lịch sử trước; yêu cầu đọc riêng tính tiến độ từ dữ liệu gốc; lỗi đọc không hủy kết quả đã lưu.
- Bảng3.3 và Hình3.3 đủ 10 tổ hợp: QA SPEC_CONFIRM, CLOSED/UNSUPPORTED, CLOSED/CONVERTED_TO_BUG; Bug NEW, IN_PROGRESS, WAITING_CONFIRM, CLOSED/PROCESSED, CLOSED/FIXED, CLOSED/CANNOT_REPRODUCE, CLOSED/WONT_FIX.
- Tester còn tái hiện: trả Bug về Sẵn sàng bắt đầu để PM DEV phân công lại; case nguồn và liên kết bổ sung về NG. Chờ xác nhận và Đóng–Đã xử lý chưa kết thúc, giữ case.
- Từ Chờ xác nhận, Tester được giao kiểm tra lại và bình luận xác nhận không thể tái hiện mới được đóng CANNOT_REPRODUCE; thiếu bình luận từ chối. Phiếu kết thúc nhưng không tự suy ra case Fixed/OK/NA.
- Các quy tắc đã chốt về nhiều Bug/QA, điều kiện P, P do căn cứ khác, QA thành Bug mới, Fixed thủ công, không so phiên bản retest/bản sửa được giữ.

## Thay đổi đồng bộ

Bảng3.3, Hình3.3, Hình3.8 và diễn giải BPMN; đặc tả UC_08/Hình3.19 (thêm BR_08-6, ngoại lệ thiếu bình luận); SQ3/Hình3.25 và diễn giải bảy nhánh; từ điển trạng thái/lý do đóng và after_json.body. DBML bổ sung CONVERTED_TO_BUG vào CHECK đã có trong migration hiện hành, ghi nơi lưu xác nhận với actor_user_id/created_at. Không tạo trường dữ liệu mới.

Hình3.2 là khảo sát luồng hiện trạng, được giữ; đoạn giới thiệu Hình3.3 phân biệt hiện trạng và TMS trả về Sẵn sàng bắt đầu trước phân công lại. Sơ đồ Use Case không dùng include/extend để thể hiện thứ tự giao dịch.

Đối chiếu chỉ đọc TicketWorkflow.java, TicketCommands.java và V48__qa_to_separate_bug.sql: xác định mã trạng thái/lý do, nhánh xác nhận và dữ liệu lịch sử. Quy tắc bình luận bắt buộc trong bản v2 là thiết kế theo yêu cầu mới; việc sửa tài liệu không chứng minh runtime đã enforce điều kiện này.

## Tệp bàn giao

`E:/KLTN/Diagram/Ban_final_20261211_v2`:

- `11235645_Do_Cam_Nhung_TMS_FINAL_v2_day_du.docx/pdf`: 137 trang vật lý, tài liệu tham khảo số in126.
- `11235645_Do_Cam_Nhung_TMS_FINAL_v2_rut_gon_92.docx/pdf`: 103 trang vật lý, tài liệu tham khảo số in92/mục lục92/trang vật lý102.
- `Ghi_chu_cap_nhat_FINAL_v2.docx/pdf`: giải thích cách B, đủ trạng thái và bảng vị trí sửa.
- `So_do`: sơ đồ chỉnh sửa được, vector/raster/PDF và DBML.
- `Doi_chieu_ky_thuat`, `delivery-manifest.json`: kết quả đối chiếu và SHA-256.

## Kiểm chứng

Skills: documentation-and-adrs, verification-before-completion.

- Xuất bằng Word riêng, cập nhật trường và 3 mục lục/danh mục; 150/150 mục mỗi bản khớp số trang đích, gồm số La Mã.
- 38 hình,36 bảng,11 UC; số đề mục/hình/bảng liên tục; không tham chiếu thiếu hình/bảng, lỗi field hoặc chữ ngoài khổ giấy.
- Đủ10 tổ hợp và mã trạng thái/lý do; điều kiện comment có ở bảng, UC08, BPMN, SQ3, dữ liệu. Không tự thêm enum cho bước chờ Tester.
- Giữ207 trường dữ liệu chi tiết/kiểu/ràng buộc, độ dài tài khoản16/36/36; DSD26 bảng/304 trường/82 FK nội bộ. Mọi định nghĩa BR trước được giữ; BR08-6 bổ sung ở cả hai bản. Kiểm tra định nghĩa có dấu hai chấm, không đếm tham chiếu “theo BR_08-6” thành định nghĩa thứ hai; mọi tham chiếu đều có định nghĩa.
- Lời nói đầu/Kết luận cả hai bản trùng bản đầy đủ đã duyệt trước vòng v2. Hai tệp nguồn và hai bản final trước giữ nguyên SHA-256.
- Hình3.7/SQ1 cách B giữ nguyên;4 hình cập nhật đúng ảnh nhúng trong hai DOCX. SQ3 có break/alt và7 nhánh, không có tên sdSQ góc trái.
- Xem trực tiếp vòng đời, BPMN, SQ3 và các trang in chứa hình mới, bảng trạng thái và trang tài liệu tham khảo92. PDF là bản phân trang đối chiếu; Word phụ thuộc môi trường mở/in.

Scripts và chứng cứ làm việc: `var/thesis-status-20261211`. Chỉ kết luận các nội dung được kiểm tra; đây không phải chứng minh hình thức toàn bộ mô hình hoặc kiểm thử triển khai.
