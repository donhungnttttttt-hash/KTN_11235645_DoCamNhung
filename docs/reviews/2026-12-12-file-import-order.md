# File import mới nằm cuối — 12/12/2026

Đổi truy vấn danh sách file trong FeatureService từ ID giảm dần sang `committed_at ASC,id ASC`. File import trước nằm trên, file import mới nhất nằm cuối; ID giữ thứ tự ổn định khi thời điểm import bằng nhau. Sắp xếp trước LIMIT/OFFSET nên áp dụng trên toàn bộ danh sách, bao gồm tìm kiếm và file đã ẩn. Giữ STT, 5 file/trang và luồng import ở lại danh sách.

Skill áp dụng: tdd-workflow và verification-before-completion. Test hợp đồng truy vấn RED với thứ tự cũ cho cả file hoạt động/đã ẩn; GREEN sau sửa, kiểm tra giới hạn 5 và offset trang 2. Sửa kiểu kỳ vọng totalPages trong test từ Integer sang Long để khớp API hiện có.

`mvnw.cmd -B -ntp -Dtest=FeatureDocumentOrderTest,FeatureWorkbookImportTest,FeatureWorkbookExportTest,FeatureProgressContractTest test`: PASS 14 test, build success. Không chạy test tích hợp ghi/xóa trên database sử dụng. Coverage NOT_MEASURED.

Backend local đã khởi động lại với cấu hình phiên trước (Flyway tắt cho lần chạy này, không áp dụng migration ngoài phạm vi). Chrome/API đọc dữ liệu thật Feature 15: thứ tự ID 25,33,34,35 đúng thời điểm import tăng dần; thứ tự trên bảng khớp API và trang đầu khớp 5 phần tử đầu của toàn danh sách. Lần chạy browser đầu trùng lúc backend khởi động; lần chạy lại sau khi backend sẵn sàng PASS. Script `var/analysis-user-20261212/check-file-order.cjs`, ảnh `file-list-oldest-first.png`. Không sửa dữ liệu file. Không đổi frontend; không chạy lại frontend build. `git diff --check` PASS. Chưa commit/push/merge/deploy.
