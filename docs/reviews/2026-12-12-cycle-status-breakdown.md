# Kết quả từng đợt và bộ lọc thành viên

API summary bổ sung ok/ng/pending/fixed/na của từng đợt bằng SUM trên cùng phạm vi case đang tính tiến độ. Thanh tiến độ chia màu theo token kết quả hiện có; dưới thanh hiện số OK/NG/Pending/Chưa test; Fixed/NA hiện khi có. Tổng đã test và phần trăm không đổi, không gộp Fixed/NA vào OK.

Yêu cầu tiếp theo: chuyển Kỳ hoạt động vào box Case đã test theo thành viên, cả box nền xanh nhạt #ecf5f3. Giữ bộ lọc mounted trong lúc tải để không mất focus hoặc ẩn điều khiển sau mỗi lần chọn. Phạm vi tác động bộ lọc vẫn như trước.

Test RED thiếu OK trước sửa; sau sửa113 frontend reporting tests,8 backend tests PASS; production build PASS với cảnh báo chunk hiện hữu. Backend local đã khởi động lại. Chrome1920/1440/768/390 không tràn ngang. API thực: feature15 OK101/NG30/P18/Fixed1/NA9 =159; feature14 155/45/30/0/15 =245; feature13 108/30/20/0/10 =168. Nhãn UI khớp API. Script `var/analysis-user-20261212/check-analytics-status.cjs`, ảnh `analytics-status-1920.png` cùng các kích thước khác.

Skills tdd-workflow/frontend-ui-engineering/verification-before-completion đã đọc trong phiên. Coverage NOT_MEASURED. Không ghi dữ liệu kiểm thử, không migration, không commit/push/merge/deploy.
