# Mã dự án theo sản phẩm — 12/12/2026

Theo yêu cầu người dùng, V58–V60 đổi mã và tên của cả 12 dự án trong database local sang hệ S+, SPP và S+ Classic. Tên hiển thị có dạng `[Mã] Tên dự án`, dùng chung trong danh sách chọn dự án và các màn nghiệp vụ.

| Mã trước cập nhật | Mã hiện tại | Tên hiển thị |
| --- | --- | --- |
| SYP-DEMO-20 | S+ Classic | [S+ Classic] Quản lý công trình trên iPad |
| SYP-DEMO-WEB-20 | SPP Web | [SPP Web] Cổng công trình trực tuyến |
| SYP-LAB-22-IOS | S+ iOS | [S+ iOS] Ứng dụng công trình iOS |
| SYP-LAB-22-TABLET | SPP Tablet | [SPP Tablet] Quản lý công trình trên tablet |
| SYP-LAB-22-PHONE | SPP Mobile | [SPP Mobile] Quản lý công trình trên điện thoại |
| TMS-DEMO34-MOBILE | SPP | [SPP] SpiderPlus Mobile |
| TMS-DEMO34-WEB | SPP Admin | [SPP Admin] Cổng quản trị công trình |
| TMS-DEMO47-01 | S+ Drawing | [S+ Drawing] Quản lý bản vẽ |
| FIELD-PHOTO, trước đó TMS-DEMO47-02 | S+ | [S+] Quản lý ảnh công trình |
| TMS-DEMO47-03 | S+ Docs | [S+ Docs] Quản lý tài liệu |
| TMS-DEMO47-04 | S+ Checklist | [S+ Checklist] Kiểm tra và bàn giao |
| TMS-DEMO47-05 | S+ Core | [S+ Core] Chức năng dùng chung |

Các nhãn hiện tại liên quan được đồng bộ: danh mục, môi trường, version, đợt kiểm thử, ticket và thông tin liên quan, ghi chú, tài nguyên hiện tại, báo cáo, bình luận, thông báo, tên hiển thị thành viên và nhãn thiết bị của bộ dữ liệu local. V59 hoàn thiện các từ Demo đứng trước dấu câu trong mô tả; V60 hoàn thiện ghi chú thiết bị. Không sửa migration đã áp dụng.

ID, quan hệ, kết quả test, phân công, trạng thái ticket và trạng thái lưu trữ dự án giữ nguyên. Tài khoản đăng nhập và mật khẩu không đổi: ví dụ `syp.demo47.pm2`, `syp.demo47.tester01` vẫn đăng nhập như trước. Mật khẩu mặc định vẫn là `@test1234`; mật khẩu đã tự đổi được giữ nguyên. Chỉ tên hiển thị được bỏ nhãn Demo.

Form tạo dự án và API cho phép mã 2–32 ký tự, gồm chữ Latin, chữ số, `_`, `-`, `+` và khoảng trắng đơn giữa các phần. Không cho phép khoảng trắng đầu/cuối, nhiều khoảng trắng liên tiếp hoặc ký tự phân cách đường dẫn. Ví dụ hợp lệ: `S+`, `SPP`, `S+ Classic`.

Tên migration, tài liệu mô tả nguồn dữ liệu, bản sao lưu, audit và phiên bản tài nguyên cũ vẫn giữ mã gốc để truy vết. Đổi nhãn không thay đổi nguồn gốc: dữ liệu nhập trước đây vẫn là dữ liệu tổng hợp, không phải kết quả kiểm thử của khách hàng.
