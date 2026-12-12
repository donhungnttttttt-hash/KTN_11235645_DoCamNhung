# Import Excel ở lại danh sách file — 12/12/2026

Theo yêu cầu người dùng, sau khi import thành công trong Đợt kiểm thử, đóng dialog và cập nhật danh sách file thay vì tự gọi onOpenDocument. Reset về trang đầu, file đang hoạt động và tìm kiếm trống để file vừa nhập không bị lọc mất. Hiện thông báo thành công; bấm tên file vẫn mở chi tiết bình thường. Áp dụng cả một/nhiều file. Nút hoàn tất khi phát hiện file đã nhập đổi nhãn thành “Về danh sách file” trong luồng Feature; luồng import cũ không đổi.

RED: test một file không thấy danh sách cập nhật; test nhiều file còn bộ lọc cũ. Sau sửa: `npm test --prefix Frontend -- --run src/app/features/testing/TestingFeaturePage.test.jsx src/app/features/test-cases/ImportExcelBatch.test.jsx src/app/features/test-cases/ExcelImportPreview.test.jsx src/app/routes/fixreports-navigation.test.jsx` PASS 49 test/4 file. Build PASS, còn cảnh báo chunk >500 kB hiện hữu. `git diff --check` PASS.

Chrome thực tế: đăng nhập PM, mở dialog, chọn file, xem trước, xác nhận nhập, dialog đóng, URL vẫn ở Feature 15 và danh sách có file mới. API preview/commit/danh sách sau nhập dùng fixture trình duyệt; không import dữ liệu thử vào database sử dụng. Script/ảnh tại `var/analysis-user-20261212/check-import-list.cjs`, `import-stays-on-list.png`.

Tự review callback, lọc/phân trang và refresh theo dependency; không đổi backend, không chạy lại backend integration suite. Coverage NOT_MEASURED. Áp dụng tdd-workflow, systematic-debugging và verification-before-completion đã đọc trong phiên. Nhánh system-design, không commit/push/merge/deploy.
