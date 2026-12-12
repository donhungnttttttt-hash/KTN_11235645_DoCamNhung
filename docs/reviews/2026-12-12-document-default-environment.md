# Môi trường mặc định màn test case — 12/12/2026

API chi tiết file bổ sung document.selectedEnvironmentId từ đợt kiểm thử. Frontend khởi tạo ô Môi trường áp dụng bằng mục này nếu còn khả dụng. Lựa chọn thủ công trong màn chi tiết được giữ khi refresh cùng mặc định; nếu đợt đổi môi trường, refresh nhận mặc định mới. Không có lựa chọn hợp lệ thì dùng Giữ môi trường của case. Không đổi quy tắc version hoặc tự ghi lại context/kết quả từng case.

Test RED tái hiện hiển thị Giữ môi trường thay cho idec-test1. Sau sửa, 23 TestingDocumentPage tests PASS, gồm mặc định, bảo toàn context case, thay đổi thủ công, refresh và ID không khả dụng. 9 backend unit tests PASS; build frontend PASS với cảnh báo kích thước chunk hiện hữu. Backend local khởi động lại, không có migration mới. Chrome đọc Feature15 rồi vào chi tiết và reload đều thấy idec-test1; không phát sinh thao tác ghi dữ liệu kiểm thử. Script `var/analysis-user-20261212/check-environment-default.cjs`, ảnh `environment-default.png`.

Áp dụng tdd-workflow và verification-before-completion đã đọc trong phiên. Coverage NOT_MEASURED. Chưa commit/push/merge/deploy.
