# Lựa chọn môi trường và version của đợt kiểm thử

Ngày cập nhật: 12/12/2026.

`PUT /api/v1/projects/{projectId}/features/{id}/catalogue-selection` nhận JSON `{ "expectedVersion": 3, "environmentId": 7, "testVersionId": 8 }`. Hai ID có thể null; ID khác null phải là mục chưa xóa thuộc chính dự án và đợt này. expectedVersion là lock version của đợt. Chỉ ADMIN hoặc PM của dự án được ghi, có CSRF và kiểm tra dự án/đợt chưa lưu trữ. Xung đột version trả 409; lựa chọn không khả dụng trả 422. Ghi trong một transaction và lưu project audit.

GET chi tiết và danh sách đợt bổ sung `selectedEnvironmentId`, `selectedEnvironmentName`, `selectedTestVersionId`, `selectedTestVersionName`. PUT trả thông tin đợt cùng version mới. Lựa chọn cấp đợt tách khỏi môi trường/version kết quả từng case; không cập nhật hàng loạt kết quả hoặc lịch sử kiểm thử.

Dropdown khôi phục giá trị từ server, lưu khi chọn hoặc thêm mục mới, giữ giá trị trước và hiện lỗi nếu lưu thất bại. Xóa mục đang được chọn sẽ bỏ tham chiếu cấp đợt và tăng lock version; dữ liệu thực thi cũ được giữ. Cột Môi trường / server hiển thị môi trường đã chọn và dòng Version; nếu chưa chọn môi trường, dùng trường environment cũ để tương thích dữ liệu hiện có.

Migration tiếp nối V53 thêm hai cột nullable và khóa ngoại gộp bảo đảm đúng project/feature. Không sửa migration cũ hoặc tự chọn giá trị cho các đợt hiện có.

API chi tiết tài liệu cũng trả `document.selectedEnvironmentId`; ô Môi trường áp dụng dùng mục này làm mặc định khi mở file. Đây là lựa chọn cho lần ghi kết quả tiếp theo, không phải thao tác ghi đè môi trường của mọi case khi đọc tài liệu.
