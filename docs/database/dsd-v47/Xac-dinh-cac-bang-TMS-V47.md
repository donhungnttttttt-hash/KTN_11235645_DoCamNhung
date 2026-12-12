# 3.3.1. Sơ đồ cấu trúc dữ liệu (DSD)

Tài liệu xác định cấu trúc dữ liệu vật lý của hệ thống TMS tại Flyway V47, đối chiếu trực tiếp information_schema của MySQL ngày 19/11/2026. Sơ đồ có 104 bảng, 998 trường, 265 khóa ngoại và 100 CHECK. View ticket_workflow_metrics được trình bày riêng vì không phải bảng lưu dữ liệu. Các bảng nền và bảng thuộc luồng cũ vẫn được giữ đúng cấu trúc thực tế; sự hiện diện trong DSD không có nghĩa tất cả đang là luồng thao tác chính trên giao diện.

Mã sơ đồ: `TMS-DSD-V47.dbml`. Sao chép toàn bộ vào trình soạn thảo DBML của dbdiagram.io. Sơ đồ giữ đầy đủ khóa ngoại đơn và ghép. Các quan hệ đa hình không có FK trong database không được tự bổ sung đường nối.

# 3.3.2. Xác định các bảng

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

### Bảng 3.13. Bảng identity_audit (Nhật ký xác thực và quản trị tài khoản)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | varchar(36) | PK; NOT NULL | Định danh bản ghi nhật ký xác thực và quản trị tài khoản. |
| actor_id | varchar(36) | NULL được phép; FK fk_identity_audit_actor | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| subject_id | varchar(36) | NULL được phép; FK fk_identity_audit_subject | Tài khoản là đối tượng của thao tác; tham chiếu identity_users.id. |
| event_code | varchar(40) | NOT NULL | Mã sự kiện được ghi nhận. |
| request_id | varchar(64) | NOT NULL | Định danh yêu cầu để truy vết. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |
| project_id | bigint | NULL được phép; FK fk_audit_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |

