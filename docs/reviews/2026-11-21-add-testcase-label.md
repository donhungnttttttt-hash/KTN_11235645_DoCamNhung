# Đổi nhãn nút thêm testcase

Cập nhật theo yêu cầu tiếp theo: nhãn “Thêm Testcase”, thêm icon `Plus` cỡ 16 ở trước chữ; icon trang trí có `aria-hidden`. Kiểm thử quyền chỉ đọc cập nhật theo nhãn mới.

- Trạng thái: DONE.
- Yêu cầu: đổi nút “Nhập Excel” trong màn chi tiết đợt kiểm thử thành “Thêm testcase”.
- Đã sửa nhãn trong `TestingFeaturePage.jsx` và cập nhật tên nút trong kiểm thử quyền chỉ đọc. Giữ nguyên handler mở hộp thoại và điều kiện phân quyền.
- Kiểm chứng: `npm.cmd --prefix Frontend test -- src/app/features/testing/TestingReadOnly.test.jsx` — 1/1 PASS. Kiểm tra diff giới hạn ở nhãn nút và tên truy vấn kiểm thử.
- Skill: git-workflow-and-versioning; verification-before-completion.
- Không đo lại coverage; chưa kiểm tra trình duyệt. Không commit/push. Không còn việc cần làm trong phạm vi đổi nhãn.
