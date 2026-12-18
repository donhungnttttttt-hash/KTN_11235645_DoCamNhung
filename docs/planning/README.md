Ngày 13/12/2026 đã bổ sung [hướng dẫn kết nối AI có ảnh](../uat/Huong-dan-ket-noi-AI-TMS-co-anh.pdf) và [bản text](../uat/Huong-dan-ket-noi-AI-TMS.txt). Hướng dẫn minh họa cách lấy khóa Caheo, mở đúng file trong VS Code và kiểm tra lượt gọi từ TMS. Đã kiểm tra tài khoản PM trên cổng 5173 tới bước có thể gửi. Lượt gọi thành công trong ảnh do người dùng cung cấp. Chưa gọi model hoặc tạo báo cáo AI trong lần viết hướng dẫn.

Luồng chính ngày 13/12/2026 đã được kiểm tra trên giao diện 5173 với backend thử nghiệm riêng. [Hướng dẫn LOGIN-01](../uat/Huong-dan-luong-chinh-TMS.txt) và [bộ video, ảnh, Excel, báo cáo](../uat/TMS-LOGIN-01.zip) ghi lại cách PM giao việc, Tester nhận case và báo lỗi, Dev xử lý, Tester xác nhận rồi PM tổng hợp. Lần đầu 2 OK và 1 NG. Sau khi kiểm tra lại TC02, cả 3 case đạt và Bug đã đóng. Lỗi đăng nhập là tình huống giả lập. Chưa chạy hồi quy toàn hệ thống hoặc đo độ bao phủ.

Khôi phục backend local 12/12/2026: đã xử lý xung đột lịch sử khi QA migration V47 được đổi tên thành V48 sau pull. Backup và đối chiếu dữ liệu trước/sau; 10 kiểm tra helper/giao dịch PASS; `mvn spring-boot:run` hoạt động, health UP, native V53 theo locations local hiện có. [Nguyên nhân, xử lý và giới hạn](../reviews/2026-12-12-local-backend-migration-recovery.md). Sau kiểm chứng đã tắt backend theo yêu cầu để người dùng tự chạy, cổng 8080 trống; chưa commit/push tài liệu lần này.

Source handover 12/12/2026: all current code and repository documentation pushed to `origin/system-design`, source commit `6b23c95`. Frontend 1,521 PASS and build PASS; latest combined backend results 794 PASS/5 skips after rerunning corrected tests. [Verification and publication scope](../reviews/2026-12-12-source-push.md). Earlier not-committed/pushed notes below are historical.

Thao tác file và phân công 12/12/2026: đưa xuất/tải gốc ra danh sách file; lọc ở cột Trạng thái; sửa tên người nhận case ngoài danh sách; popup hiện phạm vi hiện tại, báo thành công và xóa ô để nhận thêm. 97 frontend, 9 backend tests, build và Chrome PASS; dữ liệu cũ không đổi. [Bằng chứng và giới hạn](../reviews/2026-12-12-file-actions-assignment.md). Chưa commit/push.

Co giãn bảng test case 12/12/2026: sửa MT & Ver tràn sang Status bằng giới hạn chiều rộng từng cột và context co theo ô. 85 test, build và Chrome 320–1440px PASS. [Bằng chứng và giới hạn](../reviews/2026-12-12-testing-grid-resize.md). Không đổi dữ liệu; chưa commit/push.

USER xem Tổng hợp & Phân tích 12/12/2026: đã mở menu, route và API đọc cho thành viên USER của dự án; quyền ghi/AI/công bố vẫn PM/ADMIN. 185 test frontend, 12 test backend, build và Chrome thực tế với tester DEMO47-02 PASS. [Bằng chứng và giới hạn](../reviews/2026-12-12-user-analysis-access.md). Chưa commit/push.

Nhungchuan TOC update 11/12/2026: main contents limited to levels 1-3; all 22 level-4 body headings retained. Word/PDF updated; 136/136 page targets verified. [Evidence](../reviews/2026-12-11-nhungchuan-toc-level3.md).

Khóa luận Nhungchuan - mục 3.1.2 (11/12/2026): hoàn chỉnh theo bản người dùng tự chỉnh, chuyển Bảng 3.4 cũ thành bảy đoạn HC1–HC7 tại trang 27; giữ nguyên các hình còn lại. Cập nhật đánh số và 158/158 mục lục; Tài liệu tham khảo trang 96, Phụ lục trang 97. Word/PDF tại `E:/KLTN/Diagram/Nhungchuan`; đã sao lưu bản trước. [Kiểm chứng](../reviews/2026-12-11-nhungchuan-section-312.md).

Khóa luận chuẩn hóa tài liệu tham khảo: `E:/KLTN/Diagram/TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx` và PDF. 12 nguồn theo mẫu [1]–[12], TLTK trang 98–99, Phụ lục trang 100; 162/162 mục lục đúng. [Kiểm chứng](../reviews/2026-12-11-thesis-bibliography.md).

Khóa luận thêm Phụ lục: `E:/KLTN/Diagram/TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx` và PDF. Tài liệu tham khảo trang 98, Phụ lục trang 99 (trống để điền); 162/162 mục lục đúng. [Kiểm chứng](../reviews/2026-12-11-thesis-appendix.md).

Khóa luận thống nhất tên TMS: `E:/KLTN/Diagram/TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx` và PDF. Rút cách gọi ở9 đoạn, chuẩn hóa dòng TMS trong danh mục; giữ đủ26 bảng và trang cuối98. [Kiểm chứng](../reviews/2026-12-11-thesis-tms-abbreviation.md).

Khóa luận cập nhật tên bảng/hình và giới thiệu TMS: `E:/KLTN/Diagram/TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx` và PDF. Đủ26 bảng, trang cuối98,161/161 mục lục đúng. [Kiểm chứng](../reviews/2026-12-11-thesis-captions-tms.md).

Khóa luận mở rộng26 bảng: `E:/KLTN/Diagram/TMS_FINAL_1112_26_bang_98_trang_bo_loi_dan.docx` và PDF. Đủ304 trường, Tài liệu tham khảo/trang cuối số98,161/161 mục lục đúng; giữ Lời nói đầu/Kết luận và hình của bản chốt. [Kiểm chứng](../reviews/2026-12-11-thesis-26-tables-98-pages.md).

Bản khóa luận người dùng chốt mới nhất: `E:/KLTN/Diagram/TMS_FINAL_1112.docx`. Đã bổ sung nguồn tác giả cho 27 sơ đồ, giữ nội dung/hình và cập nhật 150/150 mục lục đúng. [Kiểm chứng nguồn hình](../reviews/2026-12-11-thesis-figure-sources.md).

Khóa luận 11/12/2026: **DONE — bản final theo cách A, giữ hình tác giả**. Bản mới nhất tại `E:/KLTN/Diagram/Ban_final_cach_A_20261211`: Word/PDF đầy đủ và rút gọn. Lưu dữ liệu và tính tiến độ trong cùng giao dịch; không lưu bảng tổng hợp. Chỉ thay ba Sequence,35/35 hình khác khớp nguồn. Hai bản150/150 mục lục đúng; bản ngắn Tài liệu tham khảo số in92/mục lục92 (trang vật lý102); Lời nói đầu/Kết luận trùng bản đầy đủ sau sửa; id/username/display_name16/36/36. [Phạm vi và kiểm chứng](../reviews/2026-12-11-thesis-final-option-a.md). Các bản final/v2/khôi phục trước là lịch sử. Không sửa app/database; chưa commit/push. Đã sửa21 đoạn rút gọn bị lan đậm/nghiêng từ nhãn đầu câu; phần diễn giải trở về chữ thường, nội dung không đổi, mốc92 giữ nguyên. [Kiểm chứng định dạng](../reviews/2026-12-11-thesis-emphasis-fix.md).

Lịch sử — Sequence Diagram báo cáo 10–11/12/2026: DONE trong phạm vi tài liệu. Theo yêu cầu cuối, **chỉ sửa mục 3.2.4**, giữ nguyên các phần khác và lập 38 nhận xét riêng để duyệt. Chốt toàn bộ Bug Đóng–Đã sửa mới tự Fixed; phân biệt P do QA/căn cứ khác; chuyển QA thành Bug mới thì case P→NG, không tự OK. Bản bàn giao ở vòng này `E:/KLTN/Diagram/11235645_Do_Cam_Nhung_TMS_chi_sua_muc_3_2_4.docx`; bản thử sửa rộng chuyển vào thư mục nháp. Kiểm chứng Word/PDF, mục lục và bảo toàn nội dung PASS. [Bàn giao, bằng chứng và giới hạn](../reviews/2026-12-10-sequence-diagrams-final.md). Chưa sửa ứng dụng/database hoặc kiểm thử các quy tắc mới trên runtime; chưa commit/push.

Người tạo Ticket 22/11/2026: tên chữ thường và avatar ở **ô bên phải, cùng hàng Thiết bị phát hiện** trong Ghi chú bổ sung. Theo yêu cầu mới nhất, ngày tạo chuyển xuống ngay dưới tiêu đề phiếu, chữ 13px, nét thường và màu nhẹ. 29 test, build và Chrome 320–1440px PASS. [Bằng chứng và giới hạn](../reviews/2026-11-22-ticket-creator-device-row.md). Chưa commit/push.

Người phụ trách và avatar 22/11/2026: theo ảnh chỉ vị trí cuối cùng, đặt vào **ô bên phải, cùng hàng File test case** trong Ghi chú bổ sung; bỏ dòng riêng phía trên. Avatar tròn cạnh tên, chữ viết tắt khi chưa có ảnh. 51 frontend + 14 backend test trước đó; lần chỉnh vị trí chạy lại 29 test, build và Chrome 320–1440px PASS. [Bằng chứng và giới hạn](../reviews/2026-11-22-ticket-assignee-avatar.md). Chưa commit/push.

