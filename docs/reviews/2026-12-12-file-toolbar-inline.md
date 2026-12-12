# Căn hàng tìm file và thêm testcase — 12/12/2026

Chuyển nút Thêm Testcase từ cạnh tiêu đề vào thanh tìm/lọc file. Nhãn Tìm file nằm cạnh ô nhập; bộ lọc và nút thêm cùng hàng khi đủ rộng, tự xuống dòng khi hẹp. CSS chỉ áp dụng trang file trong đợt kiểm thử; giữ điều kiện quyền canManage và callback import. Bỏ CSS vị trí nút cũ không còn dùng.

Áp dụng frontend-ui-engineering và verification-before-completion. 9 TestingFeaturePage tests PASS, frontend build PASS (cảnh báo chunk >500 kB hiện hữu). Không thêm unit test cho di chuyển bố cục; dùng Chrome kiểm chứng hình học: nhãn cạnh input, tâm input/nút cùng hàng ở 1440/1024px, không tràn ngang trang tại 1440/1024/768/390/320px, ô tìm vẫn sử dụng được và nút thêm mở dialog. Script `var/analysis-user-20261212/check-file-toolbar.cjs`, ảnh `file-toolbar-{width}.png`. Coverage NOT_MEASURED. Không sửa database; chưa commit/push/merge/deploy.
