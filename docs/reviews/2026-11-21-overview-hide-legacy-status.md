# Bỏ ô Cần đối chiếu lịch sử trên Tổng quan dự án

- Yêu cầu: bỏ ô trạng thái trong ảnh người dùng cung cấp.
- `Frontend/src/app/modules/ProjectOverview.jsx:49`: không dựng nút thống kê `legacy` trong nhóm trạng thái. Giữ nguyên tổng Ticket, tỷ lệ hoàn thành, dữ liệu và các trạng thái khác. Không sửa trạng thái lưu trữ hoặc bộ lọc trên màn danh sách Ticket.
- Cập nhật regression có sẵn tại `ProjectOverview.layout.test.jsx`: khi API có 2 Ticket lịch sử, ô này không xuất hiện nhưng tổng 9 Ticket và tỷ lệ 4/9 vẫn đúng; điều hướng trạng thái còn lại hoạt động.
- Regression thất bại trước sửa, đạt sau sửa. 12/12 test trong ba file ProjectOverview đạt; build Vite đạt; `git diff --check` không lỗi. Build còn cảnh báo bundle lớn hơn 500 kB.
- Skill: frontend-ui-engineering; git-workflow-and-versioning. Không có Chrome DevTools MCP trong phiên này nên chưa quan sát trực tiếp giao diện trong trình duyệt; không đo coverage mới.
- Không thay đổi backend/database; chưa commit/push.
