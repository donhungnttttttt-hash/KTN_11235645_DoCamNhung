# Bộ dữ liệu dự án từ Pack tiêu chuẩn — V47

**Cập nhật 12/12/2026:** V58–V60 đã đổi các mã dự án hiện tại sang S+ Drawing, S+, S+ Docs, S+ Checklist và S+ Core. Xem [bảng mã hiện tại](project-product-codes.md). Các mã dưới đây ghi lại nguồn dữ liệu V47; tên đăng nhập và mật khẩu giữ nguyên.

Theo yêu cầu ngày 18/11/2026, bộ dữ liệu **DEMO47** dùng nội dung của 13 file Excel được cung cấp, gồm **1.807 test case**. Kết quả kiểm thử, lỗi, lịch sử, tài khoản, thiết bị và lịch trình là dữ liệu giả lập để thực hành; không phải kết quả kiểm thử hay nghiệm thu của khách hàng.

## Năm dự án

| Mã | Tình huống | File / số case | Tổng |
| --- | --- | --- | ---: |
| TMS-DEMO47-01 | Chuẩn bị kiểm thử; có case chưa giao và đã giao, chưa chạy | Danh sách bản vẽ 360; Ghi chú bản vẽ 128; Nét vẽ tay 51 | 539 |
| TMS-DEMO47-02 | Đang kiểm thử; đủ OK, NG, P, NA, Unexecuted | Chụp/quản lý ảnh 208; Danh sách ảnh 305; Ghi chú bảng đen 193 | 706 |
| TMS-DEMO47-03 | Xử lý lỗi và QA; mốc quá hạn giả lập; đủ chín cột Ticket | Tải tài liệu 73; Danh sách/xem tài liệu 132; Chưa đồng bộ 122 | 327 |
| TMS-DEMO47-04 | Gần hoàn thành; có kiểm thử lại NG → OK trên version/môi trường mới | Checklist 113; Cài đặt hiển thị 54 | 167 |
| TMS-DEMO47-05 | Hoàn thành và **đã lưu trữ**; 68/68 OK, ticket kết thúc, thiết bị đã trả | Lựa chọn 55; Đăng nhập đồng thời 13 | 68 |

Mỗi file thành một Đợt kiểm thử, có hai version và hai môi trường QA/UAT. Mỗi dự án có PM riêng, bốn USER dùng chung và một Khách riêng. Các USER thuộc cả năm dự án, minh họa một người tham gia nhiều dự án. Có phân công, chủ file, người test đầu tiên, lịch sử kết quả, case tham chiếu trong Bug/QA, người phụ trách, bình luận, thông báo, mốc thời gian, báo cáo đã công bố, ghi chú và sổ tay nội bộ.

Kho có bảy máy minh họa: bốn đang bàn giao, một đã thu hồi, một bảo trì, một ngừng sử dụng. Không tạo tệp đính kèm giả, kết nối AI/Redmine, sự kiện đồng bộ hoặc kết quả nghiệm thu thật.

## Đăng nhập

Các tài khoản demo dùng chung mật khẩu mặc định `@test1234` sau khi chạy migration local V51. V47 lịch sử từng đặt mật khẩu khác; V51 sửa các tài khoản còn dùng mặc định cũ, giữ nguyên mật khẩu người dùng đã tự đổi và thu hồi phiên đăng nhập của tài khoản được sửa.

- PM: `syp.demo47.pm1` … `syp.demo47.pm5`, tương ứng dự án 01 … 05.
- USER: `syp.demo47.tester01`, `syp.demo47.tester02`, `syp.demo47.dev01`, `syp.demo47.reviewer`.
- Bổ sung V54 cho riêng dự án `TMS-DEMO47-02` (Ảnh công trình): `syp.demo47.tester03` … `syp.demo47.tester06`, quyền USER, mật khẩu mặc định `@test1234`. Mỗi người có 24 lượt test lại mẫu ở 3 đợt (15 OK, 6 NG, 3 Pending); 6 case NG có Bug liên kết. Ngày thực hiện mẫu 26/11–12/12/2026. Đây là dữ liệu giả lập, không phải kết quả kiểm thử thực tế.
- Khách: `syp.demo47.guest1` … `syp.demo47.guest5`.

V55 bổ sung 120 lượt test lại mẫu cho tester03–06 tại dự án 02, ngày thực hiện trải từ 11/11 đến 12/12/2026. Tổng theo người lần lượt 36/48/60/72 case, số case có Bug 9/12/15/18. Trong kỳ 12/11–12/12, số case là 35/47/58/70. Giữ nguyên lượt V54, trạng thái case và người test đầu tiên. Các giá trị này là dữ liệu giả lập để minh họa bộ lọc và so sánh biểu đồ.

V56–V57 đổi tên hiển thị dự án 02 thành **Quản lý ảnh công trình**, mã `FIELD-PHOTO`. Tester01–06 lần lượt hiển thị Nguyễn Minh Anh, Trần Thu Hà, Lê Ngọc Linh, Phạm Đức Minh, Vũ Phương Thảo, Đỗ Quang Huy; PM2 là Nguyễn Hoàng Nam. Tài khoản đăng nhập và mật khẩu không đổi. Đây là tên hư cấu của bộ dữ liệu tổng hợp, không phải thông tin hay kết quả kiểm thử thực tế. Các nhãn hiện tại của Ticket, version, mốc bàn giao, sổ tay và báo cáo được bỏ tiền tố Demo; audit lịch sử giữ nguyên nguồn gốc. Vì tài khoản dùng chung giữa các dự án, tên hiển thị mới cũng xuất hiện ở các dự án mà tài khoản đó tham gia.