Người phụ trách Ticket 22/11/2026: ghi nhãn riêng người tạo và hiện người hiện tại trong lựa chọn giữ nguyên phân công. Vị trí tên được giao đã chuyển vào Ghi chú bổ sung theo cập nhật bên trên. [Bằng chứng ban đầu](../reviews/2026-11-22-ticket-current-assignee.md). Chưa commit/push.

Chi tiết Ticket 22/11/2026: thu gọn khoảng trống dọc ở khung, tiêu đề, người tạo, nội dung và Ghi chú bổ sung. Mẫu desktop giảm 530px nội dung cuộn; giữ cỡ chữ nội dung. 27 test, build và Chrome ở sáu kích thước 320–1440px PASS. [Bằng chứng và giới hạn](../reviews/2026-11-22-compact-ticket-detail.md). Chưa commit/push.

Ticket popup / Fixed / QA 21/11/2026: DONE. [Plan](2026-11-21-ticket-popup-fixed-qa.md), [review and evidence](../reviews/2026-11-21-ticket-popup-fixed-qa.md). 72 frontend + 18 backend tests, builds and live Chrome 1440/930/390px pass; no new migration or commit/push.

Mật khẩu demo 21/11/2026: đã đưa 19 tài khoản V34/V47 còn dùng mặc định cũ về `@test1234` bằng migration local V51; giữ nguyên 107 tài khoản và dữ liệu nghiệp vụ, thu hồi phiên liên quan. Đăng nhập PM thật đã kiểm chứng. [Bằng chứng và giới hạn](../reviews/2026-11-21-demo-default-password.md). Mật khẩu mặc định của dữ liệu demo bổ sung sau này cũng phải dùng `@test1234`. Chưa commit/push.

Bộ lọc Đợt kiểm thử 21/11/2026: thu gọn tiêu đề/thanh lọc, tự áp dụng ngày/sắp xếp/lưu trữ, tìm kiếm sau 300ms ngừng gõ; thay Áp dụng/Xóa bộ lọc bằng icon đặt lại cùng hàng. 21 test, build và fixture Chrome 320–1440px PASS. [Bằng chứng và giới hạn](../reviews/2026-11-21-auto-test-cycle-filters.md). Chưa commit/push.

Kanban 21/11/2026: tăng khung cột để chứa khoảng 9 thẻ trước khi cuộn nội bộ; thu gọn thẻ, avatar 18px và tên người phụ trách 12px, tiêu đề tối đa hai dòng. Fixture Chrome đo thẻ mẫu từ 180px còn 129px, cột mẫu chứa đủ 9 thẻ ở 320–1440px. 60 test và build PASS. [Bằng chứng và giới hạn viewport](../reviews/2026-11-21-taller-compact-kanban.md). Chưa commit/push.

Thu gọn Bảng trạng thái 21/11/2026: gộp tiêu đề/tổng Ticket và Kanban/Danh sách vào header, giảm khoảng cách bộ lọc/hướng dẫn. Fixture Chrome đo tiết kiệm khoảng 60px chiều cao ở desktop, không tràn ngang ở 320–1440px; giữ đủ lọc Danh sách. 40 test và build PASS. [Bằng chứng và giới hạn](../reviews/2026-11-21-compact-board-controls.md). Chưa commit/push.

Đối chiếu Ticket 21/11/2026: đã sửa dữ liệu của 16 Ticket DEMO34 Mobile/Web qua Flyway V49–V50: 6 Bug Chưa xử lý, 2 Bug Chờ xác nhận, 8 QA Xác nhận spec theo luồng QA hiện có. Local không còn Ticket cần đối chiếu lịch sử; giữ lịch sử/nội dung/phân công. Kiểm thử migration trên database riêng, kiểm tra dữ liệu và Chrome đạt. [Bằng chứng](../reviews/2026-11-21-legacy-ticket-reconciliation.md). Chưa commit/push.

Cỡ chữ chốt lại 21/11/2026: theo phản hồi người dùng, nội dung **14,5px**, bảng/nút **13,5–14px**, chú thích **13px**; cân lại tiêu đề và giữ menu/control vừa chữ. Chạy lại 1.464 kiểm thử, build và kiểm tra Chrome mẫu desktop/mobile đạt. [Bằng chứng và giới hạn](../reviews/2026-11-21-readable-typography.md). Không đổi backend/database; chưa commit/push.

Độ dài trường 19/11/2026: người dùng xác nhận **chỉ chỉnh báo cáo, giữ nguyên hệ thống thực tế**. [Bản rà soát mới — DSD 26 bảng](../database/dsd-26-de-xuat-ra-soat/README.md) điều chỉnh tổng cộng 26 trường chuỗi, kèm DBML/Word/PDF và đối chiếu hiện tại–đề xuất. Thêm tên hiển thị 50, mã tài sản 32, hệ điều hành 30, nhãn trạng thái 50, tên sheet Excel 31; có lý do giữ/thu gọn cho cả 304 trường. Giữ LONGTEXT nhập test case theo V43 và 82 FK. File Word cũ đang mở nên xuất thư mục mới. Không sửa code, validation hoặc database; thống kê local chỉ tham khảo.

DSD cốt lõi 19/11/2026: theo yêu cầu mới nhất, đã rút thành [26 bảng chính](../database/dsd-26-v47/README.md), 304 trường và 82 FK, kèm Word/PDF 26 trang. Ghi rõ 16 FK ngoài phạm vi; kiểm cú pháp và đối chiếu metadata đạt. Giữ các bản 35/104 bảng, không thay đổi database.

DSD rút gọn 19/11/2026: theo yêu cầu mới, đã tạo [bản 35 bảng chính](../database/dsd-core-v47/README.md), 369 trường và 101 FK, kèm Word/PDF tương ứng. Ghi rõ 13 FK ngoài phạm vi; kiểm cú pháp và đối chiếu metadata đạt. Giữ bản đầy đủ bên dưới; không thay đổi database.

DSD 19/11/2026: đã xuất DBML đầy đủ 104 bảng / 998 trường / 265 FK theo schema V47 và Word/PDF “Xác định các bảng” theo mẫu bốn cột. Đã kiểm cú pháp DBML và đối chiếu metadata; view có phụ lục riêng. [File và bằng chứng](../database/dsd-v47/README.md). Không thay đổi database, chưa commit/push.

Dữ liệu mẫu 18/11/2026: đã nạp local **V47**, tạo 5 dự án từ 13 file Pack tiêu chuẩn (1.807 case, 230 Ticket); dự án 05 hoàn thành 68/68 OK và lưu trữ. Migration và workbook đóng gói trong repository/JAR, profile local tự nạp trên máy khác. 4 test trên workbook/MySQL cô lập, đọc HTTP và package đạt; dữ liệu nghiệp vụ cũ được đối chiếu giữ nguyên sau backup. [Bằng chứng](../reviews/2026-11-18-standard-pack-demo.md), [tài khoản/hướng dẫn](../database/demo-v47.md). Chưa commit/push.

Chi tiết Ticket 15/11/2026: chỉnh sửa trực tiếp tại nội dung; gộp thông tin kiểm thử/nguồn phát hiện vào cùng khung, đổi thành **Ghi chú bổ sung**, hiển thị luôn với hai cột nhãn–giá trị và đường phân cách. Giữ bình luận gọn, avatar, xem trước MP4 và menu không bị che. Lượt cuối 171 test work-items, build và Chrome desktop/mobile PASS. [Bằng chứng và giới hạn Figma](../reviews/2026-11-15-ticket-comment-layout-video.md). Chưa commit/push.

Thuật ngữ 15/11/2026: thống nhất Feature thành Đợt kiểm thử trên giao diện và thông báo; bản Nhật dùng テストサイクル. 1.444 frontend + 17 backend test, build và Chrome PASS; local V46 không đổi. [Bằng chứng](../reviews/2026-11-15-test-cycle-labels.md). Chưa commit/push.

Nhãn giao diện 15/11/2026: thống nhất Ticket thay Issue, bỏ nút tải lại thường trực; giữ bản nháp và retry khi lỗi. 1.444 frontend + 8 backend test thực thi PASS, build PASS; local V46 không đổi. [Bằng chứng](../reviews/2026-11-15-ticket-labels-remove-reload.md). Chưa commit/push.

Danh sách dự án Admin 15/11/2026: bỏ phạm vi dự án, làm mới giao diện; thêm Mới nhất/Cũ nhất và lọc ngày tạo Việt Nam cùng hàng tìm kiếm. 233 frontend + 14 backend test, build và Chrome desktop/mobile PASS; local V46 không đổi. [Bằng chứng](../reviews/2026-11-15-admin-project-list-filters.md). Chưa commit/push.

Chọn thành viên/máy 15/11/2026: loại Admin tổng khỏi ứng viên và tổng số; 1 PM tự nhận, từ 2 PM chọn người nhận chung; bỏ khung bàn giao riêng từng máy. 1.442 frontend test, 6 backend test, build và Chrome PASS; local giữ V46. [Bằng chứng](../reviews/2026-11-15-project-member-device-selection.md). Chưa commit/push.

Bổ sung Tổng quan Admin 15/11/2026: bỏ khối Cần chú ý và danh sách Bug đã xử lý, chờ xác minh ở chi tiết dự án. 229 test Admin, build và Chrome PASS; không xóa dữ liệu. [Bằng chứng](../reviews/2026-11-15-admin-overview-charts-tablet.md).

Tổng quan Admin 15/11/2026: tiến độ đủ **11/11** dự án hoạt động; bỏ KPI/nút tải lại, thêm donut Status và bốn thanh kho Android/Tablet/iPhone/iPad với popup. V46 thêm Tablet, giữ nguyên 124 thiết bị. 12 backend + 1.439 frontend test, build, migration fresh/upgrade và Chrome desktop/mobile PASS. [Bằng chứng](../reviews/2026-11-15-admin-overview-charts-tablet.md). Chưa commit/push.

