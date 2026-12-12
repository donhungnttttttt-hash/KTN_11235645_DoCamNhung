# Đổi tên ba Đợt kiểm thử DEMO47-02 — 12/12/2026

Đã cập nhật dữ liệu local qua API PUT features bằng PM của dự án, có CSRF và expectedVersion, theo nội dung người dùng cung cấp:

| ID | Tên trước | Tên sau |
| --- | --- | --- |
| 15 | Chỉnh sửa ghi chú bảng đen | kiểm thử tiêu chuẩn 1.2.0 tháng 8 |
| 14 | Danh sách ảnh công trình | kiểm thử hồi quy ứng dụng 1.3.0 chuẩn bị cho realease tháng 9 |
| 13 | Chụp và quản lý ảnh công trình | kiểm thử ngoài ipad chuẩn bị cho realease tháng 10 |

Giữ nguyên chính tả/cách viết người dùng yêu cầu. Phạm vi dự án `TMS-DEMO47-02`. Đọc lại cả ba tài nguyên xác nhận đúng tên, version tăng một; các trường ngoài name/version/updatedAt khớp trước cập nhật. Summary metrics và số lượng Issue trước/sau trùng nhau; giữ 706 test case. Phiên PM kiểm tra đã đăng xuất.

Bằng chứng trước/sau tại `var/analysis-user-20261212/rename-before.json` và `rename-after.json`. Đây là thao tác dữ liệu được yêu cầu, không phải test ghi/xóa. Không sửa code, migration đã áp dụng, seed hoặc báo cáo Markdown đã lưu; dữ liệu đổi tên chỉ áp dụng database local hiện hành. Không commit/push. Không có kiểm thử code hoặc đo coverage vì không thay hành vi ứng dụng.