V56 thêm77 Bug khám phá độc lập, có ngữ cảnh đợt, người tạo/phụ trách, nội dung tái hiện và lịch sử nhập. Tổng182 Bug:78 Chưa xử lý,42 Đang xử lý,33 Chờ xác nhận,29 Đóng–Đã xử lý. Ba đợt tương ứng44/71/67 Bug. Ngày ghi nhận trải15/11–12/12/2026. Không thay đổi kết quả test hay gắn Bug mới vào case không liên quan.

Không thêm hoặc đổi mật khẩu ADMIN. Tài khoản USER không được tạo người dùng. Tên tester/dev chỉ mô tả nhiệm vụ mẫu, quyền tài khoản vẫn là USER theo hệ thống hiện tại. Reviewer được giao xác nhận spec; PM là đầu mối điều phối Bug trong từng dự án.

## Mang sang máy khác

Migration nằm tại `Backend/src/main/java/db/demo/V47__standard_pack_projects.java`; cả dữ liệu Excel và manifest nằm trong `Backend/src/main/resources/demo47/`. Phải chuyển đủ các file này cùng repository, không chỉ chép một file Java. Không cần giữ đường dẫn `E:\KLTN` hoặc cài Python trên máy chạy backend.

Sau khi có MySQL, database/tài khoản kết nối, Java và Maven, cấu hình `.env.mysql.local` tại máy mới theo hướng dẫn MySQL của repository. Từ thư mục `Backend` chạy:

```powershell
mvn spring-boot:run
```

Profile mặc định `local` nạp cả `db/migration` và `db/demo`: database mới chạy từ đầu; database V46 được bổ sung V47. Chạy lại không tạo trùng. Profile `release` không nạp dữ liệu demo. Dữ liệu đã thay đổi bằng tay sau khi tạo ở máy này không tự đồng bộ sang máy khác qua Flyway.

V47 chỉ thêm dữ liệu với namespace `TMS-DEMO47-` / `syp.demo47.`. Nếu tên bị chiếm, migration báo lỗi và rollback phần dữ liệu thêm; không ghi đè dự án hay tài khoản có sẵn. Không sửa migration hoặc resource đã áp dụng; thay đổi tiếp theo phải dùng migration mới. Nếu một máy đã có lịch sử migration khác tại version 47, cần xử lý xung đột version trước khi chạy, không xóa lịch sử Flyway.

## Nguồn Excel và xử lý ID

`manifest.json` ghi tên nguồn, SHA-256, số dòng, dự án đích, bản gốc và bản chuẩn hóa. Các file `*-original.xlsx` giữ nguyên byte của tài liệu được cung cấp. Bản `*-prepared.xlsx` giữ chín cột nội dung, chuẩn hóa tiêu đề cho bộ đọc hiện hành, không nhập kết quả/người test/Redmine cũ. Hai chỉnh sửa ID chỉ nằm trong bản chuẩn hóa:

| File | Ô | Xử lý |
| --- | --- | --- |
| Danh sách ảnh công trình — 工事写真一覧 | A12 | ID trắng → `11`, lấy từ No cùng dòng |
| Cài đặt hiển thị — 表示設定機能 | A26 | ID `6` bị trùng → `6-R26`; giữ No và nội dung, không tự suy đoán ID nghiệp vụ |

Nút tải file nguồn trong ứng dụng trả **bản chuẩn hóa đã nhập**. Bản Excel nguyên trạng nằm trong resource `*-original.xlsx` và được đối chiếu bằng checksum. Nút xuất Excel tạo bảng hiện tại gồm chín cột nội dung và bốn cột MT & Ver / Status / Ticket / Người test.

Script chuẩn bị `scripts/Prepare-Demo47-Workbooks.py` dùng Python + openpyxl, chỉ phục vụ tái lập quy trình trước khi phát hành migration; từ chối ghi đè thư mục resource. Không chạy lại để thay tài nguyên của V47 đã áp dụng.

## Kiểm chứng

`Demo47WorkbookTest` kiểm tra đủ file, checksum, ID và parser hiện hành. `NativeDemo47MigrationTest` dùng ba schema MySQL cô lập, kiểm tra fresh/upgrade/release, rollback khi trùng thiết bị, chống chạy lặp, quan hệ dữ liệu, đọc và xuất nội dung qua `TestDocumentService`.

Native test chỉ chạy khi cung cấp các biến `TMS_TEST_DB_HOST`, `TMS_TEST_DB_PORT`, `TMS_TEST_DB_USER`, `TMS_TEST_DB_PASSWORD`, `TMS_DEMO47_FRESH`, `TMS_DEMO47_UPGRADE`, `TMS_DEMO47_RELEASE`. Ba schema phải rỗng và khớp `tms_demo47_test_[a-f0-9]{12}`; test từ chối database khác. Khi không có môi trường, native test được skip, không được coi là đã kiểm tra MySQL.

```powershell
mvn -B -ntp '-Dtest=Demo47WorkbookTest,NativeDemo47MigrationTest' test
```

Kết quả thực thi và giới hạn được ghi tại [báo cáo V47](../reviews/2026-11-18-standard-pack-demo.md).
