# 3.3.1. Sơ đồ cấu trúc dữ liệu (DSD) — 35 bảng chính

Tài liệu trình bày DSD rút gọn gồm 35 bảng nghiệp vụ chính của hệ thống TMS tại Flyway V47. Phạm vi bao gồm tài khoản, dự án, thành viên, đợt kiểm thử, tài liệu test case, phân công và kết quả, Ticket Bug/QA, báo cáo và kho thiết bị. Các bảng được giữ nguyên tên và toàn bộ trường thực tế; chỉ vẽ các khóa ngoại có cả hai đầu nằm trong 35 bảng được chọn. Những FK tới bảng ngoài phạm vi vẫn được ghi rõ bên dưới từng bảng. Đây là một góc nhìn rút gọn để trình bày báo cáo, không phải thay đổi thiết kế hoặc xóa 69 bảng còn lại khỏi database.

Mã sơ đồ: `TMS-DSD-35-bang-chinh.dbml`. Sao chép toàn bộ vào trình soạn thảo DBML của dbdiagram.io. Sơ đồ giữ khóa ngoại đơn và ghép giữa 35 bảng chính. Các quan hệ đa hình không có FK trong database không được tự bổ sung đường nối.

# 3.3.2. Xác định các bảng chính

PK: khóa chính; FK: khóa ngoại; UNIQUE: duy nhất; NOT NULL: bắt buộc có giá trị; AUTO_INCREMENT: tự tăng. PK/UNIQUE/FK ghép áp dụng cho cả bộ trường, không phải từng trường riêng lẻ. Kiểu dữ liệu giữ đúng MySQL: tinyint(1) thường biểu diễn boolean; UUID được ứng dụng lưu trong varchar(36), không đổi thành kiểu uuid. Ràng buộc dưới đây là ràng buộc database, không thay thế các luật kiểm tra tại backend. Để tương thích bộ đọc DBML, công thức cột sinh và CHECK nằm trong note của cột/bảng; các công thức đầy đủ cũng được ghi trong tài liệu. DBML dùng vẽ DSD, không dùng thay migration Flyway.

## Tài khoản và phân quyền

