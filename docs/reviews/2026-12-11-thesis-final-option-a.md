# Bản final khóa luận theo cách A — 11/12/2026

Nguồn: bản tác giả `11235645_Do_Cam_Nhung_TMS_chi_sua_muc_3_2_4.docx` và quyết định trong `Nhan_xet_chi_tiet_de_duyet.docx`. Dựng từ nguồn đã chốt, áp dụng phần sửa được duyệt; không tiếp tục các lần tự mở rộng phạm vi hình của bản final/v2 cũ.

Quyết định hiện hành: **cách A**. Lưu kết quả/ngữ cảnh/lịch sử (hoặc phiếu/case/lịch sử), tính tiến độ từ dữ liệu gốc trong cùng giao dịch, chốt thành công mới phản hồi. Lỗi ghi hoặc tính tiến độ hủy cả giao dịch. Không lưu bảng tiến độ riêng; khi xem vẫn tính từ dữ liệu hiện hành. Đồng bộ tại bảng thay đổi, mô tả BPMN, UC_06, UC_08, UC_10 và ba Sequence. Phần 3.2.4 rút còn tương tác và nhánh nghiệp vụ cơ bản, không giải thích dài về cơ chế giao dịch.

Giữ quy tắc đã duyệt: P cần QA Xác nhận spec hoặc lý do có nội dung; QA mới không tự P; QA thành Bug đóng QA gốc, tạo một Bug mã mới, liên kết mọi case và đặt NG, không qua OK; chỉ tự Fixed khi có Bug và tất cả Bug liên kết Hoàn thành; Tester vẫn chọn Fixed thủ công; P chỉ do QA tự OK khi hết QA chưa kết thúc, P có căn cứ khác phải tự đổi sau giải quyết. Bổ sung đủ 10 tổ hợp trạng thái/lý do đóng; phân biệt Chờ xác nhận, Đã xử lý chờ Tester, Không thể tái hiện có bình luận xác nhận. Không so phiên bản phần mềm retest với bản sửa.

**Giữ nguyên 35/35 hình tác giả ngoài Sequence**: đối chiếu byte ảnh, kích thước và crop với nguồn. Chỉ thay Hình 3.23–3.25, kèm draw.io/SVG/PNG/PDF. Kiểm tra thứ tự thông điệp, nét gọi/phản hồi, alt/break, nhánh loại trừ nhau, điều kiện nhiều phiếu và kết quả giao dịch; bỏ sd SQ ở góc hình. SQ3 dùng chiều rộng in phù hợp để chữ thông điệp đạt khoảng 9,1 pt.

Giới hạn hình gốc được diễn giải ngắn trong báo cáo: Hình 3.8 còn nhãn cũ ở bước DEV chưa tái hiện và nhánh quay lại xử lý; mô tả đi kèm xác định Chờ xác nhận và Sẵn sàng bắt đầu để phân công lại. Hình 3.26 giữ bản gốc; Bảng 3.17 chốt độ dài id/username/display_name là 16/36/36. Không tuyên bố đã sửa các nhãn nằm trong hình, không thay UC/BPMN/DSD.

Hai bản bàn giao tại `E:/KLTN/Diagram/Ban_final_cach_A_20261211`:

- `11235645_Do_Cam_Nhung_TMS_FINAL_A_day_du.docx` và PDF: 130 trang vật lý; Tài liệu tham khảo số in119.
- `11235645_Do_Cam_Nhung_TMS_FINAL_A_rut_gon.docx` và PDF: 103 trang vật lý; Tài liệu tham khảo số in92, mục lục92, trang vật lý102. Giữ nguyên đánh số gốc, không chèn trang trống hoặc đổi số bắt đầu để đạt mốc.

Kiểm chứng: mỗi bản150/150 mục lục khớp trang;38 hình,36 bảng đánh số liên tục;11UC;15 bảng từ điển với207 trường giữ tên/kiểu/ràng buộc/tham chiếu; đủ định nghĩa mã BR giữa hai bản. Lời nói đầu và Kết luận bản ngắn trùng nguyên văn bản đầy đủ sau sửa. Không lỗi field, không trang trống, không chữ tràn giấy;74 dòng danh mục bảng/hình kiểm tra không in đậm. Đã xem PDF các trang Sequence, bảng tài khoản, tài liệu tham khảo. Hai nguồn giữ nguyên SHA256.

Skills: documentation-and-adrs, verification-before-completion. Bằng chứng và script ở `var/thesis-a-final-20261211`; thư mục `Kiem_chung` trong bộ bàn giao chứa kết quả đối chiếu. Không sửa ứng dụng, database, migration; không chạy test ứng dụng, không đo coverage. Chưa commit/push/merge/deploy.
