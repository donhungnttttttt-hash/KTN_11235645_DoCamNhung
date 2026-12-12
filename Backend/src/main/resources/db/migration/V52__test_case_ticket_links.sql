-- Keep each Ticket's original source; additional testcase associations are additive.
CREATE TABLE test_case_ticket_associations (
 project_id BIGINT NOT NULL,
 feature_id BIGINT NOT NULL,
 document_id BIGINT NOT NULL,
 row_id BIGINT NOT NULL,
 work_item_id BIGINT NOT NULL,
 created_by VARCHAR(36) NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(project_id,row_id,work_item_id),
 FOREIGN KEY(project_id,feature_id,document_id) REFERENCES import_batches(project_id,feature_id,id),
 FOREIGN KEY(project_id,document_id,row_id) REFERENCES import_rows(project_id,batch_id,id),
 FOREIGN KEY(project_id,work_item_id) REFERENCES work_item_feature_context(project_id,work_item_id),
 FOREIGN KEY(created_by) REFERENCES identity_users(id)
);

CREATE VIEW test_case_ticket_links AS
 SELECT project_id,feature_id,document_id,row_id,work_item_id FROM work_item_feature_context WHERE row_id IS NOT NULL
 UNION
 SELECT project_id,feature_id,document_id,row_id,work_item_id FROM test_case_ticket_associations;