### Bảng 3.10. Bảng identity_users (Tài khoản người dùng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | varchar(36) | PK; NOT NULL | Định danh bản ghi tài khoản người dùng. |
| username | varchar(64) | UNIQUE; NOT NULL | Tên đăng nhập. |
| display_name | varchar(100) | NOT NULL | Tên hiển thị. |
| password_hash | varchar(255) | NOT NULL | Mật khẩu đã băm; không lưu mật khẩu dạng rõ. |
| role_code | varchar(16) | NOT NULL; FK fk_identity_role; CHECK ck_identity_delegation | Mã vai trò tài khoản; tham chiếu identity_roles.code. |
| enabled | tinyint(1) | NOT NULL; DEFAULT 1 | Tài khoản có được phép hoạt động. |
| can_create_users | tinyint(1) | NOT NULL; DEFAULT 0; CHECK ck_identity_delegation | Quyền tạo tài khoản được cấp riêng. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa ngoại fk_identity_role: (role_code) → identity_roles(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_identity_delegation: ((`role_code` = 'PM') or (`can_create_users` = false)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:7.

### Bảng 3.11. Bảng identity_roles (Danh mục vai trò tài khoản)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(16) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| display_name | varchar(80) | NOT NULL | Tên hiển thị. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:1.

### Bảng 3.12. Bảng identity_profiles (Hồ sơ cá nhân)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| user_id | varchar(36) | PK; NOT NULL; FK fk_identity_profile_user | Tài khoản người dùng; tham chiếu identity_users.id. |
| email | varchar(254) | NULL được phép | Địa chỉ thư điện tử trong hồ sơ. |
| phone | varchar(30) | NULL được phép | Số điện thoại liên hệ. |
| job_title | varchar(100) | NULL được phép | Chức danh công việc. |
| department | varchar(100) | NULL được phép | Đơn vị hoặc phòng ban. |
| avatar | mediumblob | NULL được phép | Dữ liệu nhị phân ảnh đại diện. |
| profile_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản cập nhật hồ sơ cá nhân. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa ngoại fk_identity_profile_user: (user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V38__self_profiles.sql:1.

## Dự án và tài nguyên

### Bảng 3.13. Bảng projects (Dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi dự án. |
| code | varchar(32) | UNIQUE; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| description | varchar(500) | NULL được phép | Nội dung mô tả. |
| timezone | varchar(50) | NOT NULL; DEFAULT Asia/Ho_Chi_Minh | Múi giờ của dự án. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | varchar(36) | NOT NULL; FK fk_projects_created_by | Người tạo bản ghi; tham chiếu identity_users.id. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| updated_by | varchar(36) | NOT NULL; FK fk_projects_updated_by | Người cập nhật gần nhất; tham chiếu identity_users.id. |

Khóa ngoại fk_projects_created_by: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_projects_updated_by: (updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:7.

### Bảng 3.14. Bảng project_memberships (Thành viên dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_membership_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi thành viên dự án. |
| project_id | bigint | UNIQUE ghép uq_membership_project_id; UNIQUE ghép uq_membership_project_user; NOT NULL; FK fk_membership_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| user_id | varchar(36) | UNIQUE ghép uq_membership_project_user; NOT NULL; FK fk_membership_user | Tài khoản người dùng; tham chiếu identity_users.id. |
| project_role | varchar(16) | NOT NULL; DEFAULT MEMBER | Vai trò của thành viên trong dự án. |
| active | tinyint(1) | NOT NULL; DEFAULT 1 | Cờ đang hoạt động. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_membership_project_id: (project_id, id).

Khóa duy nhất ghép uq_membership_project_user: (project_id, user_id).

Khóa ngoại fk_membership_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_membership_user: (user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:2; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:25.

### Bảng 3.15. Bảng project_audit (Nhật ký thao tác dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi nhật ký thao tác dự án. |
| project_id | bigint | NULL được phép; FK fk_project_audit_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| actor_id | varchar(36) | NOT NULL; FK fk_project_audit_actor | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| entity_type | varchar(32) | NOT NULL | Loại đối tượng được tác động. |
| entity_id | bigint | NOT NULL | Định danh đối tượng, được diễn giải theo entity_type; không có FK cố định vì liên kết đa loại đối tượng. |
| action | varchar(32) | NOT NULL | Mã thao tác. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa ngoại fk_project_audit_actor: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_project_audit_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V15__create_device_inventory.sql:2; Backend/src/main/resources/db/migration/V5__review_project_integrity.sql:3.

### Bảng 3.16. Bảng project_lifecycle_decisions (Quyết định lưu trữ và khôi phục dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi quyết định lưu trữ và khôi phục dự án. |
| project_id | bigint | UNIQUE ghép uq_project_lifecycle_request; UNIQUE ghép uq_project_lifecycle_version; NOT NULL; FK fk_project_lifecycle_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| action | varchar(16) | NOT NULL; CHECK ck_project_lifecycle_action | Mã thao tác. |
| reason | varchar(2000) | NOT NULL; CHECK ck_project_lifecycle_reason | Lý do thực hiện thao tác. |
| expected_version | bigint | NOT NULL; CHECK ck_project_lifecycle_version | Phiên bản phía yêu cầu dùng để kiểm tra xung đột. |
| result_version | bigint | UNIQUE ghép uq_project_lifecycle_version; NOT NULL; CHECK ck_project_lifecycle_version | Phiên bản kết quả sau thao tác. |
| request_key | varchar(100) | UNIQUE ghép uq_project_lifecycle_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| payload_hash | char(64) | NOT NULL | Giá trị băm dữ liệu thao tác. |
| actor_id | varchar(36) | NOT NULL; FK fk_project_lifecycle_actor | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| decided_at | datetime(6) | NOT NULL | Thời điểm ra quyết định. |
| legacy_exception_snapshot | json | NULL được phép | Ảnh chụp ngoại lệ dữ liệu cũ khi quyết định vòng đời dự án. |

Khóa duy nhất ghép uq_project_lifecycle_request: (project_id, request_key).

Khóa duy nhất ghép uq_project_lifecycle_version: (project_id, result_version).

Khóa ngoại fk_project_lifecycle_actor: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_project_lifecycle_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_project_lifecycle_action: (`action` in ('ARCHIVE','REOPEN')).

CHECK ck_project_lifecycle_reason: (char_length(trim(`reason`)) > 0).

CHECK ck_project_lifecycle_version: ((`expected_version` >= 0) and (`result_version` = (`expected_version` + 1))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V21__project_lifecycle_decisions.sql:3; Backend/src/main/resources/db/migration/V40__project_archive_legacy_exception.sql:1.

### Bảng 3.17. Bảng milestones (Mốc tiến độ dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ms_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi mốc tiến độ dự án. |
| project_id | bigint | UNIQUE ghép uq_ms_project_code; UNIQUE ghép uq_ms_project_id; NOT NULL; FK fk_ms_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| code | varchar(32) | UNIQUE ghép uq_ms_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| starts_on | date | NULL được phép | Ngày bắt đầu dự kiến. |
| due_on | date | NULL được phép | Ngày đến hạn. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_ms_project_code: (project_id, code).

Khóa duy nhất ghép uq_ms_project_id: (project_id, id).

Khóa ngoại fk_ms_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:7; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:114.

### Bảng 3.18. Bảng project_notes (Ghi chú dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi ghi chú dự án. |
| project_id | bigint | NOT NULL; FK fk_project_notes_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| title | varchar(200) | NOT NULL | Tiêu đề. |
| body | text | NOT NULL | Nội dung văn bản. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_by | varchar(36) | NOT NULL; FK fk_project_notes_creator | Người tạo bản ghi; tham chiếu identity_users.id. |
| updated_by | varchar(36) | NOT NULL; FK fk_project_notes_editor | Người cập nhật gần nhất; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |

Khóa ngoại fk_project_notes_creator: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_project_notes_editor: (updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_project_notes_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:90.

## Báo cáo và dashboard

### Bảng 3.19. Bảng project_management_reports (Báo cáo quản lý kiểm thử)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi báo cáo quản lý kiểm thử. |
| project_id | bigint | NOT NULL; FK project_management_reports_ibfk_1; FK ghép project_management_reports_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu projects.id, testing_features.project_id. |
| feature_id | bigint | NULL được phép; FK ghép project_management_reports_ibfk_2 | Đợt kiểm thử hiện hành; tham chiếu testing_features.id. |
| title | varchar(255) | NOT NULL | Tiêu đề. |
| markdown | mediumtext | NOT NULL | Nội dung báo cáo ở dạng Markdown. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_by_user_id | varchar(36) | NOT NULL; FK project_management_reports_ibfk_3 | Tài khoản tạo bản ghi; tham chiếu identity_users.id. |
| updated_by_user_id | varchar(36) | NOT NULL; FK project_management_reports_ibfk_4 | Tài khoản cập nhật gần nhất; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| published_title | varchar(255) | NULL được phép | Tiêu đề đã công bố. |
| published_markdown | mediumtext | NULL được phép | Nội dung Markdown đã công bố. |
| published_at | datetime(6) | NULL được phép | Thời điểm công bố. |
| published_version | bigint | NULL được phép | Phiên bản nội dung được công bố. |

Khóa ngoại project_management_reports_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_management_reports_ibfk_2: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_management_reports_ibfk_3: (created_by_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_management_reports_ibfk_4: (updated_by_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:82; Backend/src/main/resources/db/migration/V44__guest_project_dashboard.sql:21.

## Đợt kiểm thử và tài liệu

### Bảng 3.20. Bảng testing_features (Đợt kiểm thử theo mô hình hiện hành)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_feature_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi đợt kiểm thử theo mô hình hiện hành. |
| project_id | bigint | UNIQUE ghép uq_feature_migration; UNIQUE ghép uq_feature_scope; NOT NULL; FK testing_features_ibfk_1; FK ghép testing_features_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu projects.id, test_cycles.project_id. |
| name | varchar(255) | NOT NULL; CHECK testing_features_chk_1 | Tên hiển thị. |
| environment | varchar(1000) | NOT NULL; DEFAULT  | Mô tả môi trường kiểm thử. |
| description | varchar(4000) | NOT NULL; DEFAULT  | Nội dung mô tả. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK testing_features_chk_1 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| migration_key | varchar(80) | UNIQUE ghép uq_feature_migration; NULL được phép | Khóa nhận diện dữ liệu chuyển đổi. |
| source_cycle_id | bigint | NULL được phép; FK ghép testing_features_ibfk_2 | Chu kỳ kiểm thử cũ làm nguồn chuyển đổi; tham chiếu test_cycles.id. |
| created_by | varchar(36) | NOT NULL; FK testing_features_ibfk_3 | Người tạo bản ghi; tham chiếu identity_users.id. |
| updated_by | varchar(36) | NOT NULL; FK testing_features_ibfk_4 | Người cập nhật gần nhất; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa duy nhất ghép uq_feature_migration: (project_id, migration_key).

Khóa duy nhất ghép uq_feature_scope: (project_id, id).

Khóa ngoại testing_features_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn testing_features_ibfk_2: (project_id, source_cycle_id) → test_cycles(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_features_ibfk_3: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_features_ibfk_4: (updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK testing_features_chk_1: ((char_length(trim(`name`)) > 0) and (`lock_version` >= 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:2.

### Bảng 3.21. Bảng feature_test_versions (Phiên bản kiểm thử của đợt)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_test_version_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên bản kiểm thử của đợt. |
| project_id | bigint | UNIQUE ghép uq_test_version_active_name; UNIQUE ghép uq_test_version_scope; NOT NULL; FK ghép feature_test_versions_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu testing_features.project_id. |
| feature_id | bigint | UNIQUE ghép uq_test_version_active_name; UNIQUE ghép uq_test_version_scope; NOT NULL; FK ghép feature_test_versions_ibfk_1 | Đợt kiểm thử hiện hành; tham chiếu testing_features.id. |
| name | varchar(255) | NOT NULL; CHECK feature_test_versions_chk_1 | Tên hiển thị. |
| created_by | varchar(36) | NOT NULL; FK feature_test_versions_ibfk_2 | Người tạo bản ghi; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| deleted_at | datetime(6) | NULL được phép | Thời điểm xóa mềm; NULL khi chưa xóa. |
| deleted_by | varchar(36) | NULL được phép; FK fk_test_version_deleted_by | Người thực hiện xóa mềm; tham chiếu identity_users.id. |
| active_name | varchar(255) | UNIQUE ghép uq_test_version_active_name; NULL được phép; GENERATED STORED AS (case when (`deleted_at` is null) then `name` else NULL end) | Tên được sinh khi chưa xóa mềm, dùng bảo đảm duy nhất giữa các bản ghi còn hiệu lực. |

Khóa duy nhất ghép uq_test_version_active_name: (project_id, feature_id, active_name).

Khóa duy nhất ghép uq_test_version_scope: (project_id, feature_id, id).

Khóa ngoại feature_test_versions_ibfk_1: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại feature_test_versions_ibfk_2: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_test_version_deleted_by: (deleted_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK feature_test_versions_chk_1: (char_length(trim(`name`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V35__feature_test_versions.sql:2; Backend/src/main/resources/db/migration/V36__soft_delete_feature_test_versions.sql:2.

### Bảng 3.22. Bảng feature_test_environments (Môi trường kiểm thử của đợt)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_environment_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi môi trường kiểm thử của đợt. |
| project_id | bigint | UNIQUE ghép uq_environment_active; UNIQUE ghép uq_environment_scope; NOT NULL; FK ghép feature_test_environments_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu testing_features.project_id. |
| feature_id | bigint | UNIQUE ghép uq_environment_active; UNIQUE ghép uq_environment_scope; NOT NULL; FK ghép feature_test_environments_ibfk_1 | Đợt kiểm thử hiện hành; tham chiếu testing_features.id. |
| name | varchar(255) | NOT NULL; CHECK feature_test_environments_chk_1 | Tên hiển thị. |
| created_by | varchar(36) | NOT NULL; FK feature_test_environments_ibfk_2 | Người tạo bản ghi; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| deleted_by | varchar(36) | NULL được phép; FK feature_test_environments_ibfk_3 | Người thực hiện xóa mềm; tham chiếu identity_users.id. |
| deleted_at | datetime(6) | NULL được phép | Thời điểm xóa mềm; NULL khi chưa xóa. |
| active_name | varchar(255) | UNIQUE ghép uq_environment_active; NULL được phép; GENERATED STORED AS if((`deleted_at` is null),`name`,NULL) | Tên được sinh khi chưa xóa mềm, dùng bảo đảm duy nhất giữa các bản ghi còn hiệu lực. |

Khóa duy nhất ghép uq_environment_active: (project_id, feature_id, active_name).

Khóa duy nhất ghép uq_environment_scope: (project_id, feature_id, id).

Khóa ngoại feature_test_environments_ibfk_1: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại feature_test_environments_ibfk_2: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại feature_test_environments_ibfk_3: (deleted_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK feature_test_environments_chk_1: (char_length(trim(`name`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V42__case_execution_context.sql:1.

### Bảng 3.23. Bảng import_batches (Tài liệu test case và lô nhập Excel)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_document_feature; UNIQUE ghép uq_ib_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi tài liệu test case và lô nhập excel. |
| project_id | bigint | UNIQUE ghép uq_document_feature; UNIQUE ghép uq_ib_project_id; NOT NULL; FK ghép fk_document_feature; FK ghép fk_document_source; FK fk_ib_project | Dự án sở hữu bản ghi; tham chiếu testing_features.project_id, import_batches.project_id, projects.id. |
| file_name | varchar(255) | NOT NULL | Tên file nhập. |
| file_checksum | varchar(64) | NOT NULL | Checksum file nhập. |
| status | varchar(32) | NOT NULL; DEFAULT PREVIEW | Trạng thái xử lý bản ghi. |
| mapping_version | varchar(32) | NOT NULL; DEFAULT 1.0 | Phiên bản ánh xạ cột khi nhập file. |
| total_rows | int | NOT NULL; DEFAULT 0 | Tổng số dòng được nhận diện khi nhập. |
| valid_rows | int | NOT NULL; DEFAULT 0 | Số dòng hợp lệ. |
| error_rows | int | NOT NULL; DEFAULT 0 | Số dòng lỗi. |
| staged_expires_at | datetime(6) | NOT NULL | Thời điểm hết hạn bản nhập tạm. |
| committed_at | datetime(6) | NULL được phép | Thời điểm xác nhận nhập dữ liệu. |
| imported_by | varchar(36) | NOT NULL; FK fk_ib_user | Tài khoản nhập tài liệu; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| sheet_name | varchar(255) | NULL được phép | Tên worksheet trong Excel. |
| source_workbook | mediumblob | NULL được phép | Nội dung nhị phân workbook đã nhập. |
| feature_id | bigint | UNIQUE ghép uq_document_clone; UNIQUE ghép uq_document_feature; NULL được phép; FK ghép fk_document_feature | Đợt kiểm thử hiện hành; tham chiếu testing_features.id. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| source_batch_id | bigint | UNIQUE ghép uq_document_clone; NULL được phép; FK ghép fk_document_source | Lô nhập hoặc tài liệu nguồn; tham chiếu import_batches.id. |

Khóa duy nhất ghép uq_document_clone: (feature_id, source_batch_id).

Khóa duy nhất ghép uq_document_feature: (project_id, feature_id, id).

Khóa duy nhất ghép uq_ib_project_id: (project_id, id).

Khóa ngoại fk_document_feature: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_document_source: (project_id, source_batch_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ib_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ib_user: (imported_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V12__retain_test_document_sources.sql:4; Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:13; Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:84.

### Bảng 3.24. Bảng import_rows (Dòng test case nhập và kết quả hiện tại)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ir_file_source; UNIQUE ghép uq_ir_project_case; UNIQUE ghép uq_ir_project_id; UNIQUE ghép uq_row_document_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi dòng test case nhập và kết quả hiện tại. |
| project_id | bigint | UNIQUE ghép uq_ir_file_source; UNIQUE ghép uq_ir_project_case; UNIQUE ghép uq_ir_project_id; UNIQUE ghép uq_row_document_scope; NOT NULL; FK ghép fk_ir_batch; FK ghép fk_ir_case; FK ghép fk_row_owned_case | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, test_cases.project_id. |
| batch_id | bigint | UNIQUE ghép uq_ir_batch_row; UNIQUE ghép uq_ir_file_source; UNIQUE ghép uq_row_clone; UNIQUE ghép uq_row_document_scope; NOT NULL; FK ghép fk_ir_batch; CHECK ck_row_owner | Lô nhập hoặc tài liệu chứa dòng; tham chiếu import_batches.id. |
| source_row_number | int | UNIQUE ghép uq_ir_batch_row; NOT NULL | Số dòng trong tài liệu nguồn. |
| source_case_key | varchar(64) | NULL được phép | Khóa test case lấy từ dòng nguồn. |
| suite_code | varchar(32) | NULL được phép | Mã nhóm test case lấy từ dữ liệu nhập. |
| raw_data_json | json | NOT NULL | Dữ liệu dòng nguồn và ánh xạ cột ở dạng JSON. |
| error_message | varchar(500) | NULL được phép | Thông báo lỗi kiểm tra dòng nhập. |
| is_valid | tinyint(1) | NOT NULL; DEFAULT 1 | Dòng nhập có hợp lệ hay không. |
| target_case_id | bigint | UNIQUE ghép uq_ir_file_source; UNIQUE ghép uq_ir_project_case; NULL được phép; FK ghép fk_ir_case; FK ghép fk_row_owned_case | Test case đích được tạo hoặc liên kết khi nhập; tham chiếu test_cases.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| result_status | varchar(16) | NOT NULL; DEFAULT UNEXECUTED; CHECK ck_ir_result_status | Kết quả kiểm thử hiện tại của dòng. |
| result_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_ir_result_version | Phiên bản kết quả sau thao tác. |
| result_updated_at | datetime(6) | NULL được phép | Thời điểm cập nhật kết quả gần nhất. |
| result_updated_by | varchar(36) | NULL được phép; FK fk_ir_result_actor | Tài khoản cập nhật kết quả gần nhất; tham chiếu identity_users.id. |
| result_request_key | varchar(36) | NULL được phép | Khóa chống ghi trùng lần cập nhật kết quả. |
| owning_document_id | bigint | NULL được phép; FK ghép fk_row_owned_case; CHECK ck_row_owner | Tài liệu sở hữu test case hoặc dòng nhập; tham chiếu test_cases.owning_document_id. |
| source_import_row_id | bigint | UNIQUE ghép uq_row_clone; NULL được phép | Dòng nhập nguồn trước sao chép. |

Khóa duy nhất ghép uq_ir_batch_row: (batch_id, source_row_number).

Khóa duy nhất ghép uq_ir_file_source: (project_id, batch_id, id, target_case_id).

Khóa duy nhất ghép uq_ir_project_case: (project_id, id, target_case_id).

Khóa duy nhất ghép uq_ir_project_id: (project_id, id).

Khóa duy nhất ghép uq_row_clone: (batch_id, source_import_row_id).

Khóa duy nhất ghép uq_row_document_scope: (project_id, batch_id, id).

Khóa ngoại fk_ir_batch: (project_id, batch_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ir_case: (project_id, target_case_id) → test_cases(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ir_result_actor: (result_updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_row_owned_case: (project_id, owning_document_id, target_case_id) → test_cases(project_id, owning_document_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_ir_result_status: (`result_status` in ('UNEXECUTED','OK','P','NG','FIXED','NA')).

CHECK ck_ir_result_version: (`result_version` >= 0).

CHECK ck_row_owner: ((`owning_document_id` is null) or (`owning_document_id` = `batch_id`)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V13__persist_document_results.sql:3; Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:3; Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:1; Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:2; Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:21; Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:105.

### Bảng 3.25. Bảng test_suites (Nhóm test case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ts_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi nhóm test case. |
| project_id | bigint | UNIQUE ghép uq_ts_project_code; UNIQUE ghép uq_ts_project_id; NOT NULL; FK ghép fk_ts_parent; FK fk_ts_project | Dự án sở hữu bản ghi; tham chiếu test_suites.project_id, projects.id. |
| code | varchar(32) | UNIQUE ghép uq_ts_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| description | varchar(500) | NULL được phép | Nội dung mô tả. |
| parent_id | bigint | NULL được phép; FK ghép fk_ts_parent | Nhóm test case cha; tham chiếu test_suites.id. |
| sort_order | int | NOT NULL; DEFAULT 0 | Thứ tự sắp xếp hiển thị. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa duy nhất ghép uq_ts_project_code: (project_id, code).

Khóa duy nhất ghép uq_ts_project_id: (project_id, id).

Khóa ngoại fk_ts_parent: (project_id, parent_id) → test_suites(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ts_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:6.

### Bảng 3.26. Bảng test_cases (Định danh test case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_case_document; UNIQUE ghép uq_tc_project_id; NOT NULL; AUTO_INCREMENT; FK ghép fk_tc_current_revision | Định danh bản ghi định danh test case; tham chiếu test_case_revisions.test_case_id. |
| project_id | bigint | UNIQUE ghép uq_case_document; UNIQUE ghép uq_tc_project_case_no; UNIQUE ghép uq_tc_project_id; NOT NULL; FK ghép fk_case_document; FK ghép fk_tc_current_revision; FK fk_tc_project; FK ghép fk_tc_suite | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, test_case_revisions.project_id, projects.id, test_suites.project_id. |
| case_no | varchar(32) | UNIQUE ghép uq_tc_project_case_no; NOT NULL | Mã test case trong dự án. |
| suite_id | bigint | NOT NULL; FK ghép fk_tc_suite | Nhóm test case; tham chiếu test_suites.id. |
| current_revision_id | bigint | NULL được phép; FK ghép fk_tc_current_revision | Phiên bản nội dung hiện tại; tham chiếu test_case_revisions.id. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| owning_document_id | bigint | UNIQUE ghép uq_case_document; NULL được phép; FK ghép fk_case_document | Tài liệu sở hữu test case hoặc dòng nhập; tham chiếu import_batches.id. |

Khóa duy nhất ghép uq_case_document: (project_id, owning_document_id, id).

Khóa duy nhất ghép uq_tc_project_case_no: (project_id, case_no).

Khóa duy nhất ghép uq_tc_project_id: (project_id, id).

Khóa ngoại fk_case_document: (project_id, owning_document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tc_current_revision: (project_id, id, current_revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tc_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tc_suite: (project_id, suite_id) → test_suites(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:18; Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:27; Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:78.

### Bảng 3.27. Bảng test_case_revisions (Phiên bản nội dung test case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_tcr_case_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên bản nội dung test case. |
| project_id | bigint | UNIQUE ghép uq_tcr_case_id; UNIQUE ghép uq_tcr_case_revision_no; NOT NULL; FK ghép fk_tcr_approved_by; FK ghép fk_tcr_case; FK ghép fk_tcr_created_by; FK ghép fk_tcr_reviewer; FK ghép fk_tcr_translator | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, test_cases.project_id. |
| test_case_id | bigint | UNIQUE ghép uq_tcr_case_id; UNIQUE ghép uq_tcr_case_revision_no; NOT NULL; FK ghép fk_tcr_case | Test case liên quan; tham chiếu test_cases.id. |
| revision_no | int | UNIQUE ghép uq_tcr_case_revision_no; NOT NULL | Số thứ tự phiên bản nội dung. |
| title_vi | longtext | NOT NULL | Tên đối tượng hoặc nội dung test case tiếng Việt. |
| preconditions_vi | longtext | NULL được phép | Điều kiện tiên quyết bằng tiếng Việt. |
| steps_vi | longtext | NOT NULL | Các bước kiểm thử bằng tiếng Việt. |
| expected_vi | longtext | NOT NULL | Kết quả mong đợi bằng tiếng Việt. |
| title_jp | longtext | NULL được phép | Tên đối tượng hoặc nội dung test case tiếng Nhật. |
| preconditions_jp | longtext | NULL được phép | Điều kiện tiên quyết bằng tiếng Nhật. |
| steps_jp | longtext | NULL được phép | Các bước kiểm thử bằng tiếng Nhật. |
| expected_jp | longtext | NULL được phép | Kết quả mong đợi bằng tiếng Nhật. |
| source_reference | longtext | NULL được phép | Thông tin tham chiếu nguồn. |
| translator_membership_id | bigint | NULL được phép; FK ghép fk_tcr_translator | Thành viên biên dịch test case; tham chiếu project_memberships.id. |
| reviewer_membership_id | bigint | NULL được phép; FK ghép fk_tcr_reviewer | Thành viên rà soát test case; tham chiếu project_memberships.id. |
| approved_at | datetime(6) | NULL được phép | Thời điểm phê duyệt nội dung. |
| approved_by | bigint | NULL được phép; FK ghép fk_tcr_approved_by | Người phê duyệt nội dung; tham chiếu project_memberships.id. |
| checksum | varchar(64) | NULL được phép | Giá trị kiểm tra tính toàn vẹn nội dung. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | bigint | NULL được phép; FK ghép fk_tcr_created_by; CHECK ck_tcr_author | Người tạo bản ghi; tham chiếu project_memberships.id. |
| created_by_user_id | varchar(36) | NULL được phép; FK fk_tcr_identity_author; CHECK ck_tcr_author | Tài khoản tạo bản ghi; tham chiếu identity_users.id. |

Khóa duy nhất ghép uq_tcr_case_id: (project_id, test_case_id, id).

Khóa duy nhất ghép uq_tcr_case_revision_no: (project_id, test_case_id, revision_no).

Khóa ngoại fk_tcr_approved_by: (project_id, approved_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tcr_case: (project_id, test_case_id) → test_cases(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tcr_created_by: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tcr_identity_author: (created_by_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tcr_reviewer: (project_id, reviewer_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_tcr_translator: (project_id, translator_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_tcr_author: ((`created_by` is not null) or (`created_by_user_id` is not null)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V26__test_case_import_identity_author.sql:3; Backend/src/main/resources/db/migration/V43__preserve_test_case_cell_content.sql:3; Backend/src/main/resources/db/migration/V4__create_test_case_library.sql:46.

### Bảng 3.28. Bảng test_document_owners (Người phụ trách tài liệu test case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_1; FK ghép test_document_owners_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, project_memberships.project_id. |
| document_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_1 | Tài liệu test case liên quan; tham chiếu import_batches.id. |
| membership_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_2 | Thành viên dự án; tham chiếu project_memberships.id. |

Khóa chính ghép PRIMARY: (project_id, document_id, membership_id).

Khóa ngoại test_document_owners_ibfk_1: (project_id, document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_owners_ibfk_2: (project_id, membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V41__document_owners_and_first_tester.sql:2.

### Bảng 3.29. Bảng test_document_assignments (Phân công kiểm thử từng dòng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, row_id); NOT NULL; FK ghép test_document_assignments_ibfk_1; FK ghép test_document_assignments_ibfk_2; FK ghép test_document_assignments_ibfk_3; FK ghép test_document_assignments_ibfk_4 | Dự án sở hữu bản ghi; tham chiếu import_rows.project_id, project_memberships.project_id. |
| document_id | bigint | NOT NULL; FK ghép test_document_assignments_ibfk_1 | Tài liệu test case liên quan; tham chiếu import_rows.batch_id. |
| row_id | bigint | PK ghép (project_id, row_id); NOT NULL; FK ghép test_document_assignments_ibfk_1 | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| assignee_membership_id | bigint | NULL được phép; FK ghép test_document_assignments_ibfk_2 | Thành viên dự án được phân công; tham chiếu project_memberships.id. |
| first_tester_membership_id | bigint | NULL được phép; FK ghép test_document_assignments_ibfk_3 | Thành viên kiểm thử đầu tiên; tham chiếu project_memberships.id. |
| latest_tester_membership_id | bigint | NULL được phép; FK ghép test_document_assignments_ibfk_4 | Thành viên kiểm thử gần nhất được ghi nhận; tham chiếu project_memberships.id. |
| assignee_user_id | varchar(36) | NULL được phép; FK test_document_assignments_ibfk_5 | Tài khoản được phân công; tham chiếu identity_users.id. |
| first_tester_user_id | varchar(36) | NULL được phép; FK test_document_assignments_ibfk_6 | Tài khoản kiểm thử đầu tiên; tham chiếu identity_users.id. |

Khóa chính ghép PRIMARY: (project_id, row_id).

Khóa ngoại test_document_assignments_ibfk_1: (project_id, document_id, row_id) → import_rows(project_id, batch_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignments_ibfk_2: (project_id, assignee_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignments_ibfk_3: (project_id, first_tester_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignments_ibfk_4: (project_id, latest_tester_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignments_ibfk_5: (assignee_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignments_ibfk_6: (first_tester_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:25; Backend/src/main/resources/db/migration/V41__document_owners_and_first_tester.sql:11.

### Bảng 3.30. Bảng test_document_case_contexts (Môi trường và version hiện tại của case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, row_id); NOT NULL; FK ghép test_document_case_contexts_ibfk_1; FK ghép test_document_case_contexts_ibfk_2; FK ghép test_document_case_contexts_ibfk_3; FK ghép test_document_case_contexts_ibfk_4 | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, import_rows.project_id, feature_test_versions.project_id, feature_test_environments.project_id. |
| feature_id | bigint | NOT NULL; FK ghép test_document_case_contexts_ibfk_1; FK ghép test_document_case_contexts_ibfk_3; FK ghép test_document_case_contexts_ibfk_4 | Đợt kiểm thử hiện hành; tham chiếu import_batches.feature_id, feature_test_versions.feature_id, feature_test_environments.feature_id. |
| document_id | bigint | NOT NULL; FK ghép test_document_case_contexts_ibfk_1; FK ghép test_document_case_contexts_ibfk_2 | Tài liệu test case liên quan; tham chiếu import_batches.id, import_rows.batch_id. |
| row_id | bigint | PK ghép (project_id, row_id); NOT NULL; FK ghép test_document_case_contexts_ibfk_2 | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| test_version_id | bigint | NULL được phép; FK ghép test_document_case_contexts_ibfk_3 | Phiên bản kiểm thử được chọn; tham chiếu feature_test_versions.id. |
| environment_id | bigint | NULL được phép; FK ghép test_document_case_contexts_ibfk_4 | Môi trường kiểm thử liên quan; tham chiếu feature_test_environments.id. |
| context_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản ngữ cảnh môi trường và version test. |

Khóa chính ghép PRIMARY: (project_id, row_id).

Khóa ngoại test_document_case_contexts_ibfk_1: (project_id, feature_id, document_id) → import_batches(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_case_contexts_ibfk_2: (project_id, document_id, row_id) → import_rows(project_id, batch_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_case_contexts_ibfk_3: (project_id, feature_id, test_version_id) → feature_test_versions(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_case_contexts_ibfk_4: (project_id, feature_id, environment_id) → feature_test_environments(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V42__case_execution_context.sql:12.

### Bảng 3.31. Bảng test_document_result_executions (Thông tin từng lần ghi kết quả case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, row_id, result_version); NOT NULL; FK ghép test_document_result_executions_ibfk_1; FK ghép test_document_result_executions_ibfk_2; FK ghép test_document_result_executions_ibfk_3; FK ghép test_document_result_executions_ibfk_5 | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, import_rows.project_id, feature_test_versions.project_id, feature_test_environments.project_id. |
| feature_id | bigint | NOT NULL; FK ghép test_document_result_executions_ibfk_1; FK ghép test_document_result_executions_ibfk_3; FK ghép test_document_result_executions_ibfk_5 | Đợt kiểm thử hiện hành; tham chiếu import_batches.feature_id, feature_test_versions.feature_id, feature_test_environments.feature_id. |
| document_id | bigint | NOT NULL; FK ghép test_document_result_executions_ibfk_1; FK ghép test_document_result_executions_ibfk_2 | Tài liệu test case liên quan; tham chiếu import_batches.id, import_rows.batch_id. |
| row_id | bigint | PK ghép (project_id, row_id, result_version); NOT NULL; FK ghép test_document_result_executions_ibfk_2 | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| result_version | bigint | PK ghép (project_id, row_id, result_version); NOT NULL; CHECK test_document_result_executions_chk_1 | Phiên bản kết quả sau thao tác. |
| test_version_id | bigint | NULL được phép; FK ghép test_document_result_executions_ibfk_3 | Phiên bản kiểm thử được chọn; tham chiếu feature_test_versions.id. |
| executed_on | date | NOT NULL | Ngày thực hiện kiểm thử. |
| audit_id | bigint | UNIQUE; NOT NULL; FK test_document_result_executions_ibfk_4 | Bản ghi nhật ký thao tác dự án; tham chiếu project_audit.id. |
| environment_id | bigint | NULL được phép; FK ghép test_document_result_executions_ibfk_5 | Môi trường kiểm thử liên quan; tham chiếu feature_test_environments.id. |

Khóa chính ghép PRIMARY: (project_id, row_id, result_version).

Khóa ngoại test_document_result_executions_ibfk_1: (project_id, feature_id, document_id) → import_batches(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_result_executions_ibfk_2: (project_id, document_id, row_id) → import_rows(project_id, batch_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_result_executions_ibfk_3: (project_id, feature_id, test_version_id) → feature_test_versions(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_result_executions_ibfk_4: (audit_id) → project_audit(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_result_executions_ibfk_5: (project_id, feature_id, environment_id) → feature_test_environments(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK test_document_result_executions_chk_1: (`result_version` > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V35__feature_test_versions.sql:12; Backend/src/main/resources/db/migration/V42__case_execution_context.sql:34.

## Ticket, Bug và QA

### Bảng 3.32. Bảng work_items (Ticket của dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_work_project_id; UNIQUE ghép uq_work_project_id_type; NOT NULL; AUTO_INCREMENT | Định danh bản ghi ticket của dự án. |
| project_id | bigint | UNIQUE ghép uq_work_number; UNIQUE ghép uq_work_project_id; UNIQUE ghép uq_work_project_id_type; UNIQUE ghép uq_work_request; NOT NULL; FK ghép fk_work_assignee; FK ghép fk_work_category; FK ghép fk_work_creator; FK ghép fk_work_editor; FK ghép fk_work_milestone; FK fk_work_project | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, categories.project_id, milestones.project_id, projects.id. |
| item_no | bigint | UNIQUE ghép uq_work_number; NOT NULL; CHECK ck_work_version | Số thứ tự Ticket trong dự án. |
| item_key | varchar(64) | UNIQUE; NOT NULL | Mã Ticket hiển thị. |
| item_type | varchar(16) | UNIQUE ghép uq_work_project_id_type; NOT NULL; CHECK ck_work_qa_status, ck_work_type | Loại Ticket. |
| title | varchar(300) | NOT NULL | Tiêu đề. |
| description | text | NOT NULL | Nội dung mô tả. |
| status_code | varchar(32) | NOT NULL; DEFAULT open; FK fk_work_status; CHECK ck_work_qa_status | Mã trạng thái; tham chiếu work_item_statuses.code. |
| priority_code | varchar(16) | NOT NULL; DEFAULT MEDIUM; CHECK ck_work_priority | Mức ưu tiên Ticket. |
| category_id | bigint | NULL được phép; FK ghép fk_work_category | Danh mục phân loại Ticket; tham chiếu categories.id. |
| milestone_id | bigint | NULL được phép; FK ghép fk_work_milestone | Mốc tiến độ liên quan; tham chiếu milestones.id. |
| assignee_membership_id | bigint | NULL được phép; FK ghép fk_work_assignee | Thành viên dự án được phân công; tham chiếu project_memberships.id. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_work_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_by | bigint | NULL được phép; FK ghép fk_work_creator | Người tạo bản ghi; tham chiếu project_memberships.id. |
| updated_by | bigint | NULL được phép; FK ghép fk_work_editor | Người cập nhật gần nhất; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| request_key | varchar(64) | UNIQUE ghép uq_work_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |

Khóa duy nhất ghép uq_work_number: (project_id, item_no).

Khóa duy nhất ghép uq_work_project_id: (project_id, id).

Khóa duy nhất ghép uq_work_project_id_type: (project_id, id, item_type).

Khóa duy nhất ghép uq_work_request: (project_id, request_key).

Khóa ngoại fk_work_assignee: (project_id, assignee_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_work_category: (project_id, category_id) → categories(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_creator: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_editor: (project_id, updated_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_milestone: (project_id, milestone_id) → milestones(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_status: (status_code) → work_item_statuses(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_work_priority: (`priority_code` in ('HIGH','MEDIUM','LOW')).

CHECK ck_work_qa_status: ((`item_type` <> 'QA') or (`status_code` in ('open','progress','clarify','resolved','recheck','closed'))).

CHECK ck_work_type: (`item_type` in ('BUG','REQUEST','TASK','IMPROVEMENT','QA')).

CHECK ck_work_version: ((`lock_version` >= 0) and (`item_no` > 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:2; Backend/src/main/resources/db/migration/V18__qa_work_items.sql:3; Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:64; Backend/src/main/resources/db/migration/V7__create_work_items.sql:24.

### Bảng 3.33. Bảng work_item_feature_context (Ngữ cảnh và trạng thái Ticket hiện hành)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép fk_ticket_coordinator; FK ghép work_item_feature_context_ibfk_1; FK ghép work_item_feature_context_ibfk_2; FK ghép work_item_feature_context_ibfk_3; FK ghép work_item_feature_context_ibfk_4 | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id, testing_features.project_id, import_batches.project_id, import_rows.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép work_item_feature_context_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| feature_id | bigint | NOT NULL; FK ghép work_item_feature_context_ibfk_2; FK ghép work_item_feature_context_ibfk_3 | Đợt kiểm thử hiện hành; tham chiếu testing_features.id, import_batches.feature_id. |
| document_id | bigint | NULL được phép; FK ghép work_item_feature_context_ibfk_3; FK ghép work_item_feature_context_ibfk_4; CHECK work_item_feature_context_chk_1 | Tài liệu test case liên quan; tham chiếu import_batches.id, import_rows.batch_id. |
| row_id | bigint | NULL được phép; FK ghép work_item_feature_context_ibfk_4; CHECK work_item_feature_context_chk_1 | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| monkey | tinyint(1) | NOT NULL; DEFAULT 0 | Cờ Ticket phát sinh từ kiểm thử tự do, không bắt buộc gắn một case. |
| deleted_at | datetime(6) | NULL được phép | Thời điểm xóa mềm; NULL khi chưa xóa. |
| created_by_user_id | varchar(36) | NOT NULL; FK work_item_feature_context_ibfk_5 | Tài khoản tạo bản ghi; tham chiếu identity_users.id. |
| ticket_state | varchar(32) | NULL được phép; CHECK ck_ticket_closure, ck_ticket_state | Trạng thái Ticket theo quy trình hiện hành. |
| closure_reason | varchar(32) | NULL được phép; CHECK ck_ticket_closure | Lý do đóng Ticket. |
| coordinator_membership_id | bigint | NULL được phép; FK ghép fk_ticket_coordinator | Thành viên điều phối Bug; tham chiếu project_memberships.id. |
| verifier_user_id | varchar(36) | NULL được phép; FK fk_ticket_verifier | Tài khoản được giao xác minh; tham chiếu identity_users.id. |
| preconditions | text | NULL được phép | Điều kiện tiên quyết để tái hiện. |
| frequency | varchar(1000) | NULL được phép | Tần suất xảy ra lỗi do người kiểm thử ghi. |
| environment | varchar(1000) | NULL được phép | Mô tả môi trường kiểm thử. |
| device | varchar(1000) | NULL được phép | Mô tả thiết bị kiểm thử. |
| test_version_id | bigint | NULL được phép | Phiên bản kiểm thử được chọn. |
| test_version_name | varchar(255) | NULL được phép | Tên phiên bản kiểm thử tại thời điểm ghi nhận. |
| executed_on | date | NULL được phép | Ngày thực hiện kiểm thử. |
| test_object | longtext | NULL được phép | Đối tượng được kiểm thử. |
| case_reference | varchar(255) | NULL được phép | Số hoặc tham chiếu case trong tài liệu. |
| start_on | date | NULL được phép; CHECK ck_ticket_dates | Ngày bắt đầu công việc. |
| due_on | date | NULL được phép; CHECK ck_ticket_dates | Ngày đến hạn. |
| estimated_hours | decimal(10,2) | NULL được phép; CHECK ck_ticket_effort | Số giờ công dự kiến. |
| actual_hours | decimal(10,2) | NULL được phép; CHECK ck_ticket_effort | Số giờ công thực tế được ghi nhận. |

Khóa chính ghép PRIMARY: (project_id, work_item_id).

Khóa ngoại fk_ticket_coordinator: (project_id, coordinator_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ticket_verifier: (verifier_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_context_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_context_ibfk_2: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_context_ibfk_3: (project_id, feature_id, document_id) → import_batches(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_context_ibfk_4: (project_id, document_id, row_id) → import_rows(project_id, batch_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_context_ibfk_5: (created_by_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_ticket_closure: (((`ticket_state` is null) and (`closure_reason` is null)) or ((`ticket_state` is not null) and (((`ticket_state` = 'CLOSED') and (`closure_reason` is not null) and (`closure_reason` in ('PROCESSED','FIXED','CANNOT_REPRODUCE','WONT_FIX','UNSUPPORTED'))) or ((`ticket_state` in ('SPEC_CONFIRM','NEW','IN_PROGRESS','WAITING_CONFIRM')) and (`closure_reason` is null))))).

CHECK ck_ticket_dates: ((`due_on` is null) or (`start_on` is null) or (`due_on` >= `start_on`)).

CHECK ck_ticket_effort: (((`estimated_hours` is null) or (`estimated_hours` >= 0)) and ((`actual_hours` is null) or (`actual_hours` >= 0))).

CHECK ck_ticket_state: ((`ticket_state` is null) or (`ticket_state` in ('SPEC_CONFIRM','NEW','IN_PROGRESS','WAITING_CONFIRM','CLOSED'))).

CHECK work_item_feature_context_chk_1: ((`row_id` is null) or (`document_id` is not null)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:66; Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:2; Backend/src/main/resources/db/migration/V43__preserve_test_case_cell_content.sql:20; Backend/src/main/resources/db/migration/V45__ticket_comment_files_and_planning.sql:1.

### Bảng 3.34. Bảng work_item_feature_history (Lịch sử thao tác và bình luận Ticket hiện hành)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ticket_history_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử thao tác và bình luận ticket hiện hành. |
| project_id | bigint | UNIQUE ghép uq_ticket_history_scope; NOT NULL; FK ghép work_item_feature_history_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu work_items.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_ticket_history_scope; NOT NULL; FK ghép work_item_feature_history_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| event_type | varchar(64) | NOT NULL | Loại sự kiện lịch sử. |
| before_json | json | NULL được phép | Ảnh chụp dữ liệu trước thao tác ở dạng JSON. |
| after_json | json | NULL được phép | Ảnh chụp dữ liệu sau thao tác ở dạng JSON. |
| actor_user_id | varchar(36) | NOT NULL; FK work_item_feature_history_ibfk_2 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép uq_ticket_history_scope: (project_id, work_item_id, id).

Khóa ngoại work_item_feature_history_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại work_item_feature_history_ibfk_2: (actor_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:76; Backend/src/main/resources/db/migration/V45__ticket_comment_files_and_planning.sql:18.

### Bảng 3.35. Bảng ticket_comment_attachments (Tệp đính kèm bình luận Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | char(36) | PK; NOT NULL | Định danh bản ghi tệp đính kèm bình luận ticket. |
| project_id | bigint | NOT NULL; FK ghép ticket_comment_attachments_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu work_item_feature_history.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép ticket_comment_attachments_ibfk_1 | Ticket liên quan; tham chiếu work_item_feature_history.work_item_id. |
| history_id | bigint | NOT NULL; FK ghép ticket_comment_attachments_ibfk_1 | Bản ghi lịch sử Ticket; tham chiếu work_item_feature_history.id. |
| original_name | varchar(255) | NOT NULL | Tên gốc của tệp đính kèm. |
| media_type | varchar(100) | NOT NULL | Loại nội dung MIME của tệp. |
| byte_size | bigint | NOT NULL; CHECK ck_ticket_file_size | Kích thước tệp tính bằng byte. |
| sha256 | char(64) | NOT NULL | Mã băm SHA-256 của tệp. |
| uploaded_by_user_id | varchar(36) | NOT NULL; FK ticket_comment_attachments_ibfk_2 | Tài khoản tải tệp lên; tham chiếu identity_users.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa ngoại ticket_comment_attachments_ibfk_1: (project_id, work_item_id, history_id) → work_item_feature_history(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_comment_attachments_ibfk_2: (uploaded_by_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_ticket_file_size: ((`byte_size` > 0) and (`byte_size` <= 20971520)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V45__ticket_comment_files_and_planning.sql:19.

### Bảng 3.36. Bảng ticket_milestones (Liên kết Ticket với các mốc tiến độ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_1; FK ghép ticket_milestones_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu work_items.project_id, milestones.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| milestone_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_2 | Mốc tiến độ liên quan; tham chiếu milestones.id. |

Khóa chính ghép PRIMARY: (project_id, work_item_id, milestone_id).

Khóa ngoại ticket_milestones_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_milestones_ibfk_2: (project_id, milestone_id) → milestones(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V45__ticket_comment_files_and_planning.sql:9.

### Bảng 3.37. Bảng ticket_notifications (Thông báo Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi thông báo ticket. |
| project_id | bigint | NOT NULL; FK ghép ticket_notifications_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu work_items.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép ticket_notifications_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| recipient_user_id | varchar(36) | NOT NULL; FK ticket_notifications_ibfk_2 | Tài khoản nhận thông báo; tham chiếu identity_users.id. |
| actor_user_id | varchar(36) | NOT NULL; FK ticket_notifications_ibfk_3 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| message | varchar(1000) | NOT NULL | Nội dung thông báo. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| read_at | datetime(6) | NULL được phép | Thời điểm người nhận đã đọc. |

Khóa ngoại ticket_notifications_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_notifications_ibfk_2: (recipient_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_notifications_ibfk_3: (actor_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:56.

### Bảng 3.38. Bảng ticket_responsibilities (Phân công đầu mối xác nhận spec và điều phối Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, membership_id); NOT NULL; FK ghép ticket_responsibilities_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id. |
| membership_id | bigint | PK ghép (project_id, membership_id); NOT NULL; FK ghép ticket_responsibilities_ibfk_1 | Thành viên dự án; tham chiếu project_memberships.id. |
| spec_reviewer | tinyint(1) | NOT NULL; DEFAULT 0 | Được phân công làm đầu mối xác nhận đặc tả. |
| bug_coordinator | tinyint(1) | NOT NULL; DEFAULT 0 | Được phân công làm đầu mối điều phối Bug. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ticket_responsibilities_chk_1 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa chính ghép PRIMARY: (project_id, membership_id).

Khóa ngoại ticket_responsibilities_ibfk_1: (project_id, membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ticket_responsibilities_chk_1: (`lock_version` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:39.

### Bảng 3.39. Bảng work_item_statuses (Danh mục trạng thái Ticket nền)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(32) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| label_vi | varchar(80) | NOT NULL | Nhãn hiển thị tiếng Việt. |
| color | char(7) | NOT NULL | Màu hiển thị trạng thái. |
| sort_order | int | NOT NULL | Thứ tự sắp xếp hiển thị. |
| terminal | tinyint(1) | NOT NULL | Cờ trạng thái kết thúc của danh mục nền. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:2.

### Bảng 3.40. Bảng work_item_policy_versions (Phiên bản chính sách kiểm tra Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(32) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| definition_json | json | NOT NULL | Nội dung định nghĩa chính sách dạng JSON. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:16.

### Bảng 3.41. Bảng bug_details (Nội dung chi tiết Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép fk_bug_build; FK ghép fk_bug_device; FK ghép fk_bug_env; FK ghép fk_bug_fixed_build; FK ghép fk_bug_revision; FK ghép fk_bug_rule_version; FK ghép fk_bug_work | Dự án sở hữu bản ghi; tham chiếu builds.project_id, devices.project_id, environments.project_id, test_case_revisions.project_id, rule_versions.project_id, work_items.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép fk_bug_work | Ticket liên quan; tham chiếu work_items.id. |
| item_type | varchar(16) | NOT NULL; DEFAULT BUG; FK ghép fk_bug_work; CHECK ck_bug_type | Loại Ticket; tham chiếu work_items.item_type. |
| policy_version | varchar(32) | NOT NULL; FK fk_bug_policy | Mã phiên bản chính sách Ticket; tham chiếu work_item_policy_versions.code. |
| steps | text | NOT NULL; CHECK ck_bug_text | Các bước tái hiện lỗi. |
| expected_result | text | NOT NULL; CHECK ck_bug_text | Kết quả mong đợi. |
| actual_result | text | NOT NULL; CHECK ck_bug_text | Kết quả thực tế được ghi nhận. |
| build_id | bigint | NULL được phép; FK ghép fk_bug_build | Bản build dùng cho thao tác; tham chiếu builds.id. |
| environment_id | bigint | NULL được phép; FK ghép fk_bug_env | Môi trường kiểm thử liên quan; tham chiếu environments.id. |
| device_id | bigint | NULL được phép; FK ghép fk_bug_device | Thiết bị kiểm thử theo danh mục dự án; tham chiếu devices.id. |
| test_case_id | bigint | NULL được phép; FK ghép fk_bug_revision; CHECK ck_bug_source | Test case liên quan; tham chiếu test_case_revisions.test_case_id. |
| revision_id | bigint | NULL được phép; FK ghép fk_bug_revision; CHECK ck_bug_source | Phiên bản test case được sử dụng; tham chiếu test_case_revisions.id. |
| standalone_reason | varchar(1000) | NOT NULL; CHECK ck_bug_source | Lý do tạo Bug độc lập với lần thực thi. |
| fixed_build_id | bigint | NULL được phép; FK ghép fk_bug_fixed_build | Bản build đã sửa lỗi; tham chiếu builds.id. |
| context_snapshot | json | NOT NULL | Ảnh chụp ngữ cảnh khi ghi nhận thao tác. |
| rule_version_id | bigint | NULL được phép; FK ghép fk_bug_rule_version | Phiên bản bộ quy tắc áp dụng; tham chiếu rule_versions.id. |
| converted_from_qa | tinyint(1) | NOT NULL; DEFAULT 0; CHECK ck_bug_text | Cờ Bug được chuyển đổi từ QA. |

Khóa chính ghép PRIMARY: (project_id, work_item_id).

Khóa ngoại ngoài phạm vi DSD rút gọn fk_bug_build: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_bug_device: (project_id, device_id) → devices(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_bug_env: (project_id, environment_id) → environments(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_bug_fixed_build: (project_id, fixed_build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_policy: (policy_version) → work_item_policy_versions(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_revision: (project_id, test_case_id, revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_bug_rule_version: (project_id, rule_version_id) → rule_versions(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_work: (project_id, work_item_id, item_type) → work_items(project_id, id, item_type); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_bug_source: (((`test_case_id` is not null) and (`revision_id` is not null)) or ((`test_case_id` is null) and (`revision_id` is null) and (char_length(trim(`standalone_reason`)) > 0))).

CHECK ck_bug_text: ((`converted_from_qa` = true) or ((char_length(trim(`steps`)) > 0) and (char_length(trim(`expected_result`)) > 0) and (char_length(trim(`actual_result`)) > 0))).

CHECK ck_bug_type: (`item_type` = 'BUG').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:11; Backend/src/main/resources/db/migration/V11__version_project_settings.sql:12; Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:65; Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:34; Backend/src/main/resources/db/migration/V7__create_work_items.sql:64.

### Bảng 3.42. Bảng qa_details (Nội dung chi tiết câu hỏi QA)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép fk_qa_current_answer_exact; FK ghép fk_qa_current_confirmation; FK ghép fk_qa_document; FK ghép fk_qa_group_document; FK ghép fk_qa_group_exact; FK ghép fk_qa_group_run; FK ghép fk_qa_revision; FK ghép fk_qa_run; FK ghép fk_qa_work_identity; FK ghép fk_qa_work_type | Dự án sở hữu bản ghi; tham chiếu qa_answers.project_id, qa_confirmations.project_id, import_batches.project_id, file_work_groups.project_id, file_work_group_items.project_id, test_case_revisions.project_id, run_items.project_id, work_items.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép fk_qa_current_answer_exact; FK ghép fk_qa_current_confirmation; FK ghép fk_qa_work_identity; FK ghép fk_qa_work_type | Ticket liên quan; tham chiếu qa_answers.work_item_id, qa_confirmations.work_item_id, work_items.id. |
| item_type | varchar(16) | NULL được phép; DEFAULT QA; FK ghép fk_qa_work_type; CHECK ck_qa_type | Loại Ticket; tham chiếu work_items.item_type. |
| question | text | NOT NULL; CHECK ck_qa_question | Nội dung câu hỏi QA. |
| document_id | bigint | NULL được phép; FK ghép fk_qa_document; FK ghép fk_qa_group_document | Tài liệu test case liên quan; tham chiếu import_batches.id, file_work_groups.document_id. |
| group_id | bigint | NULL được phép; FK ghép fk_qa_group_document; FK ghép fk_qa_group_exact; FK ghép fk_qa_group_run | Nhóm công việc tài liệu; tham chiếu file_work_groups.id, file_work_group_items.group_id. |
| run_item_id | bigint | NULL được phép; FK ghép fk_qa_group_run; FK ghép fk_qa_run | Hạng mục thực thi kiểm thử; tham chiếu file_work_group_items.run_item_id, run_items.id. |
| test_case_id | bigint | NULL được phép; FK ghép fk_qa_revision; CHECK ck_qa_revision_pair | Test case liên quan; tham chiếu test_case_revisions.test_case_id. |
| revision_id | bigint | NULL được phép; FK ghép fk_qa_revision; CHECK ck_qa_revision_pair | Phiên bản test case được sử dụng; tham chiếu test_case_revisions.id. |
| context_snapshot | json | NOT NULL | Ảnh chụp ngữ cảnh khi ghi nhận thao tác. |
| generation | bigint | NOT NULL; DEFAULT 0; FK ghép fk_qa_current_answer_exact; FK ghép fk_qa_current_confirmation; CHECK ck_qa_generation | Thế hệ xử lý câu hỏi QA; tham chiếu qa_answers.generation, qa_confirmations.generation. |
| current_answer_id | bigint | NULL được phép; FK ghép fk_qa_current_answer_exact; FK ghép fk_qa_current_confirmation; CHECK ck_qa_confirmation_pointer | Câu trả lời QA hiện tại; tham chiếu qa_answers.id, qa_confirmations.answer_id. |
| current_confirmation_id | bigint | NULL được phép; FK ghép fk_qa_current_confirmation; CHECK ck_qa_confirmation_pointer | Lần xác nhận QA hiện tại; tham chiếu qa_confirmations.id. |

Khóa chính ghép PRIMARY: (project_id, work_item_id).

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_current_answer_exact: (current_answer_id, project_id, work_item_id, generation) → qa_answers(id, project_id, work_item_id, generation); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_current_confirmation: (project_id, work_item_id, generation, current_answer_id, current_confirmation_id) → qa_confirmations(project_id, work_item_id, generation, answer_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_document: (project_id, document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_group_document: (project_id, group_id, document_id) → file_work_groups(project_id, id, document_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_group_exact: (group_id, project_id) → file_work_groups(id, project_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_group_run: (project_id, group_id, run_item_id) → file_work_group_items(project_id, group_id, run_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_revision: (project_id, test_case_id, revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ngoài phạm vi DSD rút gọn fk_qa_run: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_work_identity: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_work_type: (project_id, work_item_id, item_type) → work_items(project_id, id, item_type); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_qa_confirmation_pointer: ((`current_confirmation_id` is null) or (`current_answer_id` is not null)).

CHECK ck_qa_generation: (`generation` >= 0).

CHECK ck_qa_question: (char_length(trim(`question`)) > 0).

CHECK ck_qa_revision_pair: (((`test_case_id` is null) and (`revision_id` is null)) or ((`test_case_id` is not null) and (`revision_id` is not null))).

CHECK ck_qa_type: (`item_type` = 'QA').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:6; Backend/src/main/resources/db/migration/V18__qa_work_items.sql:71; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:8; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:13; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:20; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:24; Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:31.

## Thiết bị và cấu hình

### Bảng 3.43. Bảng device_assets (Kho thiết bị vật lý)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi kho thiết bị vật lý. |
| asset_code | varchar(64) | UNIQUE; NOT NULL | Mã thiết bị trong kho vật lý. |
| type | varchar(16) | NOT NULL; CHECK ck_asset_type | Loại thiết bị vật lý. |
| model | varchar(100) | NOT NULL | Model thiết bị. |
| serial | varchar(100) | UNIQUE; NULL được phép | Số sê-ri thiết bị. |
| os_name | varchar(50) | NULL được phép | Tên hệ điều hành. |
| os_version | varchar(50) | NULL được phép | Phiên bản hệ điều hành. |
| condition_code | varchar(16) | NOT NULL; DEFAULT AVAILABLE; CHECK ck_asset_condition | Tình trạng thiết bị. |
| notes | varchar(1000) | NULL được phép | Ghi chú bổ sung. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | varchar(36) | NOT NULL; FK device_assets_ibfk_1 | Người tạo bản ghi; tham chiếu identity_users.id. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| updated_by | varchar(36) | NOT NULL; FK device_assets_ibfk_2 | Người cập nhật gần nhất; tham chiếu identity_users.id. |

Khóa ngoại device_assets_ibfk_1: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại device_assets_ibfk_2: (updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_asset_condition: (`condition_code` in ('AVAILABLE','MAINTENANCE','RETIRED')).

CHECK ck_asset_type: (`type` in ('IPAD','IPHONE','ANDROID','TABLET','OTHER')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V15__create_device_inventory.sql:3; Backend/src/main/resources/db/migration/V46__add_tablet_inventory_type.sql:2.

### Bảng 3.44. Bảng device_allocations (Bàn giao và thu hồi thiết bị dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_allocation_project_asset; UNIQUE ghép uq_allocation_session_context; NOT NULL; AUTO_INCREMENT | Định danh bản ghi bàn giao và thu hồi thiết bị dự án. |
| asset_id | bigint | UNIQUE ghép uq_allocation_project_asset; UNIQUE ghép uq_allocation_session_context; NOT NULL; FK device_allocations_ibfk_1 | Thiết bị vật lý trong kho; tham chiếu device_assets.id. |
| project_id | bigint | UNIQUE ghép uq_allocation_project_asset; UNIQUE ghép uq_allocation_session_context; NOT NULL; FK device_allocations_ibfk_2; FK ghép device_allocations_ibfk_3 | Dự án sở hữu bản ghi; tham chiếu projects.id, project_memberships.project_id. |
| recipient_membership_id | bigint | UNIQUE ghép uq_allocation_session_context; NOT NULL; FK ghép device_allocations_ibfk_3 | Thành viên dự án nhận thiết bị; tham chiếu project_memberships.id. |
| assigned_at | datetime(6) | NOT NULL | Thời điểm bàn giao hoặc phân công. |
| assigned_by | varchar(36) | NOT NULL; FK device_allocations_ibfk_4 | Người bàn giao hoặc phân công; tham chiếu identity_users.id. |
| expected_return_on | date | NULL được phép | Ngày dự kiến trả thiết bị. |
| handover_note | varchar(1000) | NULL được phép | Ghi chú bàn giao. |
| returned_at | datetime(6) | NULL được phép; CHECK ck_allocation_return | Thời điểm thu hồi thiết bị. |
| returned_by | varchar(36) | NULL được phép; FK device_allocations_ibfk_5; CHECK ck_allocation_return | Người ghi nhận thu hồi; tham chiếu identity_users.id. |
| returned_condition | varchar(16) | NULL được phép; CHECK ck_allocation_return, ck_return_condition | Tình trạng thiết bị khi thu hồi. |
| return_note | varchar(1000) | NULL được phép | Ghi chú thu hồi. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| active_asset_id | bigint | UNIQUE; NULL được phép; GENERATED STORED AS (case when (`returned_at` is null) then `asset_id` else NULL end) | Mã thiết bị được sinh khi bản ghi còn hoạt động, phục vụ ngăn cấp trùng. |

Khóa duy nhất ghép uq_allocation_project_asset: (project_id, id, asset_id).

Khóa duy nhất ghép uq_allocation_session_context: (project_id, id, asset_id, recipient_membership_id).

Khóa ngoại device_allocations_ibfk_1: (asset_id) → device_assets(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại device_allocations_ibfk_2: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại device_allocations_ibfk_3: (project_id, recipient_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại device_allocations_ibfk_4: (assigned_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại device_allocations_ibfk_5: (returned_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_allocation_return: (((`returned_at` is null) and (`returned_by` is null) and (`returned_condition` is null)) or ((`returned_at` is not null) and (`returned_by` is not null) and (`returned_condition` is not null))).

CHECK ck_return_condition: (`returned_condition` in ('AVAILABLE','MAINTENANCE','RETIRED')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V15__create_device_inventory.sql:19; Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:5; Backend/src/main/resources/db/migration/V28__global_admin_execution_attribution.sql:4.

# Phạm vi được lược bỏ

Bản này không trình bày các bảng phiên đăng nhập, giới hạn đăng nhập, biên nhận lệnh, migration, tích hợp AI/Redmine, số liệu dashboard phụ và chu trình execution/retest cũ. View ticket_workflow_metrics cũng được bỏ khỏi sơ đồ vì là dữ liệu tính toán. Việc lược bỏ phục vụ trình bày, không khẳng định các bảng đó không còn cần thiết.

Ví dụ: bug_details còn các trường build_id, device_id, environment_id của mô hình nền; FK của các trường này vẫn tồn tại trong MySQL nhưng không vẽ đường nối vì bảng đích nằm ngoài 35 bảng. Không chuyển nhầm environment_id của bug_details sang feature_test_environments và không thay thiết bị cấu hình cũ bằng kho device_assets. Bản đầy đủ tại ../dsd-v47/ giữ toàn bộ liên kết để đối chiếu.

# Căn cứ và giới hạn kiểm chứng

Nguồn chính là metadata schema local đã chạy đến V47 và các migration được liệt kê dưới từng bảng. Chỉ đọc metadata và lịch sử Flyway; không xuất hàng dữ liệu nghiệp vụ hoặc mật khẩu. Các mô tả giải thích vai trò trường theo cấu trúc và cách đặt tên trong implementation; danh sách giá trị hợp lệ phải đọc CHECK/FK tương ứng, không suy diễn từ dữ liệu mẫu.

DBML dùng cú pháp công bố tại https://dbml.dbdiagram.io/docs/ và được kiểm tra bằng @dbml/core. Không dùng file DBML sinh ngược migration thay cho lịch sử Flyway. Chưa xác nhận bố cục tự động trên tài khoản dbdiagram.io của người dùng; cần sắp xếp/thu gọn nhóm khi xuất ảnh 35 bảng chính.