Khách/AI 15/11/2026: bỏ mục và quyền truy cập Báo cáo; AI tạo cặp Nhật–Việt cùng số liệu, đổi ngôn ngữ hiển thị ngay. 19 backend + 1.437 frontend test, build PASS; AI thật và Chrome đã xác nhận hai ngôn ngữ. Local V45, không đổi schema. [Bằng chứng](../reviews/2026-11-15-guest-ai-bilingual-no-reports.md). Chưa commit/push.

Ngôn ngữ Khách 15/11/2026: đã thêm 日本語 / Tiếng Việt, mặc định Nhật mỗi lần mở/reload; chuyển tab/dự án giữ lựa chọn. 1.434 frontend test, 4 kiểm tra báo cáo cuối, build và Chrome desktop/mobile PASS. [Bằng chứng và giới hạn](../reviews/2026-11-15-guest-japanese-vietnamese.md). Nội dung báo cáo/AI giữ nguyên văn; không đổi backend/database, chưa commit/push.

Tổng quan Khách 15/11/2026: tách sáu biểu đồ xem nhanh, không lặp nội dung các tab; biểu đồ một ngày/zero/thiếu dữ liệu có hiển thị riêng, menu cố định và chỉ nội dung cuộn. 1.425 test + build PASS, Chrome desktop/mobile đã đo cuộn độc lập. [Bằng chứng](../reviews/2026-11-15-guest-overview-charts.md). Không đổi dữ liệu/V44; chưa commit/push.

Giao di?n d? ?n 15/11/2026: ?? b? sung b?n nh?m th?ng tin T?ng quan, Kanban g?n/t?i ri?ng t?ng c?t, Chi ti?t Issue v?i b?nh lu?n thu g?n v? trang Th?m l?i ri?ng. 1.414 frontend test + 47 ki?m tra cu?i + build PASS; Chrome ri?ng ?? ki?m tra desktop/mobile. [B?ng ch?ng v? gi?i h?n](../reviews/2026-11-15-project-workspace-presentation.md). Backend V44 gi? nguy?n; ch?a commit/push.

Dữ liệu mẫu 15/11/2026: đã tạo trong dự án **Test tháng 11 ngày 15 (T11-15 / 13)**: 4 Feature/481 case từ Excel, 338 kết quả mẫu, 39 Bug/QA đủ chín cột, phân công/môi trường/version/mốc và báo cáo đã công bố cho Khách. Đã kiểm tra nội dung, tải file và quyền Khách. Bổ sung ID 164 tại A165 trên bản sao file Tạo bảng đen; giữ nguyên file gốc. [Chi tiết và bằng chứng](../reviews/2026-11-15-project-demo-data.md). Không migration/commit/push.

Dashboard Khách 15/11/2026: đã triển khai 6 mục, Đánh Giá Chi Phí theo đầu người, biểu đồ/sức khỏe/AI/thông báo và báo cáo Markdown có duyệt công bố. Bỏ khối Minh bạch từ dữ liệu. Local V44, 1.406 frontend + 42 backend test và build PASS; API hoạt động qua 5173 → 8080, dữ liệu cũ giữ nguyên. Chrome chưa kết nối nên nghiệm thu hình ảnh còn chờ; chưa commit/push. [Bằng chứng](../reviews/2026-11-15-guest-dashboard-acceptance.md).

Import Excel 15/11/2026: sửa đếm 89 case thực thay vì dòng định dạng cuối 643 của file ブック機能; bỏ trần nội dung ô 255/8.000 ký tự, giữ đúng 9 cột nhập. 48 unit + 34 native + 1.399 frontend test PASS, V43 đã nâng local sau backup và giữ dữ liệu cũ. [Bằng chứng và giới hạn](../reviews/2026-11-15-excel-actual-rows-long-cells.md). Chưa commit/push.

Môi trường/Issue 15/11/2026: API local hiện trả 200/[] đúng khi chưa có môi trường. Đã sửa tải lại nguồn Issue để điền môi trường mới của case nếu chưa chỉnh tay, giữ bản nháp khác; 1.399 frontend test và build PASS. [Điều tra và giới hạn](../reviews/2026-11-15-environment-issue-followup.md). Chưa tái hiện lại 404 trong ảnh; Chrome chưa kết nối, chưa commit/push.

Môi trường/Version 14/11/2026: đã triển khai MT & Ver độc lập với Status, danh mục dưới tiêu đề Feature, dropdown tìm/thêm ở trên, icon và xác nhận xóa file; CSS cụm Status 72px/gap6px. Frontend 1.397 test + build PASS; backend, migration và bằng chứng tại [báo cáo](../reviews/2026-11-14-case-environment-version.md). Local V42/health UP, đăng nhập và API đọc trả 200; giữ nguyên số liệu/Status sau backup. IN_REVIEW vì Chrome chưa kết nối để đo layout thật; chưa commit/push.

Xuất Excel 14/11/2026: bỏ khung 22 cột cũ, xuất đúng 9 cột nội dung + Version test/Status/Issue/Người test. File người dùng đã đối chiếu 55 case, 20 OK/35 Unexecuted; 38 unit + 28 native test PASS. Giữ ngày thực hiện trong ô Version, tải gốc nguyên byte. Backend local đã nạp artifact mới, proxy health UP, không đổi V41/dữ liệu nghiệp vụ. [Bằng chứng và giới hạn](../reviews/2026-11-14-feature-export-thirteen-columns.md). Cần bấm Xuất Excel lại; chưa commit/push, nghiệm thu Chrome còn mở.

Import file thực tế 14/11/2026: đã sửa đọc đúng 9 cột trước kiểm tra nội dung, bỏ dữ liệu cột dư và giữ ô trống. File người dùng 122 case đã qua preview/commit/read/export trên MySQL cô lập; 36 unit + 27 native + 47 frontend test PASS. Status 72 × 72 px, bằng chiều rộng Lịch sử Status. Backend local đã nạp artifact cuối, V41, proxy health UP. [Nguyên nhân, bằng chứng và giới hạn](../reviews/2026-11-14-feature-import-selected-cells.md). Chưa commit/push; Chrome visual acceptance còn mở.

Phân công file/case 14/11/2026: tự nhận vùng theo tài khoản đăng nhập, dropdown nhiều người phụ trách file độc lập với quyền xác nhận Status, chỉ hiển thị người test ban đầu, Status vuông và Issue luôn bên phải. 510 frontend + 26 native test PASS; V41 đã áp dụng local sau backup, health UP và giữ số lượng dữ liệu/Status tại thời điểm migration. [Bằng chứng và nghiệm thu còn thiếu](../reviews/2026-11-14-file-owners-self-testing.md). Chrome chưa kết nối; chưa commit/push. Đính chính import/Status cuối cùng ở checkpoint trên.

Chốt cột bảng case 14/11/2026: chỉ 9 cột Excel đã duyệt + Version test/Status/Issue/Người test; bỏ cột dư, gộp hai cột người test, bỏ ID ghim đè và làm gọn Status. Import Feature mới chỉ lấy 9 trường, mẫu Excel đúng 9 cột, giữ file gốc. 400 frontend + 34 backend test và build PASS. [Phạm vi, bằng chứng và giới hạn](../reviews/2026-11-14-testing-nine-columns.md). IN_REVIEW do chưa kết nối Chrome; runtime đã được cập nhật trong checkpoint mới phía trên, chưa commit/push. Quyết định này thay phần cột của checkpoint dưới.

Bảng case 14/11/2026: đã áp dụng bố cục spreadsheet, độ rộng cột có thể chỉnh và tách Issue thành cột riêng. Hover/click hiện danh sách cạnh phải nút; giữ version/Status/phân công hiện hành. 398 test/41 file và build PASS; coverage phạm vi sửa đã đo. [Kết quả và nghiệm thu Chrome còn thiếu](../reviews/2026-11-14-testing-spreadsheet.md). IN_REVIEW do browser access host unavailable; chưa commit/push. Ghi chú “chưa triển khai” ở checkpoint tham chiếu dưới đây mô tả lượt trước.

Backend Admin 14/11/2026: sửa cấu hình JDT giữ tên tham số trong bytecode, nguyên nhân HTTP 500 ở danh sách/tổng quan Admin. 43 controller/524 tham số có metadata; 15 test và Maven package đạt; HTTP có đăng nhập qua 8080 và 5173 trả 200, đủ 11 dự án. [Nguyên nhân, bằng chứng và giới hạn](../reviews/2026-11-14-backend-admin-500.md). Không migration/đổi dữ liệu nghiệp vụ; chưa commit/push.

Tham chiếu UI 14/11/2026: đã đọc hai mẫu người dùng chọn trên `feature/Fontend-design` tại `bd7e482`: bảng test case kiểu spreadsheet và Chi tiết công việc. [Ghi nhớ bố cục, source, màu/spacing và điểm áp dụng vào system-design](../design/2026-11-14-frontend-design-reference.md). Hoàn tất ghi nhận thiết kế; chưa sửa giao diện, chưa kiểm thử trình duyệt mới hoặc commit/push. Không thay trạng thái triển khai Arena/S11 hay quyết định phân công Ticket còn mở.

Bàn giao local 14/11/2026: người dùng yêu cầu commit/push lên `system-design`; đã đồng bộ `c745215`, giữ các thay đổi local và giải quyết conflict tài liệu. Kiểm tra mới: 459 frontend, 17 backend, Vite build và Maven package PASS. [Phạm vi, skill và giới hạn](../reviews/2026-11-14-local-source-handover.md). Phân công ticket vẫn IN_PROGRESS; mẫu Backlog chưa triển khai. Các ghi chú chưa commit/push bên dưới là checkpoint lịch sử.

Java Problems 14/11/2026: đã xử lý đúng 79 cảnh báo; JDT 388 source về 0 error/0 warning, Language Server xác nhận 11 file sạch, 51 offline + 108 native test PASS và Maven verify/package đạt. [Báo cáo, skill và giới hạn kiểm chứng](../reviews/2026-11-14-java-problems.md). Người dùng yêu cầu sửa trước rồi commit/push `system-design`; không migration/restart main.

