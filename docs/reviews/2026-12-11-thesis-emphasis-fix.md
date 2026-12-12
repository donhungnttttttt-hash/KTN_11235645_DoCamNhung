# Sửa lỗi đậm/nghiêng lan sang đoạn rút gọn — 11/12/2026

Nguyên nhân được tái hiện: `Report.replace` đưa toàn bộ nội dung mới vào run đầu của đoạn cũ, nên mô tả kế thừa định dạng đậm/nghiêng của nhãn. Kiểm tra trước sửa với đoạn SyHub thất bại đúng lỗi; sau sửa kiểm tra đạt. Công cụ thay nội dung nay tách nhãn nhấn và diễn giải thường khi nguồn là đoạn có nhãn + nội dung.

Đã sửa trực tiếp bản `FINAL_A_rut_gon.docx` và xuất lại PDF: khôi phục định dạng 21 đoạn theo nguồn, chỉ giữ đậm hoặc đậm/nghiêng ở nhãn. Bản đầy đủ được rà soát, không bị lỗi lan định dạng này và không thay đổi. Có bản sao trước sửa tại thư mục `backup-dinh-dang-20261211-092141`.

Kiểm chứng:21/21 phần diễn giải không đậm/nghiêng; toàn bộ chữ ngoài mục lục giữ nguyên; các phần ZIP ngoài document.xml không đổi ở bước sửa. PDF trang vật lý21/số in11 hiển thị phần “cổng tự phục vụ…” bằng TimesNewRomanPSMT thường, đã xem trực tiếp. Tài liệu tham khảo vẫn số in92/mục lục92;150/150 mục lục đúng. Kiểm tra bảo toàn hình, bảng,207 trường dữ liệu, Lời nói đầu/Kết luận và bố cục đều đạt. Chỉ sửa định dạng, không sửa nghiệp vụ hoặc hình.

Skills: systematic-debugging, verification-before-completion. Bằng chứng tại `var/thesis-format-20261211`; kiểm tra chính dùng lại `var/thesis-a-final-20261211`. Không sửa app/database, không commit/push.
