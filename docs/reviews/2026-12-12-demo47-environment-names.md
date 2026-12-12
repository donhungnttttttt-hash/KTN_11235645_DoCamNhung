# Đổi tên môi trường DEMO47-02 — 12/12/2026

Người dùng xác nhận áp dụng cả ba đợt kiểm thử (feature ID 13, 14, 15): UAT DEMO47 → idec-test1; QA DEMO47 → idec-test4, theo thứ tự ảnh đã xác nhận trong hội thoại.

Đã cập nhật sáu bản ghi feature_test_environments (ID 7–12) trong một transaction MySQL native, giới hạn dự án TMS-DEMO47-02, kiểm tra tên cũ/số lượng và khóa bản ghi trước cập nhật. Giữ nguyên ID, không xóa/tạo lại môi trường. API hiện có chỉ thêm/xóa, không có đổi tên nên cập nhật dữ liệu trực tiếp theo yêu cầu; không bổ sung chức năng hoặc sửa migration đã áp dụng.

PASS: đọc lại đúng sáu tên; các cột khác của môi trường giữ nguyên. Toàn bộ dữ liệu test_document_case_contexts và test_document_result_executions của ba đợt trước/sau trùng nhau. Đọc API test-environments bằng tester xác nhận mỗi đợt có idec-test1 và idec-test4; phiên kiểm tra đã đăng xuất.

Snapshot trước/sau và script tại var/analysis-user-20261212/environments-before.json, environments-after.json, rename-environments.cjs. Lần đọc snapshot đầu thất bại vì chọn ORDER BY id cho bảng execution không có cột id; chưa ghi dữ liệu. Đã sửa về khóa row_id/result_version trước khi thực hiện transaction.

Phạm vi chỉ database local hiện hành. Seed, môi trường ở dự án khác, mô tả tự do và báo cáo Markdown đã lưu không đổi. Đây là thao tác cập nhật dữ liệu được người dùng yêu cầu, không phải integration test ghi/xóa. Không đổi code ứng dụng, không chạy test suite/đo coverage. Không commit/push.