Thiết lập local 04/11/2026: theo yêu cầu chạy backend phải tự thiết lập, đã bổ sung provisioning một lần bằng mapping riêng, chỉ bật trên profile local. Máy hiện tại có 111 tài khoản, Flyway V40; `admin`/`admin2` đã đăng nhập HTTP thành công, giữ UUID/membership, restart không đặt lại mật khẩu. 17 kiểm tra và package PASS; chưa full native regression/coverage/browser. [Báo cáo và cấu hình](../reviews/2026-11-04-local-admin-startup.md). Chưa commit/push thay đổi này.

Bàn giao Arena 04/11/2026: người dùng yêu cầu commit và push phần thay đổi đã review lên `system-design`. Đối chiếu 97 file với snapshot review: source sản phẩm không đổi; remote chưa đi trước tại bước kiểm tra. Yêu cầu này không bao gồm merge/deploy hoặc nâng main. Git và thông báo bàn giao ghi kết quả thực thi; các ghi chú chưa commit/push dưới đây là checkpoint trước yêu cầu này.

Arena03/11: triển khai AR-00–12 và bằng chứng kỹ thuật đã được ghi nhận; review toàn diff đã chấp thuận, không có Critical/Important. [Báo cáo kết quả, giới hạn và phần chưa nghiệm thu](../reviews/2026-11-03-arena-final.md). USER/Khách, TicketV39, archiveV40 và khôi phụcMonkey/file đã kiểm trên môi trường riêng; main chưa nâng, chưa commit/push hoặc kýUAT. Các mục dưới là checkpoint lịch sử.

Bàn giao source 03/11: tài khoản hợp nhất, hồ sơ/avatar và Ticket Bug/QA với migration V37–V39 đã commit `ba2ccb5` và push `origin/system-design` theo hai yêu cầu riêng của người dùng. Không merge. Những ghi chú chưa commit bên dưới là checkpoint trước yêu cầu bàn giao; quyền push lần đó không áp dụng tự động cho Arena mới.

Ticket Bug/QA 03/11 DONE: chín cột, trách nhiệm USER, bằng chứng case, bình luận/phân công/thông báo; main V39/8080 UP. Frontend1.293, backend87 hồi quy và14 tập trung, JDT374 sạch;43 kiểm tra Chrome riêng +11 main. Giữ89 bảng cũ và38 migration cũ. [Báo cáo hiện hành](../reviews/2026-11-03-ticket-workflow-implementation.md). Các checkpoint bên dưới giữ để tra lịch sử.

Hồ sơ cá nhân 03/11 DONE, đã rà lại và sửa thêm lỗi phiên đổi tên đồng thời/HTML pattern/nhãn audit. Main V38/8080 UP; admin/admin2 Chrome PASS; 1.255 frontend, 44 backend, JDT 363 source sạch. [Báo cáo hiện hành](../reviews/2026-11-03-self-profile-and-cutover.md). Không commit/push; các checkpoint cũ bên dưới giữ để tra lịch sử.

Cập nhật 03/11: U01–U10 DONE, main V37/health UP; admin/admin2 đăng nhập Chrome thành công, 81 bảng nghiệp vụ giữ nguyên. [Báo cáo](../reviews/2026-11-02-unified-user-access.md). Hồ sơ cá nhân đã chốt phạm vi, đang triển khai riêng; không commit/push. Các ghi chú bên dưới là checkpoint lịch sử.

Phân quyền02/11: thiết kế và kế hoạch U01–U10 đã được duyệt, đang triển khai Native trên system-design. Source có USER hợp Tester/Dev, PM/Guest, registry hai Admin và provision riêng. [Báo cáo kiểm chứng](../reviews/2026-11-02-unified-user-access.md); U10 IN_REVIEW: hồi quy/coverage/diễn tập bản sao đã có bằng chứng; Chrome bị dừng bởi công cụ, chưa cutover main, chưa commit/push. S11/FR-12 và Arena giữ trạng thái riêng.

Xóa version 25/10: icon hover/focus + xác nhận, soft delete giữ kết quả/lịch sử; frontend45, backend23 (9 native), build/JDT PASS. Main V36/health UP, dữ liệu cũ giữ nguyên; Arena archive dự kiến V37. [Bằng chứng và giới hạn](../reviews/2026-10-25-feature-test-versions.md). Không commit/push.

Version test 25/10: [tạo version theo Feature, lưu theo case và sửa riêng bằng dropdown](../reviews/2026-10-25-feature-test-versions.md). Frontend 246 test nhóm + 12 test tập trung cuối, backend21 (7 native), build/JDT331 và Chrome điều khiển đạt; main V35 giữ dữ liệu, không seed V34. Screenshot chưa lấy được; không commit/push. Arena archive dự kiến V37.

# Kế hoạch phát triển theo sprint

Môi trường/Version 14/11/2026: người dùng đã đồng ý thiết kế trong hội thoại, giữ một Status hiện tại và chỉ bổ sung thông tin case. [Bản thiết kế đầy đủ](../superpowers/specs/2026-11-14-case-environment-version-design.md) chờ duyệt trước bước writing-plans; gồm icon/xác nhận xóa, dropdown, metadata độc lập, lịch sử, Issue và Excel. Chưa sửa source, migration hoặc runtime cho yêu cầu này; chưa commit/push.

Bổ sung cùng ngày: form **Tạo Issue từ case** cũng hiển thị Feature hiện tại qua API context; dùng chung khối với chi tiết Issue. **91 FE + 6 backend PASS**, build/JDT sạch lỗi, Chrome xác nhận case1 thuộc Feature17/file27. Backend8080 đã cập nhật, giữ Flyway33; [bằng chứng và giới hạn](../reviews/2026-10-25-issue-current-feature.md). Không commit/push.

Issue 25/10: [hiển thị thông tin Feature hiện tại](../reviews/2026-10-25-issue-current-feature.md) đã hoàn tất phạm vi: tên, môi trường/server, mô tả; tải lại lấy dữ liệu mới và giữ nháp Issue. Frontend 89 test nhóm Issue, sau đó 22 test chi tiết cuối PASS; backend 5/5 gồm 2 MySQL native; build/JDT/Chrome đạt theo báo cáo. Main 8080 đã chạy bản sửa, giữ V33; không commit/push. S11/FR-12 giữ IN_REVIEW.

Tái phân tích Arena sau pull `a45974a`: [kết luận và tám điều chỉnh](../reviews/2026-10-25-arena-plan-reanalysis.md). Giữ luồng Feature/Bug–QA; dự kiến migration archive V37 vì V34 demo đã có; bổ sung U23–U26 về thành viên, hồ sơ/phiên, timeout AI và blocker Issue đã ẩn/xóa mềm. Kế hoạch vẫn PLANNED, S11/FR-12 IN_REVIEW. Chỉ sửa tài liệu, chưa triển khai/chạy test sản phẩm/build/browser/database/live hoặc commit/push trong lượt tái phân tích.

Thành viên 25/10: [loại thành viên hiện tại, cố định vai trò và quyền thêm của PM/ADMIN](../reviews/2026-10-25-member-selection-policy.md). ADMIN hiển thị **ADMIN · Làm PM**, giữ nguyên quyền hệ thống ADMIN. Backend 37/37, frontend 1.221/1.221 và 48 test liên quan sau chỉnh cuối PASS; Chrome xác nhận nhãn/danh sách. Main 8080 đã chạy bản mới, dữ liệu tài khoản/thành viên/Flyway V33 giữ nguyên. Chưa commit/push; S11/FR-12 vẫn IN_REVIEW. Quyết định mới thay phần cho chọn vai trò lúc thêm ở checkpoint cũ bên dưới.

Bàn giao sửa tài khoản 25/10: đã pull `9487333`, giữ thay đổi local không conflict; sửa 40 warning test profile và 2 warning test bộ lọc vừa pull. JDT 328 source sạch, frontend 1.219/1.219 và backend 50/50 cùng build đạt; [chi tiết bàn giao](../reviews/2026-10-25-admin-user-profile.md). Người dùng đã yêu cầu commit/push lên `system-design`; ghi chú chưa commit/push ngay dưới là checkpoint triển khai trước yêu cầu bàn giao.

Sửa tài khoản 25/10: [kế hoạch](2026-10-25-admin-user-profile.md), [kết quả](../reviews/2026-10-25-admin-user-profile.md). Admin sửa tên hiển thị, username và đặt lại mật khẩu; vai trò giữ nguyên. Frontend 1.218/1.218; 47 test backend liên quan không trùng gồm 8 native, build và Chrome đạt trong phạm vi ghi nhận. Backend 8080 đã chạy bản mới, giữ main V33 bằng target ở process và đối chiếu dữ liệu nguyên vẹn; chưa commit/push. S11/FR-12 vẫn IN_REVIEW.

Vai trò thành viên 25/10: [bỏ sửa vai trò, chỉ hiển thị vai trò hiện có](../reviews/2026-10-25-project-member-role-readonly.md). Đã áp dụng ở cả hai component thành viên; giữ chọn vai trò lúc thêm mới, không đổi backend hoặc dữ liệu. Frontend 1.202/1.202, build và Chrome đạt trong phạm vi này. Sau checkpoint kiểm chứng, người dùng yêu cầu commit/push phần thay đổi này lên `system-design`. Không thay trạng thái S11/FR-12 hoặc triển khai Arena.

Demo Flyway V34 ngày 25/10: [hướng dẫn và tài khoản](../database/demo-v34.md), [báo cáo kiểm chứng](../reviews/2026-10-25-complete-demo-v34.md). Theo phạm vi demo đầy đủ đã được người dùng chốt: 2 dự án, 4 Feature, 8 XLSX/80 case, 32 Issue cùng phân công, lịch sử, thiết bị và báo cáo. Giữ nguyên V1–V33/dữ liệu cũ; 4 mode MySQL cô lập, 21 test Java, 4 test Node PASS; 325 source JDT không lỗi/cảnh báo. Sửa initializer local bỏ kiểm tra cứng V12, release vẫn loại demo. Main không migration/restart; commit/push được người dùng yêu cầu. Không thay trạng thái S11/FR-12 hoặc bắt đầu Arena.

