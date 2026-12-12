# Ẩn header trong màn test case — 12/12/2026

Theo ảnh người dùng, MainLayout không render Header trên route chi tiết tài liệu kiểm thử hợp lệ. document-focus đặt header-height và padding-top workspace về 0; bảng dùng phần chiều cao vừa giải phóng. Các trang khác vẫn render header. Không thêm nút thay thế ngoài yêu cầu.

Skill frontend-ui-engineering và tdd-workflow/verification-before-completion đã đọc trong phiên. Test RED khi header còn xuất hiện; sau sửa 66 test thuộc layouts, TestingDocumentPage và fixreports-navigation PASS. Frontend build PASS, cảnh báo chunk >500 kB hiện hữu. Chrome thực tế 1440/768/390px: header không có trong DOM, tài liệu bắt đầu ở y=0, grid vừa viewport và không tràn ngang trang; quay lại danh sách file khôi phục header. Script `var/analysis-user-20261212/check-document-header.cjs`, ảnh `document-no-header-{width}.png`. Coverage NOT_MEASURED. Không sửa backend/database. Chưa commit/push/merge/deploy.