Khóa ngoại fk_audit_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_identity_audit_actor: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_identity_audit_subject: (subject_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:23; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:218; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:219.

### Bảng 3.14. Bảng identity_login_buckets (Bộ đếm giới hạn đăng nhập)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| bucket_key | char(64) | PK; NOT NULL | Khóa nhận diện nhóm đếm giới hạn đăng nhập. |
| attempts | int | NOT NULL | Số lần đăng nhập đã ghi nhận trong nhóm. |
| expires_at | datetime(6) | NOT NULL | Thời điểm hết hạn. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:35.

### Bảng 3.15. Bảng identity_role_migration_journal (Nhật ký chuyển đổi vai trò)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| entity_type | varchar(16) | PK ghép (entity_type, entity_id); NOT NULL | Loại đối tượng được tác động. |
| entity_id | varchar(36) | PK ghép (entity_type, entity_id); NOT NULL | Định danh đối tượng, được diễn giải theo entity_type. |
| previous_role | varchar(16) | NOT NULL | Vai trò trước chuyển đổi. |
| next_role | varchar(16) | NOT NULL | Vai trò sau chuyển đổi. |
| previous_version | bigint | NOT NULL | Phiên bản bản ghi trước chuyển đổi. |
| migrated_at | datetime(6) | NOT NULL; DEFAULT CURRENT_TIMESTAMP(6) | Thời điểm chuyển đổi dữ liệu. |

Khóa chính ghép PRIMARY: (entity_type, entity_id).

Nguồn cấu trúc: Backend/src/main/java/db/migration/V37__unified_user_access.java:35.

### Bảng 3.16. Bảng system_admin_registry (Danh sách vị trí quản trị viên tổng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| slot | tinyint | PK; NOT NULL; CHECK ck_system_admin_slot | Số vị trí dành cho quản trị viên tổng. |
| user_id | varchar(36) | UNIQUE; NOT NULL; FK fk_system_admin_user | Tài khoản người dùng; tham chiếu identity_users.id. |

Khóa ngoại fk_system_admin_user: (user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_system_admin_slot: (`slot` in (1,2)).

Nguồn cấu trúc: Backend/src/main/java/db/migration/V37__unified_user_access.java:27.

### Bảng 3.17. Bảng system_admin_provision_receipts (Biên nhận cấp tài khoản quản trị tổng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| operation_id | varchar(36) | PK; NOT NULL | Định danh lần cấp tài khoản quản trị. |
| fingerprint | char(64) | NOT NULL | Dấu vân tay nội dung hoặc cấu hình. |
| completed_at | datetime(6) | NOT NULL; DEFAULT CURRENT_TIMESTAMP(6) | Thời điểm hoàn tất xử lý. |

Nguồn cấu trúc: Backend/src/main/java/db/migration/V37__unified_user_access.java:46.

## Dự án và tài nguyên

### Bảng 3.18. Bảng projects (Dự án)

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

### Bảng 3.19. Bảng project_memberships (Thành viên dự án)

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

### Bảng 3.20. Bảng project_audit (Nhật ký thao tác dự án)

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

### Bảng 3.21. Bảng project_counters (Bộ cấp số thứ tự trong dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, counter_code); NOT NULL; FK fk_counter_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| counter_code | varchar(32) | PK ghép (project_id, counter_code); NOT NULL | Loại bộ đếm trong dự án. |
| next_value | bigint | NOT NULL; DEFAULT 1 | Giá trị tiếp theo được cấp. |

Khóa chính ghép PRIMARY: (project_id, counter_code).

Khóa ngoại fk_counter_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:41.

### Bảng 3.22. Bảng project_lifecycle_decisions (Quyết định lưu trữ và khôi phục dự án)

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

### Bảng 3.23. Bảng milestones (Mốc tiến độ dự án)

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

### Bảng 3.24. Bảng categories (Danh mục phân loại Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_cat_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi danh mục phân loại ticket. |
| project_id | bigint | UNIQUE ghép uq_cat_project_code; UNIQUE ghép uq_cat_project_id; NOT NULL; FK fk_cat_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| code | varchar(32) | UNIQUE ghép uq_cat_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| active | tinyint(1) | NOT NULL; DEFAULT 1 | Cờ đang hoạt động. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_cat_project_code: (project_id, code).

Khóa duy nhất ghép uq_cat_project_id: (project_id, id).

Khóa ngoại fk_cat_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:6; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:100.

### Bảng 3.25. Bảng project_notes (Ghi chú dự án)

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

### Bảng 3.26. Bảng project_resources (Tài nguyên và sổ tay dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_res_project_id; NOT NULL; AUTO_INCREMENT; FK ghép fk_res_current_revision | Định danh bản ghi tài nguyên và sổ tay dự án; tham chiếu resource_revisions.resource_id. |
| project_id | bigint | UNIQUE ghép uq_res_project_code; UNIQUE ghép uq_res_project_id; NOT NULL; FK ghép fk_res_current_revision; FK fk_res_project | Dự án sở hữu bản ghi; tham chiếu resource_revisions.project_id, projects.id. |
| code | varchar(32) | UNIQUE ghép uq_res_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| resource_type | varchar(32) | NOT NULL | Loại tài nguyên dự án. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| current_revision_id | bigint | NULL được phép; FK ghép fk_res_current_revision | Phiên bản nội dung hiện tại; tham chiếu resource_revisions.id. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa duy nhất ghép uq_res_project_code: (project_id, code).

Khóa duy nhất ghép uq_res_project_id: (project_id, id).

Khóa ngoại fk_res_current_revision: (project_id, id, current_revision_id) → resource_revisions(project_id, resource_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_res_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:176; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:213.

### Bảng 3.27. Bảng resource_revisions (Phiên bản nội dung tài nguyên)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_rr_resource_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên bản nội dung tài nguyên. |
| project_id | bigint | UNIQUE ghép uq_rr_resource_id; UNIQUE ghép uq_rr_resource_no; NOT NULL; FK ghép fk_rr_edited_by; FK ghép fk_rr_resource | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, project_resources.project_id. |
| resource_id | bigint | UNIQUE ghép uq_rr_resource_id; UNIQUE ghép uq_rr_resource_no; NOT NULL; FK ghép fk_rr_resource | Tài nguyên dự án; tham chiếu project_resources.id. |
| revision_no | int | UNIQUE ghép uq_rr_resource_no; NOT NULL | Số thứ tự phiên bản nội dung. |
| content_html | text | NOT NULL | Nội dung tài nguyên ở dạng HTML. |
| visibility | varchar(16) | NOT NULL; DEFAULT INTERNAL | Phạm vi hiển thị nội dung. |
| edited_by | bigint | NOT NULL; FK ghép fk_rr_edited_by | Người biên tập nội dung; tham chiếu project_memberships.id. |
| published_at | datetime(6) | NULL được phép | Thời điểm công bố. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép uq_rr_resource_id: (project_id, resource_id, id).

Khóa duy nhất ghép uq_rr_resource_no: (project_id, resource_id, revision_no).

Khóa ngoại fk_rr_edited_by: (project_id, edited_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_rr_resource: (project_id, resource_id) → project_resources(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:193.

## Báo cáo và dashboard

### Bảng 3.28. Bảng project_status_reports (Báo cáo tình trạng và kế hoạch khắc phục)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi báo cáo tình trạng và kế hoạch khắc phục. |
| project_id | bigint | UNIQUE ghép uq_status_report_request; NOT NULL; FK project_status_reports_ibfk_1; FK ghép project_status_reports_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu projects.id, project_memberships.project_id. |
| author_membership_id | bigint | NOT NULL; FK ghép project_status_reports_ibfk_2 | Thành viên dự án là tác giả; tham chiếu project_memberships.id. |
| summary | varchar(4000) | NOT NULL | Tóm tắt tình hình. |
| delay_reason | varchar(4000) | NOT NULL | Lý do chậm tiến độ. |
| recovery_plan | varchar(4000) | NOT NULL | Kế hoạch khắc phục tiến độ. |
| expected_finish_on | date | NULL được phép | Ngày dự kiến hoàn thành. |
| request_key | varchar(64) | UNIQUE ghép uq_status_report_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| payload_hash | char(64) | NOT NULL | Giá trị băm dữ liệu thao tác. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | varchar(36) | NOT NULL; FK project_status_reports_ibfk_3 | Người tạo bản ghi; tham chiếu identity_users.id. |

Khóa duy nhất ghép uq_status_report_request: (project_id, request_key).

Khóa ngoại project_status_reports_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_status_reports_ibfk_2: (project_id, author_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_status_reports_ibfk_3: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V16__project_status_reports.sql:2.

### Bảng 3.29. Bảng project_management_reports (Báo cáo quản lý kiểm thử)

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

### Bảng 3.30. Bảng project_dashboard_days (Số liệu quan sát dự án theo ngày)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, observed_on); NOT NULL; FK project_dashboard_days_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| observed_on | date | PK ghép (project_id, observed_on); NOT NULL | Ngày ghi nhận số liệu. |
| users_count | int | NOT NULL | Số thành viên người dùng được ghi nhận. |
| managers_count | int | NOT NULL | Số thành viên quản lý được ghi nhận. |
| total_cases | bigint | NOT NULL | Tổng số test case trong phạm vi. |
| tested_cases | bigint | NOT NULL | Số test case đã kiểm thử theo phép tính báo cáo. |
| ok_cases | bigint | NOT NULL | Số case có kết quả OK. |
| ng_cases | bigint | NOT NULL | Số case có kết quả NG. |
| planned_cases | bigint | NOT NULL | Số case kế hoạch được ghi nhận. |
| baseline_tested_cases | bigint | NOT NULL | Mốc số case đã kiểm thử dùng để so sánh. |
| scope_key | char(64) | NOT NULL | Dấu nhận diện phạm vi dữ liệu báo cáo. |
| modeled_cost | bigint | NOT NULL | Chi phí mô hình phục vụ báo cáo; không mặc định là giá trị hợp đồng. |
| captured_at | datetime(6) | NOT NULL | Thời điểm chụp số liệu. |

Khóa chính ghép PRIMARY: (project_id, observed_on).

Khóa ngoại project_dashboard_days_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V44__guest_project_dashboard.sql:2.

### Bảng 3.31. Bảng project_dashboard_risks (Rủi ro và nhận định sức khỏe dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, risk_key); NOT NULL; FK project_dashboard_risks_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| risk_key | varchar(32) | PK ghép (project_id, risk_key); NOT NULL | Mã loại rủi ro. |
| severity | varchar(24) | NOT NULL | Mức độ nghiêm trọng. |
| evidence | varchar(1000) | NOT NULL | Bằng chứng cho nhận định rủi ro. |
| facts_key | char(64) | NOT NULL | Dấu nhận diện tập dữ kiện. |
| revision | bigint | NOT NULL; DEFAULT 1 | Phiên bản dữ kiện rủi ro. |
| ai_text | text | NULL được phép | Nội dung nhận định do AI tạo. |
| ai_state | varchar(24) | NOT NULL; DEFAULT PENDING | Trạng thái xử lý nhận định AI. |
| ai_at | datetime(6) | NULL được phép | Thời điểm ghi nhận nhận định AI. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa chính ghép PRIMARY: (project_id, risk_key).

Khóa ngoại project_dashboard_risks_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V44__guest_project_dashboard.sql:8.

### Bảng 3.32. Bảng project_health_notifications (Thông báo sức khỏe dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi thông báo sức khỏe dự án. |
| project_id | bigint | UNIQUE ghép uq_health_notice; NOT NULL; FK project_health_notifications_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| recipient_user_id | varchar(36) | UNIQUE ghép uq_health_notice; NOT NULL; FK project_health_notifications_ibfk_2 | Tài khoản nhận thông báo; tham chiếu identity_users.id. |
| risk_key | varchar(32) | UNIQUE ghép uq_health_notice; NOT NULL | Mã loại rủi ro. |
| risk_revision | bigint | UNIQUE ghép uq_health_notice; NOT NULL | Phiên bản rủi ro được thông báo. |
| message | varchar(1000) | NOT NULL | Nội dung thông báo. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| read_at | datetime(6) | NULL được phép | Thời điểm người nhận đã đọc. |

Khóa duy nhất ghép uq_health_notice: (project_id, recipient_user_id, risk_key, risk_revision).

Khóa ngoại project_health_notifications_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại project_health_notifications_ibfk_2: (recipient_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V44__guest_project_dashboard.sql:14.

## Đợt kiểm thử và tài liệu

### Bảng 3.33. Bảng testing_features (Đợt kiểm thử theo mô hình hiện hành)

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

Khóa ngoại testing_features_ibfk_2: (project_id, source_cycle_id) → test_cycles(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_features_ibfk_3: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_features_ibfk_4: (updated_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK testing_features_chk_1: ((char_length(trim(`name`)) > 0) and (`lock_version` >= 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:2.

### Bảng 3.34. Bảng feature_test_versions (Phiên bản kiểm thử của đợt)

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

### Bảng 3.35. Bảng feature_test_environments (Môi trường kiểm thử của đợt)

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

### Bảng 3.36. Bảng import_batches (Tài liệu test case và lô nhập Excel)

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

### Bảng 3.37. Bảng import_rows (Dòng test case nhập và kết quả hiện tại)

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

### Bảng 3.38. Bảng test_suites (Nhóm test case)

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

### Bảng 3.39. Bảng test_cases (Định danh test case)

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

### Bảng 3.40. Bảng test_case_revisions (Phiên bản nội dung test case)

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

### Bảng 3.41. Bảng test_document_owners (Người phụ trách tài liệu test case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_1; FK ghép test_document_owners_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, project_memberships.project_id. |
| document_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_1 | Tài liệu test case liên quan; tham chiếu import_batches.id. |
| membership_id | bigint | PK ghép (project_id, document_id, membership_id); NOT NULL; FK ghép test_document_owners_ibfk_2 | Thành viên dự án; tham chiếu project_memberships.id. |

Khóa chính ghép PRIMARY: (project_id, document_id, membership_id).

Khóa ngoại test_document_owners_ibfk_1: (project_id, document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_owners_ibfk_2: (project_id, membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V41__document_owners_and_first_tester.sql:2.

### Bảng 3.42. Bảng test_document_assignments (Phân công kiểm thử từng dòng)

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

### Bảng 3.43. Bảng test_document_assignment_changes (Lịch sử thay đổi phân công)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử thay đổi phân công. |
| project_id | bigint | NOT NULL; FK ghép test_document_assignment_changes_ibfk_1; FK ghép test_document_assignment_changes_ibfk_2; FK ghép test_document_assignment_changes_ibfk_3 | Dự án sở hữu bản ghi; tham chiếu import_rows.project_id, project_memberships.project_id. |
| document_id | bigint | NOT NULL; FK ghép test_document_assignment_changes_ibfk_1 | Tài liệu test case liên quan; tham chiếu import_rows.batch_id. |
| row_id | bigint | NOT NULL; FK ghép test_document_assignment_changes_ibfk_1 | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| previous_membership_id | bigint | NULL được phép; FK ghép test_document_assignment_changes_ibfk_2 | Thành viên được giao trước thay đổi; tham chiếu project_memberships.id. |
| new_membership_id | bigint | NULL được phép; FK ghép test_document_assignment_changes_ibfk_3 | Thành viên được giao sau thay đổi; tham chiếu project_memberships.id. |
| actor_id | varchar(36) | NOT NULL; FK test_document_assignment_changes_ibfk_4 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| changed_at | datetime(6) | NOT NULL | Thời điểm thay đổi. |
| document_version | bigint | NOT NULL | Phiên bản tài liệu khi ghi thay đổi. |
| request_key | char(36) | NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| previous_user_id | varchar(36) | NULL được phép; FK test_document_assignment_changes_ibfk_5 | Tài khoản được giao trước thay đổi; tham chiếu identity_users.id. |
| new_user_id | varchar(36) | NULL được phép; FK test_document_assignment_changes_ibfk_6 | Tài khoản được giao sau thay đổi; tham chiếu identity_users.id. |

Khóa ngoại test_document_assignment_changes_ibfk_1: (project_id, document_id, row_id) → import_rows(project_id, batch_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignment_changes_ibfk_2: (project_id, previous_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignment_changes_ibfk_3: (project_id, new_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignment_changes_ibfk_4: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignment_changes_ibfk_5: (previous_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_assignment_changes_ibfk_6: (new_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:35; Backend/src/main/resources/db/migration/V41__document_owners_and_first_tester.sql:27.

### Bảng 3.44. Bảng test_document_case_contexts (Môi trường và version hiện tại của case)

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

### Bảng 3.45. Bảng test_document_context_changes (Lịch sử thay đổi ngữ cảnh case)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử thay đổi ngữ cảnh case. |
| project_id | bigint | UNIQUE ghép uq_context_request; NOT NULL; FK ghép test_document_context_changes_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu test_document_case_contexts.project_id. |
| row_id | bigint | NOT NULL; FK ghép test_document_context_changes_ibfk_1 | Dòng test case trong tài liệu; tham chiếu test_document_case_contexts.row_id. |
| actor_id | varchar(36) | UNIQUE ghép uq_context_request; NOT NULL; FK test_document_context_changes_ibfk_2 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| request_key | char(36) | UNIQUE ghép uq_context_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| payload | longtext | NOT NULL | Dữ liệu yêu cầu được lưu. |
| response_json | longtext | NOT NULL | Phản hồi được lưu để trả lại khi yêu cầu lặp. |
| before_json | longtext | NOT NULL | Ảnh chụp dữ liệu trước thao tác ở dạng JSON. |
| audit_id | bigint | UNIQUE; NULL được phép; FK test_document_context_changes_ibfk_3 | Bản ghi nhật ký thao tác dự án; tham chiếu project_audit.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép uq_context_request: (project_id, actor_id, request_key).

Khóa ngoại test_document_context_changes_ibfk_1: (project_id, row_id) → test_document_case_contexts(project_id, row_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_context_changes_ibfk_2: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại test_document_context_changes_ibfk_3: (audit_id) → project_audit(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V42__case_execution_context.sql:24.

### Bảng 3.46. Bảng test_document_result_executions (Thông tin từng lần ghi kết quả case)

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

### Bảng 3.47. Bảng test_document_cell_edits (Giá trị chỉnh sửa ô tài liệu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, row_id, column_index); NOT NULL; FK ghép fk_doc_cell_row | Dự án sở hữu bản ghi; tham chiếu import_rows.project_id. |
| row_id | bigint | PK ghép (project_id, row_id, column_index); NOT NULL; FK ghép fk_doc_cell_row | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| column_index | int | PK ghép (project_id, row_id, column_index); NOT NULL; CHECK ck_doc_cell_column | Chỉ số cột trong tài liệu, bắt đầu từ 0. |
| cell_value | longtext | NOT NULL | Giá trị ô sau khi chỉnh sửa. |
| lock_version | bigint | NOT NULL; CHECK ck_doc_cell_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa chính ghép PRIMARY: (project_id, row_id, column_index).

Khóa ngoại fk_doc_cell_row: (project_id, row_id) → import_rows(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_doc_cell_column: (`column_index` between 0 and 63).

CHECK ck_doc_cell_version: (`lock_version` > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:5; Backend/src/main/resources/db/migration/V43__preserve_test_case_cell_content.sql:14.

### Bảng 3.48. Bảng test_document_cell_changes (Lịch sử chỉnh sửa ô tài liệu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử chỉnh sửa ô tài liệu. |
| project_id | bigint | NOT NULL; FK ghép fk_doc_change_row | Dự án sở hữu bản ghi; tham chiếu import_rows.project_id. |
| row_id | bigint | NOT NULL; FK ghép fk_doc_change_row | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| column_index | int | NOT NULL | Chỉ số cột trong tài liệu, bắt đầu từ 0. |
| before_value | longtext | NOT NULL | Giá trị ô trước chỉnh sửa. |
| after_value | longtext | NOT NULL | Giá trị ô sau chỉnh sửa. |
| actor_id | varchar(36) | NOT NULL; FK fk_doc_change_actor | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| changed_at | datetime(6) | NOT NULL | Thời điểm thay đổi. |

Khóa ngoại fk_doc_change_actor: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_doc_change_row: (project_id, row_id) → import_rows(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:17; Backend/src/main/resources/db/migration/V43__preserve_test_case_cell_content.sql:15.

### Bảng 3.49. Bảng test_document_retests (Liên kết kiểm thử lần hai theo mô hình cũ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, row_id); UNIQUE ghép uq_doc_retest_run; NOT NULL; FK ghép fk_doc_retest_row; FK ghép fk_doc_retest_run | Dự án sở hữu bản ghi; tham chiếu import_rows.project_id, run_items.project_id. |
| row_id | bigint | PK ghép (project_id, row_id); NOT NULL; FK ghép fk_doc_retest_row | Dòng test case trong tài liệu; tham chiếu import_rows.id. |
| test_case_id | bigint | NOT NULL; FK ghép fk_doc_retest_row; FK ghép fk_doc_retest_run | Test case liên quan; tham chiếu import_rows.target_case_id, run_items.test_case_id. |
| run_item_id | bigint | UNIQUE ghép uq_doc_retest_run; NOT NULL; FK ghép fk_doc_retest_run | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |
| note | varchar(2000) | NOT NULL; DEFAULT  | Ghi chú. |
| lock_version | bigint | NOT NULL; DEFAULT 1; CHECK ck_doc_retest_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa chính ghép PRIMARY: (project_id, row_id).

Khóa duy nhất ghép uq_doc_retest_run: (project_id, run_item_id).

Khóa ngoại fk_doc_retest_row: (project_id, row_id, test_case_id) → import_rows(project_id, id, target_case_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_doc_retest_run: (project_id, run_item_id, test_case_id) → run_items(project_id, id, test_case_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_doc_retest_version: (`lock_version` > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:31.

### Bảng 3.50. Bảng testing_commands (Biên nhận thao tác Đợt kiểm thử và tài liệu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi biên nhận thao tác đợt kiểm thử và tài liệu. |
| project_id | bigint | UNIQUE ghép uq_testing_command; NOT NULL; FK ghép testing_commands_ibfk_1; FK ghép testing_commands_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu testing_features.project_id, import_batches.project_id. |
| feature_id | bigint | NOT NULL; FK ghép testing_commands_ibfk_1; FK ghép testing_commands_ibfk_2 | Đợt kiểm thử hiện hành; tham chiếu testing_features.id, import_batches.feature_id. |
| document_id | bigint | NULL được phép; FK ghép testing_commands_ibfk_2 | Tài liệu test case liên quan; tham chiếu import_batches.id. |
| actor_id | varchar(36) | NOT NULL; FK testing_commands_ibfk_3 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| request_key | char(36) | UNIQUE ghép uq_testing_command; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| action | varchar(32) | NOT NULL | Mã thao tác. |
| response_json | json | NOT NULL | Phản hồi được lưu để trả lại khi yêu cầu lặp. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép uq_testing_command: (project_id, request_key).

Khóa ngoại testing_commands_ibfk_1: (project_id, feature_id) → testing_features(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_commands_ibfk_2: (project_id, feature_id, document_id) → import_batches(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_commands_ibfk_3: (actor_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:44.

### Bảng 3.51. Bảng testing_migration_case_map (Ánh xạ test case khi chuyển mô hình)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, document_id, old_case_id); NOT NULL; FK ghép testing_migration_case_map_ibfk_1; FK ghép testing_migration_case_map_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu import_batches.project_id, test_case_revisions.project_id. |
| feature_id | bigint | NOT NULL; FK ghép testing_migration_case_map_ibfk_1 | Đợt kiểm thử hiện hành; tham chiếu import_batches.feature_id. |
| document_id | bigint | PK ghép (project_id, document_id, old_case_id); NOT NULL; FK ghép testing_migration_case_map_ibfk_1 | Tài liệu test case liên quan; tham chiếu import_batches.id. |
| old_case_id | bigint | PK ghép (project_id, document_id, old_case_id); NOT NULL | Test case trước chuyển đổi. |
| old_revision_id | bigint | NOT NULL | Phiên bản test case trước chuyển đổi. |
| new_case_id | bigint | NOT NULL; FK ghép testing_migration_case_map_ibfk_2 | Test case sau chuyển đổi; tham chiếu test_case_revisions.test_case_id. |
| new_revision_id | bigint | NOT NULL; FK ghép testing_migration_case_map_ibfk_2 | Phiên bản test case sau chuyển đổi; tham chiếu test_case_revisions.id. |

Khóa chính ghép PRIMARY: (project_id, document_id, old_case_id).

Khóa ngoại testing_migration_case_map_ibfk_1: (project_id, feature_id, document_id) → import_batches(project_id, feature_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại testing_migration_case_map_ibfk_2: (project_id, new_case_id, new_revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:52.

### Bảng 3.52. Bảng testing_migration_exceptions (Ngoại lệ khi chuyển dữ liệu kiểm thử)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi ngoại lệ khi chuyển dữ liệu kiểm thử. |
| project_id | bigint | NOT NULL; FK testing_migration_exceptions_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| source_batch_id | bigint | NULL được phép | Lô nhập hoặc tài liệu nguồn. |
| code | varchar(64) | NOT NULL | Mã định danh nghiệp vụ. |
| details | varchar(1000) | NOT NULL | Thông tin chi tiết. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa ngoại testing_migration_exceptions_ibfk_1: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:58.

## Ticket, Bug và QA

### Bảng 3.53. Bảng work_items (Ticket của dự án)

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

Khóa ngoại fk_work_category: (project_id, category_id) → categories(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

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

### Bảng 3.54. Bảng work_item_feature_context (Ngữ cảnh và trạng thái Ticket hiện hành)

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

### Bảng 3.55. Bảng work_item_feature_history (Lịch sử thao tác và bình luận Ticket hiện hành)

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

### Bảng 3.56. Bảng ticket_commands (Biên nhận thao tác Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id, request_key); NOT NULL; FK ghép ticket_commands_ibfk_1 | Dự án sở hữu bản ghi; tham chiếu work_items.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id, request_key); NOT NULL; FK ghép ticket_commands_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| request_key | char(36) | PK ghép (project_id, work_item_id, request_key); NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| actor_user_id | varchar(36) | NOT NULL; FK ticket_commands_ibfk_2 | Tài khoản thực hiện thao tác; tham chiếu identity_users.id. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| history_id | bigint | NOT NULL; FK ticket_commands_ibfk_3 | Bản ghi lịch sử Ticket; tham chiếu work_item_feature_history.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa chính ghép PRIMARY: (project_id, work_item_id, request_key).

Khóa ngoại ticket_commands_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_commands_ibfk_2: (actor_user_id) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_commands_ibfk_3: (history_id) → work_item_feature_history(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:47.

### Bảng 3.57. Bảng ticket_comment_attachments (Tệp đính kèm bình luận Ticket)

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

### Bảng 3.58. Bảng ticket_milestones (Liên kết Ticket với các mốc tiến độ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_1; FK ghép ticket_milestones_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu work_items.project_id, milestones.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_1 | Ticket liên quan; tham chiếu work_items.id. |
| milestone_id | bigint | PK ghép (project_id, work_item_id, milestone_id); NOT NULL; FK ghép ticket_milestones_ibfk_2 | Mốc tiến độ liên quan; tham chiếu milestones.id. |

Khóa chính ghép PRIMARY: (project_id, work_item_id, milestone_id).

Khóa ngoại ticket_milestones_ibfk_1: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại ticket_milestones_ibfk_2: (project_id, milestone_id) → milestones(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V45__ticket_comment_files_and_planning.sql:9.

### Bảng 3.59. Bảng ticket_notifications (Thông báo Ticket)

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

### Bảng 3.60. Bảng ticket_responsibilities (Phân công đầu mối xác nhận spec và điều phối Bug)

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

### Bảng 3.61. Bảng work_item_statuses (Danh mục trạng thái Ticket nền)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(32) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| label_vi | varchar(80) | NOT NULL | Nhãn hiển thị tiếng Việt. |
| color | char(7) | NOT NULL | Màu hiển thị trạng thái. |
| sort_order | int | NOT NULL | Thứ tự sắp xếp hiển thị. |
| terminal | tinyint(1) | NOT NULL | Cờ trạng thái kết thúc của danh mục nền. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:2.

### Bảng 3.62. Bảng work_item_policy_versions (Phiên bản chính sách kiểm tra Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(32) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| definition_json | json | NOT NULL | Nội dung định nghĩa chính sách dạng JSON. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:16.

### Bảng 3.63. Bảng bug_details (Nội dung chi tiết Bug)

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

Khóa ngoại fk_bug_build: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_device: (project_id, device_id) → devices(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_env: (project_id, environment_id) → environments(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_fixed_build: (project_id, fixed_build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_policy: (policy_version) → work_item_policy_versions(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_revision: (project_id, test_case_id, revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_rule_version: (project_id, rule_version_id) → rule_versions(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_bug_work: (project_id, work_item_id, item_type) → work_items(project_id, id, item_type); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_bug_source: (((`test_case_id` is not null) and (`revision_id` is not null)) or ((`test_case_id` is null) and (`revision_id` is null) and (char_length(trim(`standalone_reason`)) > 0))).

CHECK ck_bug_text: ((`converted_from_qa` = true) or ((char_length(trim(`steps`)) > 0) and (char_length(trim(`expected_result`)) > 0) and (char_length(trim(`actual_result`)) > 0))).

CHECK ck_bug_type: (`item_type` = 'BUG').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:11; Backend/src/main/resources/db/migration/V11__version_project_settings.sql:12; Backend/src/main/resources/db/migration/V31__feature_owned_testing.sql:65; Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:34; Backend/src/main/resources/db/migration/V7__create_work_items.sql:64.

### Bảng 3.64. Bảng qa_details (Nội dung chi tiết câu hỏi QA)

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

Khóa ngoại fk_qa_current_answer_exact: (current_answer_id, project_id, work_item_id, generation) → qa_answers(id, project_id, work_item_id, generation); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_current_confirmation: (project_id, work_item_id, generation, current_answer_id, current_confirmation_id) → qa_confirmations(project_id, work_item_id, generation, answer_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_document: (project_id, document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_group_document: (project_id, group_id, document_id) → file_work_groups(project_id, id, document_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_group_exact: (group_id, project_id) → file_work_groups(id, project_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_group_run: (project_id, group_id, run_item_id) → file_work_group_items(project_id, group_id, run_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_revision: (project_id, test_case_id, revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_run: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_work_identity: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_work_type: (project_id, work_item_id, item_type) → work_items(project_id, id, item_type); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_qa_confirmation_pointer: ((`current_confirmation_id` is null) or (`current_answer_id` is not null)).

CHECK ck_qa_generation: (`generation` >= 0).

CHECK ck_qa_question: (char_length(trim(`question`)) > 0).

CHECK ck_qa_revision_pair: (((`test_case_id` is null) and (`revision_id` is null)) or ((`test_case_id` is not null) and (`revision_id` is not null))).

CHECK ck_qa_type: (`item_type` = 'QA').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:6; Backend/src/main/resources/db/migration/V18__qa_work_items.sql:71; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:8; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:13; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:20; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:24; Backend/src/main/resources/db/migration/V39__ticket_workflow.sql:31.

### Bảng 3.65. Bảng qa_answers (Các phiên bản câu trả lời QA)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_qa_answer_generation; UNIQUE ghép uq_qa_answer_pointer_order; NOT NULL; AUTO_INCREMENT | Định danh bản ghi các phiên bản câu trả lời qa. |
| project_id | bigint | UNIQUE ghép uq_qa_answer_generation; UNIQUE ghép uq_qa_answer_pointer_order; UNIQUE ghép uq_qa_answer_version; NOT NULL; FK ghép fk_qa_answer_author; FK ghép fk_qa_answer_detail | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, qa_details.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_qa_answer_generation; UNIQUE ghép uq_qa_answer_pointer_order; UNIQUE ghép uq_qa_answer_version; NOT NULL; FK ghép fk_qa_answer_detail | Ticket liên quan; tham chiếu qa_details.work_item_id. |
| generation | bigint | UNIQUE ghép uq_qa_answer_generation; UNIQUE ghép uq_qa_answer_pointer_order; NOT NULL; CHECK ck_qa_answer_version | Thế hệ xử lý câu hỏi QA. |
| answer_version | bigint | UNIQUE ghép uq_qa_answer_version; NOT NULL; CHECK ck_qa_answer_version | Phiên bản câu trả lời. |
| body | text | NOT NULL; CHECK ck_qa_answer_body | Nội dung văn bản. |
| basis_reference | varchar(1000) | NOT NULL | Nguồn hoặc căn cứ của câu trả lời. |
| author_membership_id | bigint | NOT NULL; FK ghép fk_qa_answer_author | Thành viên dự án là tác giả; tham chiếu project_memberships.id. |
| answered_at | datetime(6) | NOT NULL | Thời điểm trả lời. |

Khóa duy nhất ghép uq_qa_answer_generation: (project_id, work_item_id, generation, id).

Khóa duy nhất ghép uq_qa_answer_pointer_order: (id, project_id, work_item_id, generation).

Khóa duy nhất ghép uq_qa_answer_version: (project_id, work_item_id, answer_version).

Khóa ngoại fk_qa_answer_author: (project_id, author_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_answer_detail: (project_id, work_item_id) → qa_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_qa_answer_body: (char_length(trim(`body`)) > 0).

CHECK ck_qa_answer_version: ((`answer_version` > 0) and (`generation` >= 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:35; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:5.

### Bảng 3.66. Bảng qa_confirmations (Xác nhận câu trả lời QA)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_qa_confirmation_pointer; NOT NULL; AUTO_INCREMENT | Định danh bản ghi xác nhận câu trả lời qa. |
| project_id | bigint | UNIQUE ghép uq_qa_confirmation_answer; UNIQUE ghép uq_qa_confirmation_pointer; NOT NULL; FK ghép fk_qa_confirmation_actor; FK ghép fk_qa_confirmation_answer | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, qa_answers.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_qa_confirmation_answer; UNIQUE ghép uq_qa_confirmation_pointer; NOT NULL; FK ghép fk_qa_confirmation_answer | Ticket liên quan; tham chiếu qa_answers.work_item_id. |
| generation | bigint | UNIQUE ghép uq_qa_confirmation_answer; UNIQUE ghép uq_qa_confirmation_pointer; NOT NULL; FK ghép fk_qa_confirmation_answer | Thế hệ xử lý câu hỏi QA; tham chiếu qa_answers.generation. |
| answer_id | bigint | UNIQUE ghép uq_qa_confirmation_answer; UNIQUE ghép uq_qa_confirmation_pointer; NOT NULL; FK ghép fk_qa_confirmation_answer | Câu trả lời QA được xác nhận; tham chiếu qa_answers.id. |
| body | text | NOT NULL; CHECK ck_qa_confirmation_body | Nội dung văn bản. |
| confirmed_by | bigint | NOT NULL; FK ghép fk_qa_confirmation_actor | Người xác nhận; tham chiếu project_memberships.id. |
| confirmed_at | datetime(6) | NOT NULL | Thời điểm xác nhận. |

Khóa duy nhất ghép uq_qa_confirmation_answer: (project_id, work_item_id, generation, answer_id).

Khóa duy nhất ghép uq_qa_confirmation_pointer: (project_id, work_item_id, generation, answer_id, id).

Khóa ngoại fk_qa_confirmation_actor: (project_id, confirmed_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_confirmation_answer: (project_id, work_item_id, generation, answer_id) → qa_answers(project_id, work_item_id, generation, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_qa_confirmation_body: (char_length(trim(`body`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:54.

### Bảng 3.67. Bảng qa_commands (Biên nhận thao tác QA)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi biên nhận thao tác qa. |
| project_id | bigint | UNIQUE ghép uq_qa_command_request; NOT NULL; FK ghép fk_qa_command_actor; FK ghép fk_qa_command_item | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, qa_details.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép fk_qa_command_item | Ticket liên quan; tham chiếu qa_details.work_item_id. |
| action | varchar(16) | NOT NULL; CHECK ck_qa_command_action | Mã thao tác. |
| actor_membership_id | bigint | NOT NULL; FK ghép fk_qa_command_actor | Thành viên dự án thực hiện thao tác; tham chiếu project_memberships.id. |
| request_key | varchar(64) | UNIQUE ghép uq_qa_command_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| response_json | json | NOT NULL | Phản hồi được lưu để trả lại khi yêu cầu lặp. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa duy nhất ghép uq_qa_command_request: (project_id, request_key).

Khóa ngoại fk_qa_command_actor: (project_id, actor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_qa_command_item: (project_id, work_item_id) → qa_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_qa_command_action: (`action` in ('CREATE','ASSIGN','START','REQUEST_INFO','PROVIDE_INFO','ANSWER','CONFIRM','CLOSE','REOPEN')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V18__qa_work_items.sql:75.

### Bảng 3.68. Bảng work_item_history (Lịch sử Ticket theo mô hình nền)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử ticket theo mô hình nền. |
| project_id | bigint | NOT NULL; FK ghép fk_work_history_actor; FK ghép fk_work_history_item | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép fk_work_history_item | Ticket liên quan; tham chiếu work_items.id. |
| event_type | varchar(32) | NOT NULL | Loại sự kiện lịch sử. |
| from_status | varchar(32) | NULL được phép; FK fk_work_history_from | Trạng thái trước chuyển đổi; tham chiếu work_item_statuses.code. |
| to_status | varchar(32) | NULL được phép; FK fk_work_history_to | Trạng thái sau chuyển đổi; tham chiếu work_item_statuses.code. |
| reason | varchar(1000) | NOT NULL | Lý do thực hiện thao tác. |
| details_json | json | NOT NULL | Chi tiết thao tác ở dạng JSON. |
| actor_membership_id | bigint | NOT NULL; FK ghép fk_work_history_actor | Thành viên dự án thực hiện thao tác; tham chiếu project_memberships.id. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa ngoại fk_work_history_actor: (project_id, actor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_history_from: (from_status) → work_item_statuses(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_history_item: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_history_to: (to_status) → work_item_statuses(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:107.

### Bảng 3.69. Bảng work_item_comments (Bình luận Ticket theo mô hình nền)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi bình luận ticket theo mô hình nền. |
| project_id | bigint | UNIQUE ghép uq_comment_request; NOT NULL; FK ghép fk_comment_actor; FK ghép fk_comment_work | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_comment_request; NOT NULL; FK ghép fk_comment_work | Ticket liên quan; tham chiếu work_items.id. |
| body | text | NOT NULL | Nội dung văn bản. |
| visibility | varchar(16) | NOT NULL; DEFAULT INTERNAL; CHECK ck_comment_internal | Phạm vi hiển thị nội dung. |
| author_membership_id | bigint | NOT NULL; FK ghép fk_comment_actor | Thành viên dự án là tác giả; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| request_key | varchar(64) | UNIQUE ghép uq_comment_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |

Khóa duy nhất ghép uq_comment_request: (project_id, work_item_id, request_key).

Khóa ngoại fk_comment_actor: (project_id, author_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_comment_work: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_comment_internal: (`visibility` = 'INTERNAL').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:125.

### Bảng 3.70. Bảng work_item_attachments (Tệp đính kèm Ticket)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | char(36) | PK; UNIQUE ghép uq_attachment_bug; NOT NULL | Định danh bản ghi tệp đính kèm ticket. |
| project_id | bigint | UNIQUE ghép uq_attachment_bug; NOT NULL; FK ghép fk_attachment_actor; FK ghép fk_attachment_work | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_attachment_bug; NOT NULL; FK ghép fk_attachment_work | Ticket liên quan; tham chiếu work_items.id. |
| original_name | varchar(255) | NOT NULL | Tên gốc của tệp đính kèm. |
| media_type | varchar(100) | NOT NULL; CHECK ck_attachment_type | Loại nội dung MIME của tệp. |
| byte_size | bigint | NOT NULL; CHECK ck_attachment_size | Kích thước tệp tính bằng byte. |
| sha256 | char(64) | NOT NULL | Mã băm SHA-256 của tệp. |
| uploaded_by | bigint | NOT NULL; FK ghép fk_attachment_actor | Người tải tệp lên; tham chiếu project_memberships.id. |
| uploaded_at | datetime(6) | NOT NULL | Thời điểm tải tệp lên. |

Khóa duy nhất ghép uq_attachment_bug: (project_id, work_item_id, id).

Khóa ngoại fk_attachment_actor: (project_id, uploaded_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_attachment_work: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_attachment_size: ((`byte_size` > 0) and (`byte_size` <= 20971520)).

CHECK ck_attachment_type: (`media_type` in ('image/png','image/jpeg','application/pdf','video/mp4')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:174; Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:2.

### Bảng 3.71. Bảng work_item_clarifications (Ghi nhận làm rõ và xác nhận yêu cầu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi ghi nhận làm rõ và xác nhận yêu cầu. |
| project_id | bigint | NOT NULL; FK ghép fk_clarification_actor; FK ghép fk_clarification_work | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép fk_clarification_work | Ticket liên quan; tham chiếu work_items.id. |
| source_kind | varchar(16) | NOT NULL; CHECK ck_clarification_source | Loại nguồn xác nhận. |
| source_reference | varchar(1000) | NOT NULL | Thông tin tham chiếu nguồn. |
| confirmed_by | varchar(100) | NOT NULL | Người xác nhận. |
| confirmed_at | datetime(6) | NOT NULL | Thời điểm xác nhận. |
| conclusion | text | NOT NULL | Kết luận đã ghi nhận. |
| recorded_by | bigint | NOT NULL; FK ghép fk_clarification_actor | Người ghi nhận thông tin; tham chiếu project_memberships.id. |
| recorded_at | datetime(6) | NOT NULL | Thời điểm ghi nhận thông tin. |

Khóa ngoại fk_clarification_actor: (project_id, recorded_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_clarification_work: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_clarification_source: (`source_kind` in ('BRSE','SHIFT','CUSTOMER','INTERNAL')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:157.

### Bảng 3.72. Bảng work_item_execution_links (Liên kết Ticket với lần thực thi kiểm thử)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id, attempt_id); NOT NULL; FK ghép fk_work_link_actor; FK ghép fk_work_link_attempt; FK ghép fk_work_link_bug | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, execution_attempts.project_id, bug_details.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id, attempt_id); NOT NULL; FK ghép fk_work_link_bug | Ticket liên quan; tham chiếu bug_details.work_item_id. |
| run_item_id | bigint | NOT NULL; FK ghép fk_work_link_attempt | Hạng mục thực thi kiểm thử; tham chiếu execution_attempts.run_item_id. |
| attempt_id | bigint | PK ghép (project_id, work_item_id, attempt_id); NOT NULL; FK ghép fk_work_link_attempt | Lần thực thi kiểm thử liên quan; tham chiếu execution_attempts.id. |
| linked_by | bigint | NOT NULL; FK ghép fk_work_link_actor | Người tạo liên kết; tham chiếu project_memberships.id. |
| linked_at | datetime(6) | NOT NULL | Thời điểm tạo liên kết. |

Khóa chính ghép PRIMARY: (project_id, work_item_id, attempt_id).

Khóa ngoại fk_work_link_actor: (project_id, linked_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_link_attempt: (project_id, run_item_id, attempt_id) → execution_attempts(project_id, run_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_work_link_bug: (project_id, work_item_id) → bug_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:93.

### Bảng 3.73. Bảng work_item_external_references (Tham chiếu Ticket bên ngoài)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi tham chiếu ticket bên ngoài. |
| project_id | bigint | UNIQUE ghép uq_external_reference; NOT NULL; FK ghép fk_external_actor; FK ghép fk_external_work | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép fk_external_work | Ticket liên quan; tham chiếu work_items.id. |
| provider | varchar(32) | UNIQUE ghép uq_external_reference; NOT NULL | Nhà cung cấp hoặc hệ thống tích hợp. |
| external_id | varchar(100) | UNIQUE ghép uq_external_reference; NOT NULL | Định danh đối tượng tại hệ thống ngoài. |
| external_url | varchar(2048) | NOT NULL | Địa chỉ truy cập đối tượng tại hệ thống ngoài. |
| reconciliation_status | varchar(32) | NOT NULL; DEFAULT UNRECONCILED; CHECK ck_external_unreconciled | Trạng thái đối soát liên kết. |
| recorded_by | bigint | NOT NULL; FK ghép fk_external_actor | Người ghi nhận thông tin; tham chiếu project_memberships.id. |
| recorded_at | datetime(6) | NOT NULL | Thời điểm ghi nhận thông tin. |

Khóa duy nhất ghép uq_external_reference: (project_id, provider, external_id).

Khóa ngoại fk_external_actor: (project_id, recorded_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_external_work: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_external_unreconciled: (`reconciliation_status` = 'UNRECONCILED').

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V7__create_work_items.sql:141.

## Thiết bị và cấu hình

### Bảng 3.74. Bảng device_assets (Kho thiết bị vật lý)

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

### Bảng 3.75. Bảng device_allocations (Bàn giao và thu hồi thiết bị dự án)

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

### Bảng 3.76. Bảng builds (Bản build ứng dụng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_build_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi bản build ứng dụng. |
| project_id | bigint | UNIQUE ghép uq_build_project_id; UNIQUE ghép uq_build_project_ver; NOT NULL; FK fk_build_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| version_label | varchar(50) | UNIQUE ghép uq_build_project_ver; NOT NULL | Nhãn phiên bản ứng dụng. |
| build_number | varchar(50) | UNIQUE ghép uq_build_project_ver; NULL được phép | Số hiệu bản build. |
| platform | varchar(32) | UNIQUE ghép uq_build_project_ver; NOT NULL | Nền tảng ứng dụng. |
| notes | varchar(500) | NULL được phép | Ghi chú bổ sung. |
| released_at | date | NULL được phép | Thời điểm phát hành build. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| archived_at | datetime(6) | NULL được phép | Thời điểm lưu trữ; NULL khi chưa lưu trữ. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_build_project_id: (project_id, id).

Khóa duy nhất ghép uq_build_project_ver: (project_id, platform, version_label, build_number).

Khóa ngoại fk_build_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:4; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:66; Backend/src/main/resources/db/migration/V5__review_project_integrity.sql:1.

### Bảng 3.77. Bảng devices (Danh mục thiết bị kiểm thử theo dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_device_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi danh mục thiết bị kiểm thử theo dự án. |
| project_id | bigint | UNIQUE ghép uq_device_project_code; UNIQUE ghép uq_device_project_id; NOT NULL; FK fk_device_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| code | varchar(32) | UNIQUE ghép uq_device_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| model | varchar(100) | NULL được phép | Model thiết bị. |
| os_name | varchar(50) | NULL được phép | Tên hệ điều hành. |
| os_version | varchar(50) | NULL được phép | Phiên bản hệ điều hành. |
| active | tinyint(1) | NOT NULL; DEFAULT 1 | Cờ đang hoạt động. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_device_project_code: (project_id, code).

Khóa duy nhất ghép uq_device_project_id: (project_id, id).

Khóa ngoại fk_device_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:5; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:83.

### Bảng 3.78. Bảng environments (Danh mục môi trường theo dự án)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_env_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi danh mục môi trường theo dự án. |
| project_id | bigint | UNIQUE ghép uq_env_project_code; UNIQUE ghép uq_env_project_id; NOT NULL; FK fk_env_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| code | varchar(32) | UNIQUE ghép uq_env_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| description | varchar(500) | NULL được phép | Nội dung mô tả. |
| active | tinyint(1) | NOT NULL; DEFAULT 1 | Cờ đang hoạt động. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_env_project_code: (project_id, code).

Khóa duy nhất ghép uq_env_project_id: (project_id, id).

Khóa ngoại fk_env_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:3; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:51.

## Thực thi và xác minh theo mô hình cũ

### Bảng 3.79. Bảng test_cycles (Chu kỳ kiểm thử theo mô hình cũ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_cycle_project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi chu kỳ kiểm thử theo mô hình cũ. |
| project_id | bigint | UNIQUE ghép uq_cycle_code; UNIQUE ghép uq_cycle_project_id; NOT NULL; FK ghép fk_cycle_activator; FK ghép fk_cycle_creator; FK ghép fk_cycle_milestone; FK fk_cycle_project | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, milestones.project_id, projects.id. |
| code | varchar(32) | UNIQUE ghép uq_cycle_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| milestone_id | bigint | NULL được phép; FK ghép fk_cycle_milestone | Mốc tiến độ liên quan; tham chiếu milestones.id. |
| status_code | varchar(16) | NOT NULL; DEFAULT DRAFT; FK fk_cycle_status; CHECK ck_cycle_activation | Mã trạng thái; tham chiếu cycle_statuses.code. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_cycle_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| activated_at | datetime(6) | NULL được phép; CHECK ck_cycle_activation | Thời điểm kích hoạt chu kỳ. |
| activated_by | bigint | NULL được phép; FK ghép fk_cycle_activator; CHECK ck_cycle_activation | Người kích hoạt chu kỳ; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | bigint | NOT NULL; FK ghép fk_cycle_creator | Người tạo bản ghi; tham chiếu project_memberships.id. |

Khóa duy nhất ghép uq_cycle_code: (project_id, code).

Khóa duy nhất ghép uq_cycle_project_id: (project_id, id).

Khóa ngoại fk_cycle_activator: (project_id, activated_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_cycle_creator: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_cycle_milestone: (project_id, milestone_id) → milestones(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_cycle_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_cycle_status: (status_code) → cycle_statuses(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_cycle_activation: (((`status_code` = 'DRAFT') and (`activated_at` is null) and (`activated_by` is null)) or ((`status_code` in ('ACTIVE','CLOSED')) and (`activated_at` is not null) and (`activated_by` is not null))).

CHECK ck_cycle_version: (`lock_version` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V6__create_test_execution.sql:16; Backend/src/main/resources/db/migration/V9__create_cycle_decisions.sql:3; Backend/src/main/resources/db/migration/V9__create_cycle_decisions.sql:4.

### Bảng 3.80. Bảng cycle_configurations (Cấu hình môi trường và thiết bị của chu kỳ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_config_cycle_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi cấu hình môi trường và thiết bị của chu kỳ. |
| project_id | bigint | UNIQUE ghép uq_config_cycle_id; UNIQUE ghép uq_config_scope; NOT NULL; FK ghép fk_config_build; FK ghép fk_config_cycle; FK ghép fk_config_device; FK ghép fk_config_env | Dự án sở hữu bản ghi; tham chiếu builds.project_id, test_cycles.project_id, devices.project_id, environments.project_id. |
| cycle_id | bigint | UNIQUE ghép uq_config_cycle_id; UNIQUE ghép uq_config_scope; NOT NULL; FK ghép fk_config_cycle | Chu kỳ kiểm thử theo mô hình cũ; tham chiếu test_cycles.id. |
| environment_id | bigint | UNIQUE ghép uq_config_scope; NOT NULL; FK ghép fk_config_env | Môi trường kiểm thử liên quan; tham chiếu environments.id. |
| device_id | bigint | UNIQUE ghép uq_config_scope; NOT NULL; FK ghép fk_config_device | Thiết bị kiểm thử theo danh mục dự án; tham chiếu devices.id. |
| default_build_id | bigint | NOT NULL; FK ghép fk_config_build | Bản build mặc định; tham chiếu builds.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép uq_config_cycle_id: (project_id, cycle_id, id).

Khóa duy nhất ghép uq_config_scope: (project_id, cycle_id, environment_id, device_id).

Khóa ngoại fk_config_build: (project_id, default_build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_config_cycle: (project_id, cycle_id) → test_cycles(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_config_device: (project_id, device_id) → devices(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_config_env: (project_id, environment_id) → environments(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V6__create_test_execution.sql:40.

### Bảng 3.81. Bảng cycle_statuses (Danh mục trạng thái chu kỳ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(16) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| label_vi | varchar(50) | NOT NULL | Nhãn hiển thị tiếng Việt. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V6__create_test_execution.sql:3.

### Bảng 3.82. Bảng cycle_decisions (Quyết định chuyển trạng thái chu kỳ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi quyết định chuyển trạng thái chu kỳ. |
| project_id | bigint | NOT NULL; FK ghép fk_cycle_decision_actor; FK ghép fk_cycle_decision_cycle | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, test_cycles.project_id. |
| cycle_id | bigint | NOT NULL; FK ghép fk_cycle_decision_cycle | Chu kỳ kiểm thử theo mô hình cũ; tham chiếu test_cycles.id. |
| action | varchar(16) | NOT NULL; CHECK ck_cycle_decision_action | Mã thao tác. |
| reason | varchar(1000) | NOT NULL; CHECK ck_cycle_decision_reason | Lý do thực hiện thao tác. |
| outstanding_reason | varchar(2000) | NOT NULL | Giải trình công việc chưa hoàn tất. |
| scope_snapshot | json | NOT NULL | Ảnh chụp phạm vi tại thời điểm quyết định. |
| decided_by | bigint | NOT NULL; FK ghép fk_cycle_decision_actor | Người ra quyết định; tham chiếu project_memberships.id. |
| decided_at | datetime(6) | NOT NULL | Thời điểm ra quyết định. |

Khóa ngoại fk_cycle_decision_actor: (project_id, decided_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_cycle_decision_cycle: (project_id, cycle_id) → test_cycles(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_cycle_decision_action: (`action` in ('CLOSE','REOPEN')).

CHECK ck_cycle_decision_reason: (char_length(trim(`reason`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V9__create_cycle_decisions.sql:26.

### Bảng 3.83. Bảng run_items (Hạng mục thực thi kiểm thử theo cấu hình)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_run_file_pin; UNIQUE ghép uq_run_project_case; UNIQUE ghép uq_run_project_id; NOT NULL; AUTO_INCREMENT; FK ghép fk_run_latest_attempt; FK ghép fk_run_scope_decision | Định danh bản ghi hạng mục thực thi kiểm thử theo cấu hình; tham chiếu execution_attempts.run_item_id, run_scope_decisions.run_item_id. |
| project_id | bigint | UNIQUE ghép uq_run_file_pin; UNIQUE ghép uq_run_project_case; UNIQUE ghép uq_run_project_id; UNIQUE ghép uq_run_scope; NOT NULL; FK ghép fk_run_assignee; FK ghép fk_run_config; FK ghép fk_run_latest_attempt; FK ghép fk_run_revision; FK ghép fk_run_scope_decision | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, cycle_configurations.project_id, execution_attempts.project_id, test_case_revisions.project_id, run_scope_decisions.project_id. |
| cycle_id | bigint | UNIQUE ghép uq_run_file_pin; UNIQUE ghép uq_run_scope; NOT NULL; FK ghép fk_run_config | Chu kỳ kiểm thử theo mô hình cũ; tham chiếu cycle_configurations.cycle_id. |
| configuration_id | bigint | UNIQUE ghép uq_run_file_pin; UNIQUE ghép uq_run_scope; NOT NULL; FK ghép fk_run_config | Cấu hình của chu kỳ kiểm thử; tham chiếu cycle_configurations.id. |
| test_case_id | bigint | UNIQUE ghép uq_run_file_pin; UNIQUE ghép uq_run_project_case; UNIQUE ghép uq_run_scope; NOT NULL; FK ghép fk_run_revision | Test case liên quan; tham chiếu test_case_revisions.test_case_id. |
| revision_id | bigint | UNIQUE ghép uq_run_file_pin; NOT NULL; FK ghép fk_run_revision | Phiên bản test case được sử dụng; tham chiếu test_case_revisions.id. |
| assignee_membership_id | bigint | NOT NULL; FK ghép fk_run_assignee | Thành viên dự án được phân công; tham chiếu project_memberships.id. |
| latest_attempt_id | bigint | NULL được phép; FK ghép fk_run_latest_attempt | Lần thực thi gần nhất; tham chiếu execution_attempts.id. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_run_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| scope_decision_id | bigint | NULL được phép; FK ghép fk_run_scope_decision | Quyết định phạm vi áp dụng cho hạng mục; tham chiếu run_scope_decisions.id. |

Khóa duy nhất ghép uq_run_file_pin: (project_id, cycle_id, configuration_id, id, test_case_id, revision_id).

Khóa duy nhất ghép uq_run_project_case: (project_id, id, test_case_id).

Khóa duy nhất ghép uq_run_project_id: (project_id, id).

Khóa duy nhất ghép uq_run_scope: (project_id, cycle_id, configuration_id, test_case_id).

Khóa ngoại fk_run_assignee: (project_id, assignee_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_run_config: (project_id, cycle_id, configuration_id) → cycle_configurations(project_id, cycle_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_run_latest_attempt: (project_id, id, latest_attempt_id) → execution_attempts(project_id, run_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_run_revision: (project_id, test_case_id, revision_id) → test_case_revisions(project_id, test_case_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_run_scope_decision: (project_id, id, scope_decision_id) → run_scope_decisions(project_id, run_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_run_version: (`lock_version` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:4; Backend/src/main/resources/db/migration/V27__document_edits_and_second_test.sql:3; Backend/src/main/resources/db/migration/V6__create_test_execution.sql:56; Backend/src/main/resources/db/migration/V6__create_test_execution.sql:121; Backend/src/main/resources/db/migration/V9__create_cycle_decisions.sql:23.

### Bảng 3.84. Bảng run_item_assignments (Lịch sử phân công hạng mục thực thi)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử phân công hạng mục thực thi. |
| project_id | bigint | NOT NULL; FK ghép fk_assignment_actor; FK ghép fk_assignment_previous; FK ghép fk_assignment_run; FK ghép fk_assignment_target | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, run_items.project_id. |
| run_item_id | bigint | NOT NULL; FK ghép fk_assignment_run | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |
| previous_membership_id | bigint | NULL được phép; FK ghép fk_assignment_previous | Thành viên được giao trước thay đổi; tham chiếu project_memberships.id. |
| assignee_membership_id | bigint | NOT NULL; FK ghép fk_assignment_target | Thành viên dự án được phân công; tham chiếu project_memberships.id. |
| assigned_by | bigint | NOT NULL; FK ghép fk_assignment_actor | Người bàn giao hoặc phân công; tham chiếu project_memberships.id. |
| reason | varchar(500) | NOT NULL | Lý do thực hiện thao tác. |
| assigned_at | datetime(6) | NOT NULL | Thời điểm bàn giao hoặc phân công. |

Khóa ngoại fk_assignment_actor: (project_id, assigned_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_assignment_previous: (project_id, previous_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_assignment_run: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_assignment_target: (project_id, assignee_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V6__create_test_execution.sql:76.

### Bảng 3.85. Bảng run_scope_decisions (Quyết định đưa vào hoặc loại khỏi phạm vi thực thi)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_scope_decision_run; NOT NULL; AUTO_INCREMENT | Định danh bản ghi quyết định đưa vào hoặc loại khỏi phạm vi thực thi. |
| project_id | bigint | UNIQUE ghép uq_scope_decision_run; NOT NULL; FK ghép fk_scope_decision_actor; FK ghép fk_scope_decision_run | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, run_items.project_id. |
| run_item_id | bigint | UNIQUE ghép uq_scope_decision_run; NOT NULL; FK ghép fk_scope_decision_run | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |
| excluded | tinyint(1) | NOT NULL; CHECK ck_scope_decision_excluded | Cờ loại hạng mục khỏi phạm vi. |
| reason | varchar(1000) | NOT NULL; CHECK ck_scope_decision_reason | Lý do thực hiện thao tác. |
| decided_by | bigint | NOT NULL; FK ghép fk_scope_decision_actor | Người ra quyết định; tham chiếu project_memberships.id. |
| decided_at | datetime(6) | NOT NULL | Thời điểm ra quyết định. |

Khóa duy nhất ghép uq_scope_decision_run: (project_id, run_item_id, id).

Khóa ngoại fk_scope_decision_actor: (project_id, decided_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_scope_decision_run: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_scope_decision_excluded: (`excluded` in (0,1)).

CHECK ck_scope_decision_reason: (char_length(trim(`reason`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V9__create_cycle_decisions.sql:9.

### Bảng 3.86. Bảng execution_attempts (Các lần thực thi kiểm thử theo mô hình cũ)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_attempt_run_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi các lần thực thi kiểm thử theo mô hình cũ. |
| project_id | bigint | UNIQUE ghép uq_attempt_no; UNIQUE ghép uq_attempt_request; UNIQUE ghép uq_attempt_run_id; NOT NULL; FK ghép fk_attempt_build; FK ghép fk_attempt_executor; FK ghép fk_attempt_file_session_project; FK ghép fk_attempt_run | Dự án sở hữu bản ghi; tham chiếu builds.project_id, project_memberships.project_id, file_work_sessions.project_id, run_items.project_id. |
| run_item_id | bigint | UNIQUE ghép uq_attempt_no; UNIQUE ghép uq_attempt_run_id; NOT NULL; FK ghép fk_attempt_run | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |
| attempt_no | int | UNIQUE ghép uq_attempt_no; NOT NULL; CHECK ck_attempt_no | Số thứ tự lần thực hiện. |
| result_code | varchar(16) | NOT NULL; FK fk_attempt_result; CHECK ck_attempt_actual, ck_attempt_reason | Mã kết quả kiểm thử; tham chiếu execution_results.code. |
| build_id | bigint | NOT NULL; FK ghép fk_attempt_build | Bản build dùng cho thao tác; tham chiếu builds.id. |
| executor_membership_id | bigint | NOT NULL; FK ghép fk_attempt_executor | Thành viên thực hiện kiểm thử; tham chiếu project_memberships.id. |
| executed_at | datetime(6) | NOT NULL | Thời điểm thực hiện kiểm thử. |
| actual_result | text | NOT NULL; CHECK ck_attempt_actual | Kết quả thực tế được ghi nhận. |
| reason | varchar(1000) | NOT NULL; CHECK ck_attempt_reason | Lý do thực hiện thao tác. |
| evidence_reference | varchar(1000) | NOT NULL | Tham chiếu bằng chứng kiểm thử. |
| context_snapshot | json | NOT NULL | Ảnh chụp ngữ cảnh khi ghi nhận thao tác. |
| request_key | varchar(64) | UNIQUE ghép uq_attempt_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| file_work_session_id | bigint | NULL được phép; FK ghép fk_attempt_file_session_project | Phiên công việc khi thực thi; tham chiếu file_work_sessions.id. |

Khóa duy nhất ghép uq_attempt_no: (project_id, run_item_id, attempt_no).

Khóa duy nhất ghép uq_attempt_request: (project_id, request_key).

Khóa duy nhất ghép uq_attempt_run_id: (project_id, run_item_id, id).

Khóa ngoại fk_attempt_build: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_attempt_executor: (project_id, executor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_attempt_file_session_project: (project_id, file_work_session_id) → file_work_sessions(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_attempt_result: (result_code) → execution_results(code); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_attempt_run: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_attempt_actual: ((`result_code` <> 'NG') or (char_length(trim(`actual_result`)) > 0)).

CHECK ck_attempt_no: (`attempt_no` > 0).

CHECK ck_attempt_reason: ((`result_code` <> 'P') or (char_length(trim(`reason`)) > 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:129; Backend/src/main/resources/db/migration/V28__global_admin_execution_attribution.sql:14; Backend/src/main/resources/db/migration/V6__create_test_execution.sql:92.

### Bảng 3.87. Bảng execution_results (Danh mục kết quả kiểm thử)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| code | varchar(16) | PK; NOT NULL | Mã định danh nghiệp vụ. |
| label_vi | varchar(50) | NOT NULL | Nhãn hiển thị tiếng Việt. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V6__create_test_execution.sql:9.

### Bảng 3.88. Bảng file_work_groups (Nhóm công việc theo tài liệu và cấu hình)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_fw_group_context; UNIQUE ghép uq_fw_group_document; UNIQUE ghép uq_fw_group_pointer_order; UNIQUE ghép uq_fw_group_project; NOT NULL; AUTO_INCREMENT | Định danh bản ghi nhóm công việc theo tài liệu và cấu hình. |
| project_id | bigint | UNIQUE ghép uq_fw_group_context; UNIQUE ghép uq_fw_group_document; UNIQUE ghép uq_fw_group_pointer_order; UNIQUE ghép uq_fw_group_project; UNIQUE ghép uq_fw_group_request; NOT NULL; FK ghép fk_fw_group_config; FK ghép fk_fw_group_creator; FK ghép fk_fw_group_document; FK ghép fk_fw_group_editor | Dự án sở hữu bản ghi; tham chiếu cycle_configurations.project_id, project_memberships.project_id, import_batches.project_id. |
| document_id | bigint | UNIQUE ghép uq_fw_group_context; UNIQUE ghép uq_fw_group_document; NOT NULL; FK ghép fk_fw_group_document | Tài liệu test case liên quan; tham chiếu import_batches.id. |
| cycle_id | bigint | UNIQUE ghép uq_fw_group_context; NOT NULL; FK ghép fk_fw_group_config | Chu kỳ kiểm thử theo mô hình cũ; tham chiếu cycle_configurations.cycle_id. |
| configuration_id | bigint | UNIQUE ghép uq_fw_group_context; NOT NULL; FK ghép fk_fw_group_config | Cấu hình của chu kỳ kiểm thử; tham chiếu cycle_configurations.id. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_fw_group_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| created_by | bigint | NOT NULL; FK ghép fk_fw_group_creator | Người tạo bản ghi; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_by | bigint | NOT NULL; FK ghép fk_fw_group_editor | Người cập nhật gần nhất; tham chiếu project_memberships.id. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| request_key | varchar(64) | UNIQUE ghép uq_fw_group_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |

Khóa duy nhất ghép uq_fw_group_context: (project_id, id, document_id, cycle_id, configuration_id).

Khóa duy nhất ghép uq_fw_group_document: (project_id, id, document_id).

Khóa duy nhất ghép uq_fw_group_pointer_order: (id, project_id).

Khóa duy nhất ghép uq_fw_group_project: (project_id, id).

Khóa duy nhất ghép uq_fw_group_request: (project_id, request_key).

Khóa ngoại fk_fw_group_config: (project_id, cycle_id, configuration_id) → cycle_configurations(project_id, cycle_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_group_creator: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_group_document: (project_id, document_id) → import_batches(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_group_editor: (project_id, updated_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_fw_group_version: (`lock_version` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:7; Backend/src/main/resources/db/migration/V19__separate_qa_answer_pointer_index.sql:17; Backend/src/main/resources/db/migration/V29__split_file_assignments.sql:3.

### Bảng 3.89. Bảng file_work_group_items (Các case trong nhóm công việc tài liệu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, group_id, run_item_id); UNIQUE ghép uq_fw_item_run; UNIQUE ghép uq_fw_item_source; NOT NULL; FK ghép fk_fw_item_group; FK ghép fk_fw_item_run_pin; FK ghép fk_fw_item_source | Dự án sở hữu bản ghi; tham chiếu file_work_groups.project_id, run_items.project_id, import_rows.project_id. |
| group_id | bigint | PK ghép (project_id, group_id, run_item_id); UNIQUE ghép uq_fw_item_source; NOT NULL; FK ghép fk_fw_item_group | Nhóm công việc tài liệu; tham chiếu file_work_groups.id. |
| document_id | bigint | NOT NULL; FK ghép fk_fw_item_group; FK ghép fk_fw_item_source | Tài liệu test case liên quan; tham chiếu file_work_groups.document_id, import_rows.batch_id. |
| cycle_id | bigint | NOT NULL; FK ghép fk_fw_item_group; FK ghép fk_fw_item_run_pin | Chu kỳ kiểm thử theo mô hình cũ; tham chiếu file_work_groups.cycle_id, run_items.cycle_id. |
| configuration_id | bigint | NOT NULL; FK ghép fk_fw_item_group; FK ghép fk_fw_item_run_pin | Cấu hình của chu kỳ kiểm thử; tham chiếu file_work_groups.configuration_id, run_items.configuration_id. |
| import_row_id | bigint | UNIQUE ghép uq_fw_item_source; NOT NULL; FK ghép fk_fw_item_source | Dòng nhập test case; tham chiếu import_rows.id. |
| run_item_id | bigint | PK ghép (project_id, group_id, run_item_id); UNIQUE ghép uq_fw_item_run; NOT NULL; FK ghép fk_fw_item_run_pin | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |
| test_case_id | bigint | NOT NULL; FK ghép fk_fw_item_run_pin; FK ghép fk_fw_item_source | Test case liên quan; tham chiếu run_items.test_case_id, import_rows.target_case_id. |
| revision_id | bigint | NOT NULL; FK ghép fk_fw_item_run_pin | Phiên bản test case được sử dụng; tham chiếu run_items.revision_id. |

Khóa chính ghép PRIMARY: (project_id, group_id, run_item_id).

Khóa duy nhất ghép uq_fw_item_run: (project_id, run_item_id).

Khóa duy nhất ghép uq_fw_item_source: (project_id, group_id, import_row_id).

Khóa ngoại fk_fw_item_group: (project_id, group_id, document_id, cycle_id, configuration_id) → file_work_groups(project_id, id, document_id, cycle_id, configuration_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_item_run_pin: (project_id, cycle_id, configuration_id, run_item_id, test_case_id, revision_id) → run_items(project_id, cycle_id, configuration_id, id, test_case_id, revision_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_item_source: (project_id, document_id, import_row_id, test_case_id) → import_rows(project_id, batch_id, id, target_case_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:34.

### Bảng 3.90. Bảng file_work_sessions (Phiên thực hiện công việc trên thiết bị)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_fw_session_executor; UNIQUE ghép uq_fw_session_group; UNIQUE ghép uq_fw_session_project; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên thực hiện công việc trên thiết bị. |
| project_id | bigint | UNIQUE ghép uq_fw_session_executor; UNIQUE ghép uq_fw_session_group; UNIQUE ghép uq_fw_session_group_doing; UNIQUE ghép uq_fw_session_project; NOT NULL; FK ghép fk_fw_session_asset_allocation; FK ghép fk_fw_session_build; FK ghép fk_fw_session_executor; FK ghép fk_fw_session_group | Dự án sở hữu bản ghi; tham chiếu device_allocations.project_id, builds.project_id, project_memberships.project_id, file_work_groups.project_id. |
| group_id | bigint | UNIQUE ghép uq_fw_session_group; NOT NULL; FK ghép fk_fw_session_group | Nhóm công việc tài liệu; tham chiếu file_work_groups.id. |
| executor_membership_id | bigint | UNIQUE ghép uq_fw_session_executor; NOT NULL; FK ghép fk_fw_session_executor | Thành viên thực hiện kiểm thử; tham chiếu project_memberships.id. |
| allocation_id | bigint | NOT NULL; FK ghép fk_fw_session_asset_allocation | Lần bàn giao thiết bị; tham chiếu device_allocations.id. |
| asset_id | bigint | NOT NULL; FK ghép fk_fw_session_asset_allocation | Thiết bị vật lý trong kho; tham chiếu device_allocations.asset_id. |
| build_id | bigint | NOT NULL; FK ghép fk_fw_session_build | Bản build dùng cho thao tác; tham chiếu builds.id. |
| state | varchar(16) | NOT NULL; CHECK ck_fw_session_end, ck_fw_session_state | Trạng thái xử lý. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_fw_session_version | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| context_snapshot | json | NOT NULL | Ảnh chụp ngữ cảnh khi ghi nhận thao tác. |
| started_at | datetime(6) | NOT NULL; CHECK ck_fw_session_time | Thời điểm bắt đầu phiên. |
| last_transition_at | datetime(6) | NOT NULL; CHECK ck_fw_session_time | Thời điểm chuyển trạng thái gần nhất. |
| ended_at | datetime(6) | NULL được phép; CHECK ck_fw_session_end, ck_fw_session_time | Thời điểm kết thúc phiên. |
| active_asset_id | bigint | UNIQUE; NULL được phép; GENERATED STORED AS (case when (`state` = 'DOING') then `asset_id` else NULL end) | Mã thiết bị được sinh khi bản ghi còn hoạt động, phục vụ ngăn cấp trùng. |
| active_group_id | bigint | UNIQUE ghép uq_fw_session_group_doing; NULL được phép; GENERATED STORED AS (case when (`state` = 'DOING') then `group_id` else NULL end) | Mã nhóm được sinh cho phiên đang hoạt động, phục vụ chống trùng phiên. |

Khóa duy nhất ghép uq_fw_session_executor: (project_id, id, executor_membership_id).

Khóa duy nhất ghép uq_fw_session_group: (project_id, group_id, id).

Khóa duy nhất ghép uq_fw_session_group_doing: (project_id, active_group_id).

Khóa duy nhất ghép uq_fw_session_project: (project_id, id).

Khóa ngoại fk_fw_session_asset_allocation: (project_id, allocation_id, asset_id) → device_allocations(project_id, id, asset_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_session_build: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_session_executor: (project_id, executor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_session_group: (project_id, group_id) → file_work_groups(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_fw_session_end: (((`state` in ('DOING','PAUSED')) and (`ended_at` is null)) or ((`state` in ('COMPLETED','CANCELLED')) and (`ended_at` is not null))).

CHECK ck_fw_session_state: (`state` in ('DOING','PAUSED','COMPLETED','CANCELLED')).

CHECK ck_fw_session_time: ((`last_transition_at` >= `started_at`) and ((`ended_at` is null) or (`ended_at` >= `started_at`))).

CHECK ck_fw_session_version: (`lock_version` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:52; Backend/src/main/resources/db/migration/V28__global_admin_execution_attribution.sql:7.

### Bảng 3.91. Bảng file_work_history (Lịch sử nhóm và phiên công việc)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử nhóm và phiên công việc. |
| project_id | bigint | NOT NULL; FK ghép fk_fw_history_actor; FK ghép fk_fw_history_group; FK ghép fk_fw_history_session | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, file_work_groups.project_id, file_work_sessions.project_id. |
| group_id | bigint | NOT NULL; FK ghép fk_fw_history_group; FK ghép fk_fw_history_session | Nhóm công việc tài liệu; tham chiếu file_work_groups.id, file_work_sessions.group_id. |
| session_id | bigint | NULL được phép; FK ghép fk_fw_history_session | Phiên công việc tài liệu; tham chiếu file_work_sessions.id. |
| action | varchar(16) | NOT NULL; CHECK ck_fw_history_action | Mã thao tác. |
| from_state | varchar(16) | NULL được phép; CHECK ck_fw_history_from | Trạng thái trước thao tác. |
| to_state | varchar(16) | NULL được phép; CHECK ck_fw_history_to | Trạng thái sau thao tác. |
| group_version | bigint | NOT NULL; CHECK ck_fw_history_version | Phiên bản nhóm công việc. |
| session_version | bigint | NULL được phép; CHECK ck_fw_history_version | Phiên bản phiên công việc. |
| reason | varchar(1000) | NOT NULL | Lý do thực hiện thao tác. |
| details_json | json | NOT NULL | Chi tiết thao tác ở dạng JSON. |
| actor_membership_id | bigint | NOT NULL; FK ghép fk_fw_history_actor | Thành viên dự án thực hiện thao tác; tham chiếu project_memberships.id. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa ngoại fk_fw_history_actor: (project_id, actor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_history_group: (project_id, group_id) → file_work_groups(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_history_session: (project_id, group_id, session_id) → file_work_sessions(project_id, group_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_fw_history_action: (`action` in ('CREATE','ASSIGN','START','PAUSE','RESUME','COMPLETE','CANCEL')).

CHECK ck_fw_history_from: ((`from_state` is null) or (`from_state` in ('READY','DOING','PAUSED','COMPLETED','CANCELLED'))).

CHECK ck_fw_history_to: ((`to_state` is null) or (`to_state` in ('READY','DOING','PAUSED','COMPLETED','CANCELLED'))).

CHECK ck_fw_history_version: ((`group_version` >= 0) and ((`session_version` is null) or (`session_version` >= 0))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:104.

### Bảng 3.92. Bảng file_work_commands (Biên nhận thao tác công việc tài liệu)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi biên nhận thao tác công việc tài liệu. |
| project_id | bigint | UNIQUE ghép uq_fw_command_request; NOT NULL; FK ghép fk_fw_command_actor; FK ghép fk_fw_command_group; FK ghép fk_fw_command_session | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, file_work_groups.project_id, file_work_sessions.project_id. |
| group_id | bigint | NOT NULL; FK ghép fk_fw_command_group; FK ghép fk_fw_command_session | Nhóm công việc tài liệu; tham chiếu file_work_groups.id, file_work_sessions.group_id. |
| session_id | bigint | NULL được phép; FK ghép fk_fw_command_session | Phiên công việc tài liệu; tham chiếu file_work_sessions.id. |
| action | varchar(16) | NOT NULL; CHECK ck_fw_command_action | Mã thao tác. |
| actor_membership_id | bigint | NOT NULL; FK ghép fk_fw_command_actor | Thành viên dự án thực hiện thao tác; tham chiếu project_memberships.id. |
| request_key | varchar(64) | UNIQUE ghép uq_fw_command_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| response_json | json | NOT NULL | Phản hồi được lưu để trả lại khi yêu cầu lặp. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa duy nhất ghép uq_fw_command_request: (project_id, request_key).

Khóa ngoại fk_fw_command_actor: (project_id, actor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_command_group: (project_id, group_id) → file_work_groups(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_fw_command_session: (project_id, group_id, session_id) → file_work_sessions(project_id, group_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_fw_command_action: (`action` in ('CREATE','ASSIGN','START','PAUSE','RESUME','COMPLETE','CANCEL')).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V17__file_work_groups_and_sessions.sql:85.

### Bảng 3.93. Bảng bug_retest_state (Trạng thái vòng kiểm thử lại Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép bug_retest_state_ibfk_1; FK ghép bug_retest_state_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu bug_details.project_id, bug_coverage_revisions.project_id. |
| work_item_id | bigint | PK ghép (project_id, work_item_id); NOT NULL; FK ghép bug_retest_state_ibfk_1; FK ghép bug_retest_state_ibfk_2 | Ticket liên quan; tham chiếu bug_details.work_item_id, bug_coverage_revisions.work_item_id. |
| round_no | bigint | NOT NULL; DEFAULT 0; CHECK bug_retest_state_chk_1 | Số vòng xác minh Bug. |
| current_coverage_id | bigint | NULL được phép; FK ghép bug_retest_state_ibfk_2 | Phiên bản phạm vi xác minh hiện tại; tham chiếu bug_coverage_revisions.id. |

Khóa chính ghép PRIMARY: (project_id, work_item_id).

Khóa ngoại bug_retest_state_ibfk_1: (project_id, work_item_id) → bug_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_retest_state_ibfk_2: (project_id, work_item_id, current_coverage_id) → bug_coverage_revisions(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK bug_retest_state_chk_1: (`round_no` >= 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:16.

### Bảng 3.94. Bảng bug_coverage_revisions (Phiên bản phạm vi xác minh Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép project_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên bản phạm vi xác minh bug. |
| project_id | bigint | UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_revisions_ibfk_1; FK ghép bug_coverage_revisions_ibfk_2; FK ghép bug_coverage_revisions_ibfk_3 | Dự án sở hữu bản ghi; tham chiếu bug_details.project_id, builds.project_id, project_memberships.project_id. |
| work_item_id | bigint | UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_revisions_ibfk_1 | Ticket liên quan; tham chiếu bug_details.work_item_id. |
| revision_no | bigint | UNIQUE ghép project_id_2; NOT NULL; CHECK bug_coverage_revisions_chk_1 | Số thứ tự phiên bản nội dung. |
| round_no | bigint | NOT NULL; CHECK bug_coverage_revisions_chk_1 | Số vòng xác minh Bug. |
| build_id | bigint | NOT NULL; FK ghép bug_coverage_revisions_ibfk_2 | Bản build dùng cho thao tác; tham chiếu builds.id. |
| reason | varchar(1000) | NOT NULL; CHECK bug_coverage_revisions_chk_1 | Lý do thực hiện thao tác. |
| created_by | bigint | NOT NULL; FK ghép bug_coverage_revisions_ibfk_3 | Người tạo bản ghi; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Khóa duy nhất ghép project_id: (project_id, work_item_id, id).

Khóa duy nhất ghép project_id_2: (project_id, work_item_id, revision_no).

Khóa ngoại bug_coverage_revisions_ibfk_1: (project_id, work_item_id) → bug_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_coverage_revisions_ibfk_2: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_coverage_revisions_ibfk_3: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK bug_coverage_revisions_chk_1: ((`revision_no` > 0) and (`round_no` > 0) and (char_length(trim(`reason`)) > 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:4.

### Bảng 3.95. Bảng bug_coverage_items (Các hạng mục thuộc phạm vi xác minh)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; AUTO_INCREMENT | Định danh bản ghi các hạng mục thuộc phạm vi xác minh. |
| project_id | bigint | UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_items_ibfk_1; FK ghép bug_coverage_items_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu bug_coverage_revisions.project_id, run_items.project_id. |
| work_item_id | bigint | UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_items_ibfk_1 | Ticket liên quan; tham chiếu bug_coverage_revisions.work_item_id. |
| coverage_revision_id | bigint | UNIQUE ghép coverage_revision_id; UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_items_ibfk_1 | Phiên bản phạm vi xác minh Bug; tham chiếu bug_coverage_revisions.id. |
| run_item_id | bigint | UNIQUE ghép coverage_revision_id; UNIQUE ghép project_id_2; NOT NULL; FK ghép bug_coverage_items_ibfk_2 | Hạng mục thực thi kiểm thử; tham chiếu run_items.id. |

Khóa duy nhất ghép coverage_revision_id: (coverage_revision_id, run_item_id).

Khóa duy nhất ghép project_id: (project_id, work_item_id, coverage_revision_id, id).

Khóa duy nhất ghép project_id_2: (project_id, work_item_id, coverage_revision_id, id, run_item_id).

Khóa ngoại bug_coverage_items_ibfk_1: (project_id, work_item_id, coverage_revision_id) → bug_coverage_revisions(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_coverage_items_ibfk_2: (project_id, run_item_id) → run_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:26.

### Bảng 3.96. Bảng bug_closure_decisions (Quyết định kết thúc hoặc mở lại Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi quyết định kết thúc hoặc mở lại bug. |
| project_id | bigint | NOT NULL; FK ghép bug_closure_decisions_ibfk_1; FK ghép bug_closure_decisions_ibfk_2; FK ghép bug_closure_decisions_ibfk_3; FK ghép bug_closure_decisions_ibfk_4; FK ghép bug_closure_decisions_ibfk_5 | Dự án sở hữu bản ghi; tham chiếu bug_details.project_id, work_item_attachments.project_id, bug_coverage_revisions.project_id, builds.project_id, project_memberships.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép bug_closure_decisions_ibfk_1; FK ghép bug_closure_decisions_ibfk_2; FK ghép bug_closure_decisions_ibfk_3 | Ticket liên quan; tham chiếu bug_details.work_item_id, work_item_attachments.work_item_id, bug_coverage_revisions.work_item_id. |
| decision_kind | varchar(20) | NOT NULL; CHECK bug_closure_decisions_chk_1, bug_closure_decisions_chk_3 | Loại quyết định xử lý Bug. |
| reason | varchar(1000) | NOT NULL; CHECK bug_closure_decisions_chk_2 | Lý do thực hiện thao tác. |
| evidence_attachment_id | char(36) | NULL được phép; FK ghép bug_closure_decisions_ibfk_2; CHECK bug_closure_decisions_chk_3 | Tệp đính kèm làm bằng chứng; tham chiếu work_item_attachments.id. |
| source_reference | varchar(1000) | NOT NULL; CHECK bug_closure_decisions_chk_3 | Thông tin tham chiếu nguồn. |
| coverage_revision_id | bigint | NULL được phép; FK ghép bug_closure_decisions_ibfk_3 | Phiên bản phạm vi xác minh Bug; tham chiếu bug_coverage_revisions.id. |
| round_no | bigint | NOT NULL | Số vòng xác minh Bug. |
| build_id | bigint | NULL được phép; FK ghép bug_closure_decisions_ibfk_4 | Bản build dùng cho thao tác; tham chiếu builds.id. |
| decided_by | bigint | NOT NULL; FK ghép bug_closure_decisions_ibfk_5 | Người ra quyết định; tham chiếu project_memberships.id. |
| decided_at | datetime(6) | NOT NULL | Thời điểm ra quyết định. |

Khóa ngoại bug_closure_decisions_ibfk_1: (project_id, work_item_id) → bug_details(project_id, work_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_closure_decisions_ibfk_2: (project_id, work_item_id, evidence_attachment_id) → work_item_attachments(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_closure_decisions_ibfk_3: (project_id, work_item_id, coverage_revision_id) → bug_coverage_revisions(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_closure_decisions_ibfk_4: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_closure_decisions_ibfk_5: (project_id, decided_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK bug_closure_decisions_chk_1: (`decision_kind` in ('FIXED','UNREPRODUCIBLE','WONTFIX','REOPEN')).

CHECK bug_closure_decisions_chk_2: (char_length(trim(`reason`)) > 0).

CHECK bug_closure_decisions_chk_3: ((`decision_kind` not in ('UNREPRODUCIBLE','WONTFIX')) or ((`evidence_attachment_id` is not null) and (char_length(trim(`source_reference`)) > 0))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:86.

### Bảng 3.97. Bảng bug_verification_attempts (Kết quả từng lần xác minh Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi kết quả từng lần xác minh bug. |
| project_id | bigint | UNIQUE ghép project_id; NOT NULL; FK ghép bug_verification_attempts_ibfk_1; FK ghép bug_verification_attempts_ibfk_2; FK ghép bug_verification_attempts_ibfk_3; FK ghép bug_verification_attempts_ibfk_4 | Dự án sở hữu bản ghi; tham chiếu retest_request_items.project_id, work_item_attachments.project_id, execution_attempts.project_id, project_memberships.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép bug_verification_attempts_ibfk_1; FK ghép bug_verification_attempts_ibfk_2 | Ticket liên quan; tham chiếu retest_request_items.work_item_id, work_item_attachments.work_item_id. |
| request_id | bigint | UNIQUE ghép project_id; NOT NULL; FK ghép bug_verification_attempts_ibfk_1 | Yêu cầu kiểm thử lại được xác minh; tham chiếu retest_request_items.request_id. |
| coverage_item_id | bigint | UNIQUE ghép project_id; NOT NULL; FK ghép bug_verification_attempts_ibfk_1 | Hạng mục trong phạm vi xác minh Bug; tham chiếu retest_request_items.coverage_item_id. |
| run_item_id | bigint | NOT NULL; FK ghép bug_verification_attempts_ibfk_1; FK ghép bug_verification_attempts_ibfk_3 | Hạng mục thực thi kiểm thử; tham chiếu retest_request_items.run_item_id, execution_attempts.run_item_id. |
| verdict | varchar(8) | NOT NULL; CHECK bug_verification_attempts_chk_1 | Kết luận xác minh Bug. |
| actual_result | text | NOT NULL; CHECK bug_verification_attempts_chk_2 | Kết quả thực tế được ghi nhận. |
| evidence_attachment_id | char(36) | NULL được phép; FK ghép bug_verification_attempts_ibfk_2 | Tệp đính kèm làm bằng chứng; tham chiếu work_item_attachments.id. |
| execution_attempt_id | bigint | NULL được phép; FK ghép bug_verification_attempts_ibfk_3 | Lần thực thi làm bằng chứng xác minh; tham chiếu execution_attempts.id. |
| verified_by | bigint | NOT NULL; FK ghép bug_verification_attempts_ibfk_4 | Người xác minh; tham chiếu project_memberships.id. |
| verified_at | datetime(6) | NOT NULL | Thời điểm xác minh. |

Khóa duy nhất ghép project_id: (project_id, request_id, coverage_item_id).

Khóa ngoại bug_verification_attempts_ibfk_1: (project_id, work_item_id, request_id, coverage_item_id, run_item_id) → retest_request_items(project_id, work_item_id, request_id, coverage_item_id, run_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_verification_attempts_ibfk_2: (project_id, work_item_id, evidence_attachment_id) → work_item_attachments(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_verification_attempts_ibfk_3: (project_id, run_item_id, execution_attempt_id) → execution_attempts(project_id, run_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại bug_verification_attempts_ibfk_4: (project_id, verified_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK bug_verification_attempts_chk_1: (`verdict` in ('PASS','FAIL')).

CHECK bug_verification_attempts_chk_2: (char_length(trim(`actual_result`)) > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:70.

### Bảng 3.98. Bảng retest_requests (Yêu cầu kiểm thử lại Bug)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép project_id; UNIQUE ghép project_id_2; NOT NULL; AUTO_INCREMENT | Định danh bản ghi yêu cầu kiểm thử lại bug. |
| project_id | bigint | UNIQUE ghép project_id; UNIQUE ghép project_id_2; UNIQUE ghép project_id_3; NOT NULL; FK ghép retest_requests_ibfk_1; FK ghép retest_requests_ibfk_2; FK ghép retest_requests_ibfk_3; FK ghép retest_requests_ibfk_4; FK ghép retest_requests_ibfk_5; FK ghép retest_requests_ibfk_6; FK ghép retest_requests_ibfk_7 | Dự án sở hữu bản ghi; tham chiếu bug_coverage_revisions.project_id, builds.project_id, environments.project_id, devices.project_id, project_memberships.project_id. |
| work_item_id | bigint | UNIQUE ghép project_id_2; NOT NULL; FK ghép retest_requests_ibfk_1 | Ticket liên quan; tham chiếu bug_coverage_revisions.work_item_id. |
| coverage_revision_id | bigint | UNIQUE ghép project_id_2; NOT NULL; FK ghép retest_requests_ibfk_1 | Phiên bản phạm vi xác minh Bug; tham chiếu bug_coverage_revisions.id. |
| round_no | bigint | NOT NULL; CHECK retest_requests_chk_3 | Số vòng xác minh Bug. |
| build_id | bigint | NOT NULL; FK ghép retest_requests_ibfk_2 | Bản build dùng cho thao tác; tham chiếu builds.id. |
| environment_id | bigint | NOT NULL; FK ghép retest_requests_ibfk_3 | Môi trường kiểm thử liên quan; tham chiếu environments.id. |
| device_id | bigint | NOT NULL; FK ghép retest_requests_ibfk_4 | Thiết bị kiểm thử theo danh mục dự án; tham chiếu devices.id. |
| verification_scope | varchar(16) | NOT NULL; CHECK retest_requests_chk_1 | Phạm vi kiểm thử lại được yêu cầu. |
| assignee_membership_id | bigint | NOT NULL; FK ghép retest_requests_ibfk_5 | Thành viên dự án được phân công; tham chiếu project_memberships.id. |
| status | varchar(16) | NOT NULL; DEFAULT OPEN; CHECK retest_requests_chk_2 | Trạng thái xử lý bản ghi. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK retest_requests_chk_3 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| reason | varchar(1000) | NOT NULL | Lý do thực hiện thao tác. |
| created_by | bigint | NOT NULL; FK ghép retest_requests_ibfk_6 | Người tạo bản ghi; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| request_key | varchar(64) | UNIQUE ghép project_id_3; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| context_snapshot | json | NOT NULL | Ảnh chụp ngữ cảnh khi ghi nhận thao tác. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| submit_request_key | varchar(64) | NULL được phép | Khóa chống gửi trùng kết quả kiểm thử lại. |
| submit_checksum | char(64) | NULL được phép | Checksum nội dung gửi kết quả. |
| submitted_by | bigint | NULL được phép; FK ghép retest_requests_ibfk_7 | Người gửi kết quả; tham chiếu project_memberships.id. |
| submitted_at | datetime(6) | NULL được phép | Thời điểm gửi kết quả. |

Khóa duy nhất ghép project_id: (project_id, id).

Khóa duy nhất ghép project_id_2: (project_id, work_item_id, coverage_revision_id, id).

Khóa duy nhất ghép project_id_3: (project_id, request_key).

Khóa ngoại retest_requests_ibfk_1: (project_id, work_item_id, coverage_revision_id) → bug_coverage_revisions(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_2: (project_id, build_id) → builds(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_3: (project_id, environment_id) → environments(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_4: (project_id, device_id) → devices(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_5: (project_id, assignee_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_6: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_requests_ibfk_7: (project_id, submitted_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK retest_requests_chk_1: (`verification_scope` in ('BUG_ONLY','FULL_CASE')).

CHECK retest_requests_chk_2: (`status` in ('OPEN','SUBMITTED','CANCELLED')).

CHECK retest_requests_chk_3: ((`round_no` > 0) and (`lock_version` >= 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:35.

### Bảng 3.99. Bảng retest_request_items (Hạng mục trong yêu cầu kiểm thử lại)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | PK ghép (project_id, request_id, coverage_item_id); UNIQUE ghép project_id; NOT NULL; FK ghép retest_request_items_ibfk_1; FK ghép retest_request_items_ibfk_2 | Dự án sở hữu bản ghi; tham chiếu retest_requests.project_id, bug_coverage_items.project_id. |
| work_item_id | bigint | UNIQUE ghép project_id; NOT NULL; FK ghép retest_request_items_ibfk_1; FK ghép retest_request_items_ibfk_2 | Ticket liên quan; tham chiếu retest_requests.work_item_id, bug_coverage_items.work_item_id. |
| coverage_revision_id | bigint | NOT NULL; FK ghép retest_request_items_ibfk_1; FK ghép retest_request_items_ibfk_2 | Phiên bản phạm vi xác minh Bug; tham chiếu retest_requests.coverage_revision_id, bug_coverage_items.coverage_revision_id. |
| request_id | bigint | PK ghép (project_id, request_id, coverage_item_id); UNIQUE ghép project_id; NOT NULL; FK ghép retest_request_items_ibfk_1 | Định danh yêu cầu để truy vết; tham chiếu retest_requests.id. |
| coverage_item_id | bigint | PK ghép (project_id, request_id, coverage_item_id); UNIQUE ghép project_id; NOT NULL; FK ghép retest_request_items_ibfk_2 | Hạng mục trong phạm vi xác minh Bug; tham chiếu bug_coverage_items.id. |
| run_item_id | bigint | UNIQUE ghép project_id; NOT NULL; FK ghép retest_request_items_ibfk_2 | Hạng mục thực thi kiểm thử; tham chiếu bug_coverage_items.run_item_id. |

Khóa chính ghép PRIMARY: (project_id, request_id, coverage_item_id).

Khóa duy nhất ghép project_id: (project_id, work_item_id, request_id, coverage_item_id, run_item_id).

Khóa ngoại retest_request_items_ibfk_1: (project_id, work_item_id, coverage_revision_id, request_id) → retest_requests(project_id, work_item_id, coverage_revision_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại retest_request_items_ibfk_2: (project_id, work_item_id, coverage_revision_id, coverage_item_id, run_item_id) → bug_coverage_items(project_id, work_item_id, coverage_revision_id, id, run_item_id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V8__create_bug_retest.sql:61.

## Bộ quy tắc

### Bảng 3.100. Bảng rulesets (Bộ quy tắc kiểm thử)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ruleset_project_id; NOT NULL; AUTO_INCREMENT; FK ghép fk_ruleset_active_version | Định danh bản ghi bộ quy tắc kiểm thử; tham chiếu rule_versions.ruleset_id. |
| project_id | bigint | UNIQUE ghép uq_ruleset_project_code; UNIQUE ghép uq_ruleset_project_id; NOT NULL; FK ghép fk_ruleset_active_version; FK fk_ruleset_project | Dự án sở hữu bản ghi; tham chiếu rule_versions.project_id, projects.id. |
| code | varchar(32) | UNIQUE ghép uq_ruleset_project_code; NOT NULL | Mã định danh nghiệp vụ. |
| name | varchar(100) | NOT NULL | Tên hiển thị. |
| active | tinyint(1) | NOT NULL; DEFAULT 1 | Cờ đang hoạt động. |
| active_version_id | bigint | NULL được phép; FK ghép fk_ruleset_active_version | Phiên bản bộ quy tắc đang hiệu lực; tham chiếu rule_versions.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |

Khóa duy nhất ghép uq_ruleset_project_code: (project_id, code).

Khóa duy nhất ghép uq_ruleset_project_id: (project_id, id).

Khóa ngoại fk_ruleset_active_version: (project_id, id, active_version_id) → rule_versions(project_id, ruleset_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ruleset_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:133; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:170.

### Bảng 3.101. Bảng rule_versions (Phiên bản bộ quy tắc)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_rule_version_project_id; UNIQUE ghép uq_rv_ruleset_id; NOT NULL; AUTO_INCREMENT | Định danh bản ghi phiên bản bộ quy tắc. |
| project_id | bigint | UNIQUE ghép uq_rule_version_project_id; UNIQUE ghép uq_rv_ruleset_id; UNIQUE ghép uq_rv_ruleset_no; NOT NULL; FK ghép fk_rv_created_by; FK ghép fk_rv_published_by; FK ghép fk_rv_ruleset | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, rulesets.project_id. |
| ruleset_id | bigint | UNIQUE ghép uq_rv_ruleset_id; UNIQUE ghép uq_rv_ruleset_no; NOT NULL; FK ghép fk_rv_ruleset | Bộ quy tắc; tham chiếu rulesets.id. |
| version_no | int | UNIQUE ghép uq_rv_ruleset_no; NOT NULL | Số thứ tự phiên bản bộ quy tắc. |
| content_json | json | NOT NULL | Nội dung có cấu trúc ở dạng JSON. |
| published_at | datetime(6) | NULL được phép | Thời điểm công bố. |
| published_by | bigint | NULL được phép; FK ghép fk_rv_published_by | Người công bố; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| created_by | bigint | NOT NULL; FK ghép fk_rv_created_by | Người tạo bản ghi; tham chiếu project_memberships.id. |

Khóa duy nhất ghép uq_rule_version_project_id: (project_id, id).

Khóa duy nhất ghép uq_rv_ruleset_id: (project_id, ruleset_id, id).

Khóa duy nhất ghép uq_rv_ruleset_no: (project_id, ruleset_id, version_no).

Khóa ngoại fk_rv_created_by: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_rv_published_by: (project_id, published_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_rv_ruleset: (project_id, ruleset_id) → rulesets(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V11__version_project_settings.sql:10; Backend/src/main/resources/db/migration/V3__create_project_catalogs.sql:148.

## Redmine và AI

### Bảng 3.102. Bảng redmine_bindings (Liên kết Ticket nội bộ với Redmine)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_redmine_binding_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi liên kết ticket nội bộ với redmine. |
| project_id | bigint | UNIQUE ghép uq_redmine_binding_scope; UNIQUE ghép uq_redmine_binding_work; NOT NULL; FK ghép fk_redmine_binding_actor; FK ghép fk_redmine_binding_work | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, work_items.project_id. |
| work_item_id | bigint | UNIQUE ghép uq_redmine_binding_scope; UNIQUE ghép uq_redmine_binding_work; NOT NULL; FK ghép fk_redmine_binding_work | Ticket liên quan; tham chiếu work_items.id. |
| correlation_marker | char(36) | UNIQUE; NOT NULL | Dấu liên kết để nhận diện Ticket khi đồng bộ. |
| instance_hash | char(64) | UNIQUE ghép uq_redmine_remote; NOT NULL | Mã băm nhận diện máy chủ tích hợp. |
| configuration_json | json | NOT NULL | Ảnh chụp cấu hình tích hợp ở dạng JSON. |
| external_issue_id | bigint | UNIQUE ghép uq_redmine_remote; NULL được phép; CHECK ck_redmine_remote_id | Định danh Ticket trên Redmine. |
| create_attempted | tinyint(1) | NOT NULL; DEFAULT 0; CHECK ck_redmine_create_attempted | Đã thử tạo Ticket trên hệ thống ngoài. |
| delivered_source_version | bigint | NULL được phép | Phiên bản dữ liệu nội bộ đã gửi thành công. |
| delivered_fingerprint | char(64) | NULL được phép | Dấu vân tay dữ liệu đã gửi. |
| delivered_payload | json | NULL được phép | Nội dung đã gửi thành công. |
| observed_fingerprint | char(64) | NULL được phép | Dấu vân tay dữ liệu quan sát từ hệ thống ngoài. |
| observed_payload | json | NULL được phép | Dữ liệu quan sát từ hệ thống ngoài. |
| observed_at | datetime(6) | NULL được phép | Thời điểm quan sát trạng thái hệ thống ngoài. |
| created_by | bigint | NOT NULL; FK ghép fk_redmine_binding_actor | Người tạo bản ghi; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |

Khóa duy nhất ghép uq_redmine_binding_scope: (project_id, work_item_id, id).

Khóa duy nhất ghép uq_redmine_binding_work: (project_id, work_item_id).

Khóa duy nhất ghép uq_redmine_remote: (instance_hash, external_issue_id).

Khóa ngoại fk_redmine_binding_actor: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_redmine_binding_work: (project_id, work_item_id) → work_items(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_redmine_create_attempted: (`create_attempted` in (0,1)).

CHECK ck_redmine_remote_id: ((`external_issue_id` is null) or (`external_issue_id` > 0)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V10__create_redmine_outbox.sql:2.

### Bảng 3.103. Bảng redmine_outbox (Hàng đợi đồng bộ Redmine)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_redmine_outbox_scope; NOT NULL; AUTO_INCREMENT | Định danh bản ghi hàng đợi đồng bộ redmine. |
| project_id | bigint | UNIQUE ghép uq_redmine_outbox_scope; UNIQUE ghép uq_redmine_request; NOT NULL; FK ghép fk_redmine_outbox_actor; FK ghép fk_redmine_outbox_binding; FK ghép fk_redmine_outbox_dispatch_actor | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, redmine_bindings.project_id. |
| work_item_id | bigint | NOT NULL; FK ghép fk_redmine_outbox_binding | Ticket liên quan; tham chiếu redmine_bindings.work_item_id. |
| binding_id | bigint | NOT NULL; FK ghép fk_redmine_outbox_binding | Liên kết Ticket với Redmine; tham chiếu redmine_bindings.id. |
| operation | varchar(16) | NOT NULL; CHECK ck_redmine_operation | Loại thao tác tích hợp. |
| status | varchar(20) | NOT NULL; DEFAULT QUEUED; CHECK ck_redmine_delivery_status | Trạng thái xử lý bản ghi. |
| source_version | bigint | NOT NULL | Phiên bản đối tượng nguồn dùng khi gửi. |
| payload_json | json | NOT NULL | Dữ liệu gửi ở định dạng JSON. |
| payload_checksum | char(64) | NOT NULL | Checksum dữ liệu gửi. |
| expected_remote_fingerprint | char(64) | NULL được phép | Dấu vân tay phía ngoài dự kiến để phát hiện xung đột. |
| request_key | varchar(100) | UNIQUE ghép uq_redmine_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_checksum | char(64) | NOT NULL | Checksum nội dung yêu cầu để phát hiện dùng lại khóa với dữ liệu khác. |
| reason | varchar(1000) | NOT NULL; CHECK ck_redmine_reason | Lý do thực hiện thao tác. |
| created_by | bigint | NOT NULL; FK ghép fk_redmine_outbox_actor | Người tạo bản ghi; tham chiếu project_memberships.id. |
| dispatch_by | bigint | NOT NULL; FK ghép fk_redmine_outbox_dispatch_actor | Người chịu trách nhiệm phát lệnh gửi; tham chiếu project_memberships.id. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |
| updated_at | datetime(6) | NOT NULL | Thời điểm cập nhật gần nhất. |
| attempt_count | int | NOT NULL; DEFAULT 0; CHECK ck_redmine_attempt_count | Số lần gửi đã thực hiện. |
| max_attempts | int | NOT NULL; DEFAULT 5; CHECK ck_redmine_attempt_count | Giới hạn số lần gửi. |
| next_attempt_at | datetime(6) | NOT NULL | Thời điểm được phép thử gửi tiếp. |
| lease_key | char(36) | NULL được phép | Khóa nhận diện quyền xử lý tạm thời của worker. |
| lease_until | datetime(6) | NULL được phép | Thời điểm hết hạn quyền xử lý tạm thời. |
| reconcile_only | tinyint(1) | NOT NULL; DEFAULT 0; CHECK ck_redmine_reconcile | Chỉ đối soát trạng thái, không gửi lại thao tác. |
| error_code | varchar(64) | NULL được phép | Mã lỗi xử lý. |
| http_status | smallint | NULL được phép | Mã trạng thái HTTP của hệ thống ngoài. |
| lock_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| active_binding | bigint | UNIQUE; NULL được phép; GENERATED STORED AS (case when (`status` in ('QUEUED','RUNNING','RETRY_WAIT','UNCERTAIN','CONFLICT')) then `binding_id` else NULL end) | Liên kết đang có tác vụ chưa kết thúc, dùng ngăn gửi trùng. |

Khóa duy nhất ghép uq_redmine_outbox_scope: (project_id, id).

Khóa duy nhất ghép uq_redmine_request: (project_id, request_key).

Khóa ngoại fk_redmine_outbox_actor: (project_id, created_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_redmine_outbox_binding: (project_id, work_item_id, binding_id) → redmine_bindings(project_id, work_item_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_redmine_outbox_dispatch_actor: (project_id, dispatch_by) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_redmine_attempt_count: ((`attempt_count` >= 0) and (`max_attempts` > 0)).

CHECK ck_redmine_delivery_status: (`status` in ('QUEUED','RUNNING','RETRY_WAIT','UNCERTAIN','DELIVERED','FAILED','CONFLICT','SUPERSEDED')).

CHECK ck_redmine_operation: (`operation` in ('PUBLISH','RECONCILE')).

CHECK ck_redmine_reason: (char_length(trim(`reason`)) > 0).

CHECK ck_redmine_reconcile: (`reconcile_only` in (0,1)).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V10__create_redmine_outbox.sql:30.

### Bảng 3.104. Bảng redmine_delivery_attempts (Lịch sử từng lần gửi sang Redmine)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lịch sử từng lần gửi sang redmine. |
| project_id | bigint | UNIQUE ghép uq_redmine_attempt; NOT NULL; FK ghép fk_redmine_attempt_actor; FK ghép fk_redmine_attempt_job | Dự án sở hữu bản ghi; tham chiếu project_memberships.project_id, redmine_outbox.project_id. |
| outbox_id | bigint | UNIQUE ghép uq_redmine_attempt; NOT NULL; FK ghép fk_redmine_attempt_job | Tác vụ trong hàng đợi Redmine; tham chiếu redmine_outbox.id. |
| attempt_no | int | NOT NULL; CHECK ck_redmine_attempt_no | Số thứ tự lần thực hiện. |
| lease_key | char(36) | UNIQUE ghép uq_redmine_attempt; NOT NULL | Khóa nhận diện quyền xử lý tạm thời của worker. |
| outcome | varchar(24) | NOT NULL | Kết quả của lần gửi. |
| error_code | varchar(64) | NULL được phép | Mã lỗi xử lý. |
| http_status | smallint | NULL được phép | Mã trạng thái HTTP của hệ thống ngoài. |
| actor_membership_id | bigint | NOT NULL; FK ghép fk_redmine_attempt_actor | Thành viên dự án thực hiện thao tác; tham chiếu project_memberships.id. |
| reason | varchar(1000) | NOT NULL | Lý do thực hiện thao tác. |
| occurred_at | datetime(6) | NOT NULL | Thời điểm xảy ra sự kiện. |

Khóa duy nhất ghép uq_redmine_attempt: (project_id, outbox_id, lease_key).

Khóa ngoại fk_redmine_attempt_actor: (project_id, actor_membership_id) → project_memberships(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_redmine_attempt_job: (project_id, outbox_id) → redmine_outbox(project_id, id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_redmine_attempt_no: (`attempt_no` > 0).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V10__create_redmine_outbox.sql:74.

### Bảng 3.105. Bảng ai_generated_drafts (Bản nháp do AI sinh)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi bản nháp do ai sinh. |
| project_id | bigint | UNIQUE ghép uq_ai_draft_request; NOT NULL; FK fk_ai_draft_project | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| created_by | varchar(36) | UNIQUE ghép uq_ai_draft_request; NOT NULL; FK fk_ai_draft_author | Người tạo bản ghi; tham chiếu identity_users.id. |
| purpose | varchar(64) | NOT NULL | Mục đích yêu cầu AI. |
| source_reference | varchar(160) | NOT NULL | Thông tin tham chiếu nguồn. |
| prompt_version | varchar(64) | NOT NULL | Phiên bản mẫu prompt. |
| request_key | varchar(64) | UNIQUE ghép uq_ai_draft_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_hash | char(64) | NOT NULL | Giá trị băm nội dung yêu cầu. |
| state | varchar(16) | NOT NULL; DEFAULT GENERATING; CHECK ck_ai_draft_edit, ck_ai_draft_state | Trạng thái xử lý. |
| model | varchar(100) | NOT NULL | Tên mô hình AI thực tế xử lý. |
| response_id | varchar(100) | NULL được phép; CHECK ck_ai_draft_state | Định danh phản hồi do nhà cung cấp AI trả về. |
| content_json | json | NULL được phép; CHECK ck_ai_draft_state | Nội dung có cấu trúc ở dạng JSON. |
| edited_text | text | NULL được phép; CHECK ck_ai_draft_edit | Nội dung bản nháp sau người dùng chỉnh sửa. |
| lock_version | bigint | NOT NULL; DEFAULT 0; CHECK ck_ai_draft_edit | Phiên bản khóa lạc quan để phát hiện cập nhật đồng thời. |
| failure_code | varchar(64) | NULL được phép; CHECK ck_ai_draft_state | Mã nguyên nhân thất bại. |
| input_tokens | int | NULL được phép; CHECK ck_ai_draft_state | Số token đầu vào được ghi nhận. |
| output_tokens | int | NULL được phép; CHECK ck_ai_draft_state | Số token đầu ra được ghi nhận. |
| created_at | datetime(6) | NOT NULL; CHECK ck_ai_draft_expiry | Thời điểm tạo bản ghi. |
| completed_at | datetime(6) | NULL được phép; CHECK ck_ai_draft_state | Thời điểm hoàn tất xử lý. |
| expires_at | datetime(6) | NOT NULL; CHECK ck_ai_draft_expiry | Thời điểm hết hạn. |
| provider | varchar(20) | NOT NULL; DEFAULT OPENAI_API; CHECK chk_ai_draft_provider | Nhà cung cấp hoặc hệ thống tích hợp. |
| connection_id | varchar(36) | NULL được phép | Định danh cấu hình kết nối AI. |
| connection_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản cấu hình kết nối AI. |
| requested_model | varchar(100) | NULL được phép | Tên mô hình AI được yêu cầu. |

Khóa duy nhất ghép uq_ai_draft_request: (project_id, created_by, request_key).

Khóa ngoại fk_ai_draft_author: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ai_draft_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK chk_ai_draft_provider: (`provider` in ('OPENAI_API','CHATGPT','OLLAMA')).

CHECK ck_ai_draft_edit: ((`lock_version` >= 0) and ((`edited_text` is null) or ((`state` = 'READY') and (char_length(`edited_text`) <= 12000)))).

CHECK ck_ai_draft_expiry: (`expires_at` > `created_at`).

CHECK ck_ai_draft_state: (((`state` = 'GENERATING') and (`content_json` is null) and (`response_id` is null) and (`failure_code` is null) and (`completed_at` is null) and (`input_tokens` is null) and (`output_tokens` is null)) or ((`state` = 'READY') and (`content_json` is not null) and (json_type(`content_json`) = 'OBJECT') and (`response_id` is not null) and (`failure_code` is null) and (`completed_at` is not null) and (`input_tokens` is not null) and (`input_tokens` >= 0) and (`output_tokens` is not null) and (`output_tokens` >= 0)) or ((`state` = 'FAILED') and (`content_json` is null) and (`response_id` is null) and (`failure_code` is not null) and (`completed_at` is not null) and (`input_tokens` is null) and (`output_tokens` is null))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V23__temporary_ai_drafts.sql:2; Backend/src/main/resources/db/migration/V24__ai_provider_provenance.sql:2.

### Bảng 3.106. Bảng ai_chat_threads (Cuộc hội thoại AI riêng tư)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; UNIQUE ghép uq_ai_chat_owner; NOT NULL; AUTO_INCREMENT | Định danh bản ghi cuộc hội thoại ai riêng tư. |
| created_by | varchar(36) | UNIQUE ghép uq_ai_chat_owner; NOT NULL; FK fk_ai_chat_owner | Người tạo bản ghi; tham chiếu identity_users.id. |
| project_id | bigint | NULL được phép; FK fk_ai_chat_project; CHECK ck_ai_chat_scope | Dự án sở hữu bản ghi; tham chiếu projects.id. |
| purpose | varchar(64) | NULL được phép; CHECK ck_ai_chat_scope | Mục đích yêu cầu AI. |
| target_id | bigint | NULL được phép; CHECK ck_ai_chat_scope | Định danh đối tượng trong phạm vi cuộc hội thoại. |
| source_reference | varchar(160) | NULL được phép; CHECK ck_ai_chat_scope | Thông tin tham chiếu nguồn. |
| provider | varchar(20) | NOT NULL; CHECK ck_ai_chat_provider | Nhà cung cấp hoặc hệ thống tích hợp. |
| model | varchar(100) | NOT NULL | Tên mô hình AI thực tế xử lý. |
| created_at | datetime(6) | NOT NULL; CHECK ck_ai_chat_expiry | Thời điểm tạo bản ghi. |
| expires_at | datetime(6) | NOT NULL; CHECK ck_ai_chat_expiry | Thời điểm hết hạn. |

Khóa duy nhất ghép uq_ai_chat_owner: (id, created_by).

Khóa ngoại fk_ai_chat_owner: (created_by) → identity_users(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

Khóa ngoại fk_ai_chat_project: (project_id) → projects(id); ON DELETE NO ACTION, ON UPDATE NO ACTION.

CHECK ck_ai_chat_expiry: (`expires_at` > `created_at`).

CHECK ck_ai_chat_provider: (`provider` in ('OPENAI_API','CHATGPT','OLLAMA')).

CHECK ck_ai_chat_scope: (((`project_id` is null) and (`purpose` is null) and (`target_id` is null) and (`source_reference` is null)) or ((`project_id` is not null) and (`purpose` is not null) and (`purpose` <> 'MY_PROJECTS') and (`source_reference` is not null)) or ((`project_id` is null) and (`purpose` = 'MY_PROJECTS') and (`target_id` is null) and (`source_reference` is not null) and regexp_like(`source_reference`,'^portfolio-v1:[0-9a-f]{64}$','c'))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V25__private_ai_chats.sql:2; Backend/src/main/resources/db/migration/V30__ai_my_projects_scope.sql:2.

### Bảng 3.107. Bảng ai_chat_turns (Lượt trao đổi và phản hồi AI)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | bigint | PK; NOT NULL; AUTO_INCREMENT | Định danh bản ghi lượt trao đổi và phản hồi ai. |
| thread_id | bigint | NOT NULL; FK ghép fk_ai_chat_turn_owner | Cuộc hội thoại AI; tham chiếu ai_chat_threads.id. |
| created_by | varchar(36) | UNIQUE ghép uq_ai_chat_request; NOT NULL; FK ghép fk_ai_chat_turn_owner | Người tạo bản ghi; tham chiếu ai_chat_threads.created_by. |
| request_key | varchar(64) | UNIQUE ghép uq_ai_chat_request; NOT NULL | Khóa chống thực hiện trùng yêu cầu. |
| request_hash | char(64) | NOT NULL | Giá trị băm nội dung yêu cầu. |
| user_text | text | NOT NULL; CHECK ck_ai_chat_text | Nội dung người dùng gửi AI. |
| state | varchar(16) | NOT NULL; DEFAULT GENERATING; CHECK ck_ai_chat_turn_state | Trạng thái xử lý. |
| content_json | json | NULL được phép; CHECK ck_ai_chat_turn_state | Nội dung có cấu trúc ở dạng JSON. |
| sources_json | json | NOT NULL; CHECK ck_ai_chat_sources | Danh sách nguồn dữ liệu cho phản hồi AI dạng JSON. |
| context_truncated | tinyint(1) | NOT NULL | Cờ ngữ cảnh đã bị rút gọn do giới hạn. |
| failure_code | varchar(64) | NULL được phép; CHECK ck_ai_chat_turn_state | Mã nguyên nhân thất bại. |
| provider | varchar(20) | NOT NULL; CHECK ck_ai_chat_turn_provider | Nhà cung cấp hoặc hệ thống tích hợp. |
| requested_model | varchar(100) | NOT NULL | Tên mô hình AI được yêu cầu. |
| model | varchar(100) | NULL được phép; CHECK ck_ai_chat_turn_state | Tên mô hình AI thực tế xử lý. |
| connection_id | varchar(36) | NULL được phép | Định danh cấu hình kết nối AI. |
| connection_version | bigint | NOT NULL; DEFAULT 0 | Phiên bản cấu hình kết nối AI. |
| response_id | varchar(100) | NULL được phép; CHECK ck_ai_chat_turn_state | Định danh phản hồi do nhà cung cấp AI trả về. |
| input_tokens | int | NULL được phép; CHECK ck_ai_chat_turn_state | Số token đầu vào được ghi nhận. |
| output_tokens | int | NULL được phép; CHECK ck_ai_chat_turn_state | Số token đầu ra được ghi nhận. |
| created_at | datetime(6) | NOT NULL; CHECK ck_ai_chat_turn_expiry | Thời điểm tạo bản ghi. |
| completed_at | datetime(6) | NULL được phép; CHECK ck_ai_chat_turn_state | Thời điểm hoàn tất xử lý. |
| expires_at | datetime(6) | NOT NULL; CHECK ck_ai_chat_turn_expiry | Thời điểm hết hạn. |

Khóa duy nhất ghép uq_ai_chat_request: (created_by, request_key).

Khóa ngoại fk_ai_chat_turn_owner: (thread_id, created_by) → ai_chat_threads(id, created_by); ON DELETE CASCADE, ON UPDATE NO ACTION.

CHECK ck_ai_chat_sources: (json_type(`sources_json`) = 'ARRAY').

CHECK ck_ai_chat_text: (char_length(`user_text`) between 1 and 2000).

CHECK ck_ai_chat_turn_expiry: (`expires_at` > `created_at`).

CHECK ck_ai_chat_turn_provider: (`provider` in ('OPENAI_API','CHATGPT','OLLAMA')).

CHECK ck_ai_chat_turn_state: (((`state` = 'GENERATING') and (`content_json` is null) and (`failure_code` is null) and (`completed_at` is null) and (`response_id` is null) and (`model` is null) and (`input_tokens` is null) and (`output_tokens` is null)) or ((`state` = 'FAILED') and (`content_json` is null) and (`failure_code` is not null) and (`completed_at` is not null) and (`response_id` is null) and (`model` is null) and (`input_tokens` is null) and (`output_tokens` is null)) or ((`state` = 'READY') and (`content_json` is not null) and (json_type(`content_json`) = 'OBJECT') and (`failure_code` is null) and (`completed_at` is not null) and (`response_id` is not null) and (`model` is not null) and ((`input_tokens` is null) or (`input_tokens` >= 0)) and ((`output_tokens` is null) or (`output_tokens` >= 0)))).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V25__private_ai_chats.sql:24.

### Bảng 3.108. Bảng ai_chat_admission (Khóa điều phối tiếp nhận yêu cầu AI)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | int | PK; NOT NULL; CHECK ck_ai_chat_admission | Khóa duy nhất có giá trị 1; dùng khóa hàng khi điều phối tiếp nhận yêu cầu AI. |

CHECK ck_ai_chat_admission: (`id` = 1).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V25__private_ai_chats.sql:65.

## Hạ tầng kỹ thuật

### Bảng 3.109. Bảng application_info (Thông tin cài đặt ứng dụng)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | smallint | PK; NOT NULL; CHECK ck_application_singleton | Định danh bản ghi thông tin cài đặt ứng dụng. |
| system_key | varchar(32) | UNIQUE; NOT NULL | Mã nhận diện ứng dụng. |
| display_name | varchar(100) | NOT NULL | Tên hiển thị. |
| installed_at | datetime(6) | NOT NULL; DEFAULT CURRENT_TIMESTAMP(6) | Thời điểm cài đặt ứng dụng. |

CHECK ck_application_singleton: (`id` = 1).

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V1__create_foundation.sql:2.

### Bảng 3.110. Bảng foundation_checks (Bản ghi kiểm tra nền tảng kỹ thuật)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| id | varchar(36) | PK; NOT NULL | Định danh bản ghi bản ghi kiểm tra nền tảng kỹ thuật. |
| message | varchar(160) | NOT NULL | Nội dung thông báo. |
| created_at | datetime(6) | NOT NULL | Thời điểm tạo bản ghi. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V1__create_foundation.sql:16.

### Bảng 3.111. Bảng flyway_schema_history (Lịch sử migration Flyway)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| installed_rank | int | PK; NOT NULL | Thứ tự bản ghi migration trong lịch sử Flyway. |
| version | varchar(50) | NULL được phép | Phiên bản migration. |
| description | varchar(200) | NOT NULL | Mô tả migration đã chạy. |
| type | varchar(20) | NOT NULL | Loại migration Flyway. |
| script | varchar(1000) | NOT NULL | Tên script hoặc lớp migration. |
| checksum | int | NULL được phép | Checksum migration dùng phát hiện thay đổi sau áp dụng. |
| installed_by | varchar(100) | NOT NULL | Tài khoản database thực hiện migration. |
| installed_on | timestamp | NOT NULL; DEFAULT CURRENT_TIMESTAMP | Thời điểm áp dụng migration. |
| execution_time | int | NOT NULL | Thời gian chạy migration tính bằng mili giây. |
| success | tinyint(1) | NOT NULL | Migration có thực hiện thành công hay không. |

Nguồn cấu trúc: metadata MySQL; bảng kỹ thuật do framework quản lý, xem schema-metadata.json.

### Bảng 3.112. Bảng spring_session (Phiên đăng nhập Spring Session)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| PRIMARY_ID | char(36) | PK; NOT NULL | Định danh nội bộ của phiên Spring Session. |
| SESSION_ID | char(36) | UNIQUE; NOT NULL | Mã phiên đăng nhập. |
| CREATION_TIME | bigint | NOT NULL | Thời điểm tạo phiên, mili giây Unix. |
| LAST_ACCESS_TIME | bigint | NOT NULL | Thời điểm truy cập gần nhất, mili giây Unix. |
| MAX_INACTIVE_INTERVAL | int | NOT NULL | Thời gian không hoạt động tối đa, tính bằng giây. |
| EXPIRY_TIME | bigint | NOT NULL | Thời điểm hết hạn phiên, mili giây Unix. |
| PRINCIPAL_NAME | varchar(100) | NULL được phép | Tên định danh principal được Spring Session lưu. |

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:43.

### Bảng 3.113. Bảng spring_session_attributes (Thuộc tính phiên đăng nhập)

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| SESSION_PRIMARY_ID | char(36) | PK ghép (SESSION_PRIMARY_ID, ATTRIBUTE_NAME); NOT NULL; FK SPRING_SESSION_ATTRIBUTES_FK | Định danh nội bộ phiên sở hữu thuộc tính; tham chiếu spring_session.PRIMARY_ID. |
| ATTRIBUTE_NAME | varchar(200) | PK ghép (SESSION_PRIMARY_ID, ATTRIBUTE_NAME); NOT NULL | Tên thuộc tính phiên. |
| ATTRIBUTE_BYTES | blob | NOT NULL | Giá trị thuộc tính phiên đã tuần tự hóa. |

Khóa chính ghép PRIMARY: (SESSION_PRIMARY_ID, ATTRIBUTE_NAME).

Khóa ngoại SPRING_SESSION_ATTRIBUTES_FK: (SESSION_PRIMARY_ID) → spring_session(PRIMARY_ID); ON DELETE CASCADE, ON UPDATE NO ACTION.

Nguồn cấu trúc: Backend/src/main/resources/db/migration/V2__create_identity.sql:56.

# Phụ lục: view ticket_workflow_metrics

Đây là view tính toán trạng thái từ Ticket, không có PK/FK độc lập và không lưu bản sao dữ liệu như một bảng. Vì vậy view không được vẽ như bảng thứ 105 trong DSD.

| Tên trường | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| project_id | bigint | Cột suy ra từ truy vấn view | Dự án sở hữu bản ghi. |
| work_item_id | bigint | Cột suy ra từ truy vấn view | Ticket liên quan. |
| finalized | int | Cột suy ra từ truy vấn view | Ticket đã kết thúc theo phép tính của view. |
| awaiting_verification | int | Cột suy ra từ truy vấn view | Ticket đang chờ xác minh theo phép tính của view. |
| legacy_workflow | int | Cột suy ra từ truy vấn view | Ticket sử dụng quy trình nền cũ. |
| fixed | int | Cột suy ra từ truy vấn view | Ticket đã kết thúc theo kết quả đã sửa lỗi. |

Định nghĩa chính xác của view được lưu trong schema-metadata.json, mục views; migration V39 là nguồn tạo view. Không suy đoán quan hệ khóa ngoại từ các cột của view.

# Căn cứ và giới hạn kiểm chứng

Nguồn chính là metadata schema local đã chạy đến V47 và các migration được liệt kê dưới từng bảng. Chỉ đọc metadata và lịch sử Flyway; không xuất hàng dữ liệu nghiệp vụ hoặc mật khẩu. Các mô tả giải thích vai trò trường theo cấu trúc và cách đặt tên trong implementation; danh sách giá trị hợp lệ phải đọc CHECK/FK tương ứng, không suy diễn từ dữ liệu mẫu.

DBML dùng cú pháp công bố tại https://dbml.dbdiagram.io/docs/ và được kiểm tra bằng @dbml/core. Không dùng file DBML sinh ngược migration thay cho lịch sử Flyway. Chưa xác nhận bố cục tự động trên tài khoản dbdiagram.io của người dùng; cần sắp xếp/thu gọn nhóm khi xuất ảnh toàn bộ 104 bảng.