Yêu cầu bàn giao25/10: người dùng cho phép commit và push toàn bộ thay đổi hiện tại lên `system-design`, gồm sửa Java/IDE và tài liệu kế hoạch Arena. Quyền này áp dụng cho lần bàn giao hiện tại, không bao gồm merge/deploy. Các ghi chú “chưa commit/push” bên dưới mô tả thời điểm kiểm chứng trước yêu cầu này.

Sửa Java IDE 25/10 theo yêu cầu ưu tiên trước Arena: [báo cáo cảnh báo null/import và bytecode Java](../reviews/2026-10-25-java-ide-diagnostics.md). JDT quét321file từ411warning về0warning/0error; fresh Maven103/103test trong13suite và package đạt. Theo dõi lại4warning V32/V33 sau Reload Window: sửa shared Java preferences và chuyển EEA sang source package để editor đọc được; JDT LS thực tế mở cả hai file trả0diagnostic. Căn JDT về Java21, giữ nguyên các migration đã áp dụng. Không database/restart/commit/push; kế hoạch Arena chưa triển khai, S11/FR-12 vẫn IN_REVIEW.

Kế hoạch Arena 25/10: [đối chiếu bản chốt a016 và source hiện hành](../superpowers/plans/2026-10-25-arena-followup.md), [ma trận 22 ca nghiệm thu và 7 gate](2026-10-25-arena-acceptance-matrix.md). Người dùng đã xác nhận giữ luồng Feature/Bug–QA. Arena đánh giá commit `caf075a`, trong khi source hiện tại là `cde58ad`: form PM tạo Tester đã có, một số đề xuất execution/retest/inbox thuộc luồng đã nghỉ. Kế hoạch AR-00–AR-11 tách kiểm chứng hiện hành, ngoại lệ archive đã được duyệt và làm rõ Rules lịch sử. **Chỉ lập kế hoạch; chưa triển khai/chạy test/build/browser/database trong lượt này; không commit/push.** S11/FR-12 vẫn IN_REVIEW.

Bàn giao 20/10: người dùng yêu cầu commit/push `system-design` và dọn 392 thay đổi. [Phạm vi và kiểm chứng](../reviews/2026-10-20-source-evidence-handover.md): công bố 334 file ban đầu, giữ local/ignore 58 file trích xuất Word gốc hoặc bản nháp; bảo toàn source và dữ liệu. Build/contract chạy mới đạt, source khớp checkpoint 1.202 frontend/672 backend. Không merge/deploy; S11/FR-12 giữ IN_REVIEW. Các ghi chú chưa commit/push bên dưới là checkpoint lịch sử.

Báo cáo AI/màu 19/10: [AI trả văn bản vào bản soạn và đồng nhất Unexecuted xám bạc](../reviews/2026-10-19-ai-report-text-and-silver-status.md). Chuyển riêng báo cáo sang Markdown, chặn tool call và ghép multipart text; giữ lưu/chỉnh sửa như văn bản thường. Toàn bộ Unexecuted/Chưa chạy dùng #C0C0C0. Frontend 1.202/1.202, backend offline 672/672, native cô lập 4/4, build/verify đạt. Chrome main tạo được 1.360 ký tự, nút lưu bật; không lưu báo cáo kiểm thử vào main. Restart riêng 8080, V33/cấu hình giữ nguyên; không commit/push/merge/deploy. S11/FR-12 giữ IN_REVIEW; giới hạn chất lượng nội dung AI được ghi trong báo cáo.

Biểu đồ Admin 19/10: [đổi tổng thành donut và từng dự án thành cột](../reviews/2026-10-19-admin-chart-redesign.md), bảng màu nổi bật với **Chưa chạy xám bạc #C0C0C0** theo quyết định cuối. Giữ dữ liệu hiện tại và thang tỷ lệ đúng; frontend1.192/1.192, build cuối đạt, Chrome bốn chiều rộng có bằng chứng. Không backend/dữ liệu/restart/commit/push; S11/FR-12 vẫn IN_REVIEW.

Sửa đường vào Admin ngày 19/10: [đăng nhập mới từ URL dự án cũ phải vào Tổng quan hệ thống](../reviews/2026-10-19-admin-login-landing.md). Reset lựa chọn workspace khi anonymous, giữ reload có phiên và đăng nhập lại do hết phiên. RED 3 → GREEN 38 test liên quan; toàn bộ frontend 1.141/1.141 test trong 123 file và build đạt. Chrome thật xác nhận hai đường login và reload workspace. Chỉ thay AppEntry trong code sản phẩm, giữ các sửa chữa có sẵn; không commit/push. S11/FR-12 vẫn IN_REVIEW.

Rà soát điều khiển ngày 19/10: [mắt mật khẩu, nút chờ xử lý, thử lại, focus và phản hồi form](../reviews/2026-10-19-password-controls.md). Người dùng xác nhận Chrome sau tải lại còn một mắt; nguyên nhân ban đầu chưa xác định. Đã sửa 6 nhóm lỗi hành vi; toàn bộ frontend đạt 1.133/1.133 test trong 122 file. Sau một chỉnh sửa câu thông báo cuối, 21 test form và build đều đạt. Có bằng chứng Chrome cho login ở ba kích thước và các form Note/Sổ tay/Dự án dùng API giả lập. Giữ nguyên 104 file báo cáo có sẵn và backend; không ghi dữ liệu nghiệp vụ, commit hoặc push. Edge và UAT mọi trạng thái chưa kiểm chứng; S11/FR-12 giữ IN_REVIEW.

Bổ sung bàn giao bằng chứng 19/10: theo yêu cầu kiểm tra/push hơn 2.000 file còn lại và giữ nguyên code, [902 artifact được công bố; 1.446 file sinh tự động/dữ liệu cục bộ giữ tại máy](../reviews/2026-10-19-evidence-publication.md). Có manifest SHA-256 và ignore theo nhóm; không sửa Backend/Frontend/scripts so với953c588, không chạy script lịch sử hoặc restart/migration. Ghi chú var chưa công bố bên dưới là checkpoint trước đợt bổ sung này; xem manifest để biết từng file đã công bố hay giữ local.

Yêu cầu bàn giao 19/10: người dùng cho phép commit toàn bộ thay đổi source hiện tại và push `system-design`. Phạm vi gồm backend/frontend, tests, migration, scripts và tài liệu; giữ `var/` (log, dữ liệu/bằng chứng thô, file tạm) ở máy local. Báo cáo có tóm tắt kiểm chứng trong Git; đường dẫn bằng chứng `var/` chưa được xuất bản cùng source. Không merge/deploy; FR-12/S11 vẫn IN_REVIEW. Các ghi chú chưa commit/push bên dưới là snapshot trước yêu cầu bàn giao này.

Admin entry/UIUX19/10: [sửa menu sau đăng nhập, popup/focus/form và responsive](../reviews/2026-10-19-admin-entry-uiux.md), [checklist](2026-10-19-admin-entry-uiux.md). 1100/1100 frontend test (120 file), build PASS trên hash 320 file ổn định; Chrome desktop/mobile/low-height theo từng receipt. Coverage chưa đo mới; không nghiệm thu mọi button/trạng thái. Bảo toàn baseline 3.374 file, không sửa backend/schema/config, không ghi nghiệp vụ/commit/push. UX-002/011 và UAT còn mở; FR-12/S11 IN_REVIEW. Các ghi chú cũ bên dưới là checkpoint lịch sử, trạng thái main hiện hành xem STATUS.json.

Follow-up UI/Chrome19/10: [main5173/API404,7lỗi UI sửa và980FE](../reviews/2026-10-19-fixreports-ui-followup.md). Công cụ upload lỗi dù user xác nhận quyền bật; không quy lỗi user. MainV30 chưa đồng bộ, cần quyền restart cụ thể theo prompt; vẫn S11 IN_REVIEW.

FixReports19/10: [kế hoạch FR-00–FR-12](2026-10-19-fixreports-implementation-plan.md), [kết quả/skills/A01–A20](../reviews/2026-10-19-fixreports-implementation-review.md). Source và kiểm thử cô lập đã chốt:975FE/645offlineBE, các native suites vàsnapshot mainV30→33 bảo toàn7.362row cũ PASS; browser4vai trò có upload/kiểm manual còn riêng. Main8080V30 chưa nâng cấp/restart; project12SPIDER-PLUS/PM syp.lab.pm03 được thêm theo user cho phép. LiveAI/UAT/cutover chưa thực hiện, S11 IN_REVIEW; không commit/push.

Chat chỉ chọn phạm vi18/10: [bỏ tác vụ/tìm nguồn/file-ticket, tự lấy ngữ cảnh dự án](../reviews/2026-10-18-ai-chat-scope.md). Mặc định toàn bộ dự án được phép; chọn riêng dùng PROJECT_CHAT, gợi ý gửi ngay và giữ nhập tự do/lịch sử cũ. FullFE896 rồi finalAI60,165BE AI/13native/coverage/build PASS; Chrome app thật1combo/320px và fixture gửi đúng scope. Local8080 PID28580/tmsV30/UP, dữ liệu cũ giữ nguyên, không migration mới/live call/commit/push. S11 IN_REVIEW.

Điều chỉnh AI tiếp theo18/10: [bấm câu hỏi có sẵn gửi ngay](../reviews/2026-10-18-ai-preset-send.md). Dùng cùng send/lock/retry; giữ nháp tự viết, khóa khi chưa đủ điều kiện gửi. RED7→GREEN35; hồi quy AI60/4file, coverage AiChat và build PASS; Chrome fixture giả lập xác nhận1click/1request, pending và nháp còn nguyên. Không backend/schema/live call mới hoặc commit/push; S11 IN_REVIEW.

AI tổng hợp dự án18/10: [Các dự án của tôi và bốn câu hỏi có sẵn](../reviews/2026-10-18-ai-my-projects.md). Backend lọc membership/Admin, fingerprint kiểm tra xuyên vòng đời chat; KPI theo ReportMetrics và mẫu việc/case của chính người hỏi. 893FE/162BE AI/9native/14runner/live synthetic1 PASS, coverage/build và browser320px; local8080/V30/healthUP, dữ liệu trước/sau giữ nguyên. Chất lượng nghiệp vụ thực tế/UAT còn mở, S11 IN_REVIEW; không commit/push.

Sửa chat AI18/10: [contract Caheo và Enter gửi tức thời](../reviews/2026-10-18-caheo-chat-send.md). Tái hiện HTTP200 nhưng field `answer` sai schema `text`; làm rõ instructions, giữ validation. UI xóa composer/hiện câu hỏi ngay, giữ bản nháp và same-key khi chưa rõ kết quả. 890FE/151BE AI/build/live chat PASS; Chrome thread3 trả lời câu chào, backend PID7000/readiness200. Coverage đã đo; giữ S11 IN_REVIEW, không commit/push.

Kết nối AI 18/10: [Caheo/gpt-5.6-luna](../reviews/2026-10-18-caheo-ai-connection.md). Endpoint server-only có allowlist, key local được bảo vệ/backup ngoài Git; probe Java thành công không dữ liệu dự án. 149 test AI và loader PASS, backend đã restart/readiness200, metadata ADMIN có model sẵn sàng. Chất lượng tác vụ AI cần đánh giá riêng; S11 IN_REVIEW, không commit/push.

Đồng nhất màu 18/10: [bộ màu kết quả kiểm thử](../reviews/2026-10-18-result-colors.md). 5 biến màu dùng chung, 7 file CSS; 425 test FE và build PASS, Chrome kiểm tra 42 mẫu/0 lệch màu. Màu theo lựa chọn của người dùng; giữ S11 IN_REVIEW, chưa commit/push.

Review tài liệu17/10: [KL.zip so với source TMS](../reviews/2026-10-17-kl-documents-review.md).24nhóm sai lệch, ma trận14UC/22sơđồ/25bảng và hướng biên tập; không sửa Word/source nghiệp vụ, không chạy test/DB hoặc commit/push trong tác vụ review này. Các ý tưởng khách/BrSE được tách khỏi chức năng nội bộ đã triển khai; giữ S11 IN_REVIEW.

Yêu cầu mới17/10: người dùng cho phép commit và push phần audit16–17/10 cùng tinh chỉnh UI/UX lên nhánh hiện tại `system-design`. Quyền một lần này thay giới hạn commit/push của hai đợt bên dưới; không cho phép merge/deploy hoặc thay đổi các gate kiểm chứng. Các ghi chú chưa push là trạng thái tại thời điểm kiểm tra.

Tinh chỉnh UI/UX17/10: [cải tiến, ảnh trước/sau và giới hạn](../reviews/2026-10-17-uiux-refinement.md). Shared selection/filter/focus, lỗi tải/retry và phản hồi member đã sửa; full FE884/82files, coverage đo mới và build PASS. Chrome component fixture375/768/1440 dùng mock/API blocked; backend đang tắt nên chưa chứng minh tích hợp. Zoom200%/touch/AT/UAT còn mở, S11 IN_REVIEW; không commit/push.

Rà soát hiện hành16–17/10: [ma trận luồng,5lỗi sửa,skill và bằng chứng](../reviews/2026-10-16-workflow-audit.md). FE872/79files, BE552unit, coverage đo mới, build và DB chỉ đọc76bảng/185FK/10liên kết không vi phạm. Native V29/browser/UAT còn gate riêng; S11 IN_REVIEW. Yêu cầu đợt này không cho commit/push/merge/deploy/PR, restart/tạo server/container hoặc chạy fixture trên database sử dụng; quyền một lần11/10 bên dưới là lịch sử.

Yêu cầu mới 11/10: người dùng cho phép commit và push các thay đổi đã kiểm chứng lên nhánh hiện tại `system-design`. Quyền này chỉ áp dụng cho lần bàn giao này, không bao gồm merge/deploy. Các ghi chú “chưa push” bên dưới phản ánh thời điểm review trước yêu cầu mới.

Rà soát sâu 11/10: [source, button và liên kết dữ liệu](../reviews/2026-10-11-deep-source-buttons-review.md). Đọc 354 file/29.224 dòng; sửa 12 lỗi, FE856, BE552 unit và 60 native PASS. Coverage FE 86,98/84,22/81,65/86,83; Java264 không lỗi/cảnh báo. Không đồng nhất kiểm tra source với UAT mọi trạng thái; giữ S11 IN_REVIEW, không commit/push.

Kết quả thực thi 11/10: [nghiệp vụ đã chốt](2026-10-11-execution-document-results.md), [kiểm chứng](../reviews/2026-10-11-execution-document-results.md). Sửa popup mặc định NG; lần thực thi mới nhất cập nhật cột iPad một chiều, sửa iPad không đổi lượt test lần 2. FE846, native32 và lượt BE127 có test trùng PASS; JDT263source0lỗi0cảnhbáo, build/contract PASS. Backend local đã chạy lại V29, dữ liệu cũ giữ nguyên; không push, S11 IN_REVIEW.

Rà lại nút 11/10: [các lỗi mới và bằng chứng](../reviews/2026-10-11-button-recheck.md). Sửa submit nhầm, bàn giao một phần, điều hướng muộn, focus/retry/phản hồi; full FE842, coverage toàn FE 86.85/83.95/81.35/86.65, build/contract PASS. Có ảnh Chrome; không commit/push, giữ S11 IN_REVIEW.

Rà soát nút thao tác 11/10: [nguyên nhân, sửa chữa và bằng chứng](../reviews/2026-10-11-action-buttons-audit.md). Bàn giao nhiều máy có người nhận chung, thông báo thiếu dữ liệu và phản hồi cạnh nút; sửa thêm validation/lưu/phân trang/retry AI ở các module đang dùng. 822 FE, 547 unit BE, 16 native/inventory PASS; không commit/push.

Sửa luồng 11/10: [kế hoạch W1–W7](2026-10-11-workflow-repair.md), [kiểm chứng](../reviews/2026-10-11-workflow-repair.md), [hướng dẫn sử dụng](../user-guides/project-testing-workflow.md). Giao theo file/khoảng ID, chia Tester, phản hồi lưu thành viên, bổ sung máy tại dự án và sửa UI dùng chung. Local V29; 791 FE, 547 unit BE, hồi quy native/migration và JDT 0 lỗi/cảnh báo PASS. Giữ S11 IN_REVIEW và không commit/push.

Sửa bổ sung 11/10: [nút giao test lần 2](../reviews/2026-10-11-second-test-assignment.md). Admin/PM mở hộp phân công cho case nháp và duyệt phiên bản ngay trong hộp; hướng dẫn khi thiếu đợt/cấu hình/Tester. 765 test frontend và build PASS; không đổi backend/schema, không commit/push. Giữ S11 IN_REVIEW.

Quyết định mới 10/10: [Admin tổng toàn quyền và khôi phục nút kết quả](2026-10-10-admin-full-authority.md), [kiểm chứng](../reviews/2026-10-10-admin-full-authority.md). Thay chế độ Admin chỉ xem; vòng bấm Unexecuted → OK → NG → P → NA → Unexecuted. Local V28; frontend 756, backend unit 546, native hồi quy 35 test PASS, Java 0 lỗi/cảnh báo. Không commit/push; giữ S11 IN_REVIEW.

Sửa bổ sung 10/10: [chọn thiết bị và 39 Java Problems](../reviews/2026-10-10-device-picker-java-problems.md). Nhóm nút/hướng dẫn responsive; Eclipse kiểm tra 256 file còn 0 lỗi/0 cảnh báo; 20 test FE và 69 test BE liên quan PASS. Không commit/push.

Bổ sung bảng tài liệu 10/10: [kế hoạch](2026-10-10-document-workspace.md), [review](../reviews/2026-10-10-document-workspace.md). Toolbar/phân trang ở trên, sửa ô có revision/lịch sử, PM phân công test lần 2 liên kết run thật; Flyway V27, 748 test frontend PASS. Giữ S11 IN_REVIEW, không commit/push.

Bổ sung linkage/UI 10/10: [kế hoạch](2026-10-10-workflow-linkage-audit.md), [review](../reviews/2026-10-10-workflow-linkage-review.md). Search dropdown, bộ lọc một hàng, phóng to ticket và nguồn Excel trước phân công; audit 73 bảng/179 FK, integration V26 và kiểm thử frontend. Không push.

Bổ sung UI 10/10: [popup và danh sách lựa chọn](2026-10-10-ui-dialog-selection-audit.md), [kiểm chứng](../reviews/2026-10-10-ui-dialog-selection-audit.md). Modal quản trị, bộ lọc/chọn tất cả/cột chọn-tên dùng chung; 736 test frontend PASS, kiểm tra responsive Chrome. Giữ riêng các giới hạn UAT/thiết bị thật và không push.

Bổ sung 10/10: [Admin tổng nhập Excel và nhập nhiều file](2026-10-10-admin-excel-import.md). Quyền import tách khỏi quyền thực thi; V26 lưu đúng identity người nhập không cần membership. Không push khi chưa có yêu cầu mới.

Phần mở rộng AI ngày 10/10: [kế hoạch](../superpowers/plans/2026-10-09-role-ai.md), [đặc tả theo vai trò](../product/AI-ASSISTANCE.md). Không gộp trạng thái nghiệm thu model live vào S11; gate số dư API và đánh giá chất lượng người dùng được ghi riêng.

Mở rộng đã duyệt ngày 10/10: [nguồn AI và chat nổi](../superpowers/plans/2026-10-10-ai-providers-chat.md), [thiết kế](../superpowers/specs/2026-10-10-chatgpt-plan-connection-design.md). Đã triển khai lựa chọn ChatGPT/API/Ollama và hội thoại riêng lưu tạm MySQL; backend local đã lên V25, code đã qua review/sửa lỗi và kiểm chứng local; xem báo cáo bàn giao. OAuth và chất lượng model live phải được kiểm chứng riêng, không suy từ tài khoản trả phí.

Chỉ đạo mới nhất ngày 10/10: giữ cả ba nguồn AI và chat, hủy yêu cầu hoàn tác trước đó. **Không còn quyền push thường trực: chỉ push sau một yêu cầu rõ ràng mới của người dùng.** Chỉ đạo giữ tính năng không phải cho phép push; chưa merge/deploy phần mở rộng này.

Bàn giao ngày 09/10: [kiểm nghiệm và V22](../reviews/2026-10-09-verification-demo-v22.md), thêm [100 user/120 thiết bị](../database/demo-v22.md), sửa focus form kho máy. Local đã lên V22; giữ S11 IN_REVIEW cho các gate UAT/môi trường thật.

Bàn giao ngày 06/10: [tài khoản theo vai trò, sửa cảnh báo và kiểm thử thực tế](../reviews/2026-10-06-role-handover.md). Người dùng đã cho phép tạo tài khoản, kiểm thử và commit/push `system-design`; xem phạm vi trong `executionPolicy.handoverAuthorization`.

Baseline sản phẩm ngày 06/10/2026: [PRD và đặc tả TMS](../product/README.md), có ma trận source/test/UAT và từ điển V16. Người dùng đã duyệt toàn bộ phần F/Q mở rộng luồng công việc theo file/QA; đang triển khai theo [kế hoạch F/Q](../../tasks/plan.md) và [checklist](../../tasks/todo.md). Các gate database native/UAT vẫn theo dõi riêng, chưa phải sprint DONE. Phần kế hoạch nền phía dưới giữ lịch sử lập ngày 22/09; trạng thái hiện tại xem STATUS.json.

**Mục đích:** khi nhận “Làm Sprint X”, mở đúng sprint và biết cần làm gì, kiểm tra ra sao, khi nào dừng. Không triển khai tất cả chức năng cùng lúc.

Lập ngày **22/09/2026**, dựa trên source `bd7e482` của `feature/Fontend-design` và hai tài liệu người dùng cung cấp. Theo yêu cầu tiếp theo, đã tạo `feature/sprint-01-foundation` từ `develop` tại `3355cfc` và thực hiện Sprint 01 với FE + BE + MySQL + Flyway V1. Xem [hướng dẫn chạy](../development.md) và [quyết định phạm vi](../decisions/ADR-001-sprint-01-foundation.md).

## Bắt đầu ở đâu

1. Đọc [STATUS.json](STATUS.json) để biết sprint/task đang dở, sprint gần nhất hoàn thành và `executionPolicy`. Từ yêu cầu 29/09/2026, người dùng cho phép tiếp tục tuần tự các sprint sau S06: hoàn tất/kiểm chứng từng sprint rồi chuyển tiếp khi đủ điều kiện, không hỏi lại phê duyệt chung. Không bỏ qua quyết định nghiệp vụ còn thiếu.
2. Đọc [quy trình thực hiện](06-execution-guide.md), rồi đúng file sprint bên dưới.
3. Đọc rule/contract/database liên quan, kiểm tra prerequisite với code thực tế.
4. Giữ phạm vi rõ theo từng sprint, ghi kết quả/test/blocker vào trạng thái và nhật ký. Theo quyền tiếp tục tuần tự đã được cấp, chuyển sang sprint kế tiếp đủ điều kiện; không gom task của nhiều sprint để bỏ bước kiểm chứng.

Ví dụ: **“Làm Sprint 1 theo kế hoạch trong repo”**, **“Tiếp tục Sprint 5”**, **“Làm task S06-T02”**. Không cần gửi lại toàn bộ tài liệu. [AGENTS.md](../../AGENTS.md) ở gốc repository hướng dẫn các lần làm sau đọc kế hoạch này.

## Lộ trình

| Sprint | Phạm vi | Đầu ra chính | Trạng thái hiện tại |
| --- | --- | --- | --- |
| [00](sprints/SPRINT-00.md) | Khảo sát và quyết định | Discovery, master plan; các câu hỏi được chốt theo gate | Tài liệu đã lập; IN_REVIEW cho quyết định |
| [01](sprints/SPRINT-01.md) | Nền tảng kỹ thuật | Spring Boot, MySQL/Flyway V1, API client, test framework; theo dõi bằng terminal/log | DONE — xem nhật ký và bằng chứng |
| [02](sprints/SPRINT-02.md) | Danh tính và quyền | Login/session, Admin/PM/Tester; Admin cấp quyền tạo tài khoản cho PM | DONE — FE/BE/MySQL/Flyway V2; xem nhật ký |
| [03](sprints/SPRINT-03.md) | Cấu hình dự án | Membership, build/env/device, rule nội bộ có phiên bản, sổ tay | DONE nội bộ — review 30/09 |
| [04](sprints/SPRINT-04.md) | Thư viện test case | Case/revision gốc và bản Việt, Excel preview/import | IN_REVIEW |
| [05](sprints/SPRINT-05.md) | Thực thi kiểm thử | Review database, cycle, phân công, lần chạy có actor/build/context/history | DONE — coverage và E2E TESTER đã kiểm chứng |
| [06](sprints/SPRINT-06.md) | Công việc và bug | Structured bug, rule server, triage/evidence; board/list/lỗi chung dữ liệu | DONE — bản nội bộ ADR-006, xem review S06 |
| [07](sprints/SPRINT-07.md) | Retest và tính nhất quán | Xác minh bản sửa, đóng/mở lại lỗi đúng điều kiện, traceability | DONE nội bộ — review S07 |
| [08](sprints/SPRINT-08.md) | Tổng quan và báo cáo | NA/chốt đợt, KPI/tiến độ thật, export XLSX | DONE nội bộ — review S08 |
| [09](sprints/SPRINT-09.md) | Tracker ngoài | Redmine sandbox đã chọn; outbox/retry/đối chiếu | DONE nội bộ — ADR-009, review S09 |
| [10](sprints/SPRINT-10.md) | Kiểm tra toàn hệ thống | Regression, UAT, bảo mật, hiệu năng, phục hồi | IN_REVIEW — T02/T03 DONE nội bộ; T01 còn gate |
| [11](sprints/SPRINT-11.md) | Pilot và bàn giao | Triển khai thử, hướng dẫn, nghiệm thu và đánh giá đề tài | IN_REVIEW — gói/demo local đã có; chờ UAT/đích thật |

Có **39 task** (bổ sung S05-T00 review database và S08-T00 NA/chốt đợt theo quyết định người dùng), mỗi task chứa mục tiêu, files, thay đổi từng tầng, rule, tests, dependencies, risk và DoD. Ước lượng ngày công trong sprint chỉ để chia việc; chưa có deadline/capacity để gọi là lịch cam kết. Sau S01–S02 sẽ hiệu chỉnh và tách task nếu cần.

S01 có thể bắt đầu sau yêu cầu của người dùng với các đề xuất kỹ thuật đã ghi; không cần chờ mọi câu hỏi về S09/S11. Ngược lại, yêu cầu “làm Sprint 7” không tự cho phép làm toàn bộ S01–S06 còn thiếu.

## Trạng thái kiểm chứng ngày 30/09/2026

S01/S02/S03/S05/S06/S07/S08/S09 đã hoàn tất trong phạm vi nội bộ đã chốt. S03 đã hoàn thiện UI/API/version/audit và kiểm chứng lại; không còn dùng kết luận chỉ compile ngày 27/09. S04-T03 còn browser XLSX; S10-T01 còn browser/keyboard/mobile toàn chuỗi và UAT, T02/T03 DONE nội bộ. S11 đã mở phần chuẩn bị kỹ thuật theo yêu cầu 30/09; gói/demo local đã có, UAT và môi trường thật còn riêng. Xem [review S11](../reviews/2026-09-30-sprint-11.md). Xem [review hoàn thiện](../reviews/2026-09-30-review-completion.md) và [STATUS.json](STATUS.json). Chủ động [áp dụng skill ECC](../development-skills.md); không tự commit/push/merge/deploy hoặc ký UAT.

## Các mốc kiểm soát phạm vi

- **Sau S03:** có nền tảng và cấu hình thật; chưa gọi là TMS hoàn chỉnh.
- **Sau S07:** kiểm thử–bug–retest chạy được trong hệ thống; chưa tự khẳng định đồng bộ tracker.
- **Sau S08:** có thể demo quy trình nội bộ và số liệu thống nhất. Chưa tự dùng cho khách thật nếu rule/quyền/integration chưa đạt.
- **S09:** nếu khách bắt buộc mỗi bug phải có trên Redmine, khả năng gửi/đối chiếu được chấp thuận là điều kiện trước pilot. Chỉ hoãn adapter tự động khi khách chấp nhận phương án reference/export tương ứng; không âm thầm bỏ yêu cầu.
- **Sau S10/S11:** kết luận readiness dựa bằng chứng test/pilot, không dựa số màn hình đã thiết kế.

## Tài liệu và nguồn trách nhiệm

| Tài liệu | Dùng để làm gì |
| --- | --- |
| [01-discovery.md](01-discovery.md) | 18 mục khảo sát, bằng chứng code, điểm giữ/sửa/tạo, technical debt |
| [02-business-rules.md](02-business-rules.md) | BR-01…20, vòng đời, quyền dự thảo, Q01…14 và nghiệm thu |
| [03-master-plan.md](03-master-plan.md) | 49 mục kế hoạch tổng thể theo yêu cầu master |
| [04-database-and-migrations.md](04-database-and-migrations.md) | Schema blueprint, FK/index/transaction, chính sách Flyway/MySQL và nguồn chính thức |
| [05-api-contract.md](05-api-contract.md) | Inventory REST/DTO/errors/permissions dự kiến, use case rủi ro |
| [06-execution-guide.md](06-execution-guide.md) | Quy trình bắt đầu/tiếp tục/dừng sprint và Definition of Done |
| [STATUS.json](STATUS.json) | Trạng thái phát triển có thể đọc tiếp ở phiên làm việc sau |
| [backlog.md](backlog.md) | Những việc chưa đưa vào scope sprint |
| [Nguồn nghiệp vụ](sources/business-context.txt) | Bản sao nguyên văn attachment quy trình SY Partners |
| [Nguồn yêu cầu phát triển](sources/master-development-requirements.txt) | Bản sao nguyên văn master prompt người dùng cung cấp |

Hai nguồn được giữ trong repo để không phụ thuộc đường dẫn attachment của một máy. Nếu có yêu cầu mới, cập nhật quyết định/master plan/task; không sửa lại nguồn gốc để làm như đã có từ trước.

## Quyết định quan trọng còn mở

1. Redmine đã chọn, TMS là nguồn trạng thái nội bộ (ADR-007/009); mapping/quyền tracker khách và phạm vi pilot vẫn cần xác nhận (Q10/Q13).
2. Bộ rule khách thật, mười hay danh sách trạng thái khác, quyền đóng/reopen (Q02–Q04).
3. Retest đủ trên bao nhiêu case/thiết bị (Q05). Q06 đã chốt: Fix là dev báo đã sửa, tester phải kiểm thử lại; không tự tính là OK.
4. Mẫu Excel khách hàng, cách tính NA/P/tỷ lệ và quyền khách xem (Q07–Q09). S04 đã chốt dùng mẫu Excel nội bộ trước và chỉ PM dự án được phê duyệt phiên bản test case; xem [ADR-004](../decisions/ADR-004-test-case-import-and-approval.md).
5. Lưu trữ evidence, quy mô, môi trường pilot (Q11/Q14).

Chưa có câu trả lời không chặn lập kế hoạch hoặc foundation độc lập, nhưng không được tự bịa rồi gắn là rule khách. Khi đến sprint liên quan mới hỏi gọn phần cần thiết.

## Quy tắc giữ nguyên

S02 đã hoàn thành trên `feature/sprint-02-auth`, mang nền S01 chưa commit từ checkpoint stash; chưa merge vào develop. **Tạo tài khoản chỉ cho Admin hoặc PM được Admin cấp quyền; Tester không có quyền.** PM được cấp ở S02 chỉ tạo Tester; chỉ Admin tạo Admin/PM hoặc cấp/thu hồi quyền. Chưa mở khách hàng; quyền dự án S03 không thay quyền hệ thống này. Chi tiết [ADR-002](../decisions/ADR-002-internal-auth.md).

Giao diện tiếng Việt; sáu menu đã thống nhất và Bảng công việc có Bảng Kanban/Danh sách bên trong. Backend do Codex phụ trách; React hiện dùng JavaScript. MySQL/Flyway quản lý dữ liệu/schema; V1 của S01 đã kiểm tra trên MySQL thật. Blueprint SQL/API nghiệp vụ vẫn là proposal đến khi từng task triển khai/kiểm tra hoàn thành. Nhánh tích hợp là `develop`; phải kiểm tra lại trạng thái nhánh ở mỗi lần làm. Việc hoàn thành S01 không tự cho phép commit/push/merge hoặc bắt đầu S02.

### Checkpoint main FixReports19/10/2026

Người dùng đã cho phép nâng mainV30→33 và restart8080. Hoàn tất backup mới khi writer dừng, kiểm7.374 hàng cũ ngoài session giữ nguyên,10file/711case và12GET200; Chrome5173 mở được các màn mới, reload giữ workspace. FR12/S11 còn IN_REVIEW cho các gate manual/tool/live/UAT và ngoại lệ nguồn, không còn chờ quyền cutover. Xem [báo cáo](../reviews/2026-10-19-fixreports-ui-followup.md). Không commit/push/merge.

### Checkpoint audit UI/UX toàn hệ thống 19/10/2026

Đợt audit mới kiểm kê 92 mục route/biến thể/component/adapter và ghi trạng thái riêng cho từng mục; không phải 92 màn hình độc lập hoặc mọi nút đã PASS. Kết quả cuối có 14 finding (2 P1, 11 P2, 1 P3) và 12 nhóm rủi ro/chưa tái hiện; UX-014 được bổ sung sau đối chiếu cuối quyền tạo Tester của PM. Xem [báo cáo](../reviews/2026-10-19-uiux-system-audit.md), [coverage](../reviews/2026-10-19-uiux-system-coverage.md), [kế hoạch sửa chưa thực hiện](../reviews/2026-10-19-uiux-system-repair-plan.md). 78 test component hiện có vừa chạy đạt, không thay thế browser/runtime coverage. Không sửa source ứng dụng, không restart/migration/commit/push; các write chỉ thuộc fixture cô lập.

Người dùng chốt trong audit: Admin được xác nhận ngoại lệ có lý do đối với đợt kiểm thử/retest cũ đang chặn lưu trữ dự án, giữ nguyên lịch sử; không suy thành bỏ qua blocker hiện hành khác. Quyết định này được đưa vào kế hoạch RX-02, chưa triển khai. FR-12/S11 tiếp tục IN_REVIEW, mọi gate manual/tool/live/UAT còn mở.

### Rà lại và sửa đúng phạm vi Tổng quan — 19/10/2026

Theo người dùng đính chính, chỉ thay khối Công việc gần đây bằng Thông tin dự án trong Tổng quan; giữ trạng thái công việc và mốc phát hành. Đã sửa UX-015 theo đúng phạm vi, dùng số Issue hiện hành và metadata mốc, không khôi phục workflow cũ. RED5→GREEN10; full frontend985/985/106file và build PASS, Chrome main/fixture320/390/768/1440 có bằng chứng. Rà lại toàn bộ nhóm source/control:14finding cũ cònOPEN, không dùng testPASS để đóng; giữ lỗi focus thoáng qua và các sourcegap mới trong [báo cáo lần hai](../reviews/2026-10-19-uiux-recheck-and-overview-correction.md). Không backend/migration/restart/ghi nghiệp vụ/commit/push; S11/FR-12 vẫnIN_REVIEW.

### Hoàn thiện UI/UX và trạng thái thao tác — 19/10/2026

Đã áp dụng skill UI/UX và sửa frontend theo ba nhóm: Admin/Auth/General, Testing/Issue, Reports/AI; thống nhất bo góc, chuyển động và focus, sửa hộp thoại, giữ nháp, xử lý xung đột và đăng nhập lại. AST kiểm kê 997 control ở 111 file; đây không phải 997 nút đã bấm. Lượt toàn frontend trên source cuối đạt 1.048/1.048 test và build PASS; coverage dòng tại checkpoint là 87,74%. Chrome đã kiểm bốn role và các kích thước đại diện, chưa hoàn tất UAT. Trong 14 finding cũ, 11 có sửa source và test giả lập, 1 còn một phần, 2 còn mở; xem [báo cáo chi tiết](../reviews/2026-10-19-uiux-polish.md). Giữ dữ liệu và source cũ; không thay backend, migration, restart, commit hoặc push. FR-12/S11 vẫn IN_REVIEW.

### Bộ lọc Feature và khoảng cách tiêu đề — 19/10/2026

Tên Feature/file đậm hơn, hiện ngày tạo theo giờ Việt Nam; thêm lọc từ–đến, sắp xếp mới/cũ/A–Z, Áp dụng và Xóa bộ lọc. Backend lọc trước count/phân trang; chặn khoảng ngày sai, giữ quyền dự án. Sửa CSS khiến tiêu đề sát đường kẻ ở danh sách kiểm thử/file và Issue; sửa race phân trang khi Lưu trữ/Khôi phục. Full frontend **1.199/1.199 trong129 file**, build PASS; native backend **39/39**, offline **655/655 trong75 suite**, verify/package PASS. Chrome kiểm bộ lọc thật và320/768/1024/1440px; restart riêng8080, không migration/config thay đổi, healthUP. Bảo toàn source ngoài phạm vi; không commit/push/merge/deploy. S11/FR-12 vẫn IN_REVIEW. Xem [báo cáo, ảnh và giới hạn](../reviews/2026-10-19-feature-filters-heading-spacing.md).

### Admin, Kanban, kiểm thử và báo cáo AI — 19/10/2026

Thêm Quay lại cho Admin trong sidebar dự án, biểu đồ toàn cảnh và từng dự án; khôi phục cột Kanban trắng, chỉnh khoảng cách danh sách/toolbar, căn giữa Status/Issue, bỏ tab thừa ở chi tiết file và dùng tiến độ cam/xanh. Sửa gợi ý AI tự điền khi editor rỗng chưa sửa, bảo vệ nháp và nêu rõ contract đầu ra/lỗi hạn mức. Frontend cuối **1.189/1.189 test ở 128 file**, build PASS; backend AI offline **183/183**, verify/package PASS. Chrome xác nhận điều hướng, đủ 11 dự án, bố cục và ảnh cuối. Backend8080 đã restart với cùng cấu hình, health UP; không đổi migration/dependency. **AI live chưa đạt**: Caheo trả HTTP402 `insufficient_balance` cho key/request đang cấu hình, trong khi người dùng xác nhận còn số dư/hạn mức. Giữ các thay đổi có sẵn, không commit/push/merge/deploy; S11/FR-12 vẫn IN_REVIEW. Xem [báo cáo và giới hạn kiểm chứng](../reviews/2026-10-19-admin-health-testing-ui.md).

- 15/11/2026: [Bình luận Ticket: tệp/ảnh, xem trước và thuộc tính kế hoạch](../reviews/2026-11-15-ticket-comment-files-planning.md) — local V45; 25 native + 1.431 frontend test PASS.

- 11/12/2026: [Nhungchuan](../reviews/2026-12-11-nhungchuan.md) ? separate approved-format Word/PDF; original glossary retained; 162 TOC targets verified; references printed100 on one page, appendix101.

- 11/12/2026: [Nhungchuan: deployment and separate content review](../reviews/2026-12-11-nhungchuan-polish-content-review.md) ? deployment fits printed95; references99, appendix100; 12 proposed prose improvements kept separate.
