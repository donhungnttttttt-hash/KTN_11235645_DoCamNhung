-- Persist the feature-level selection independently of per-case execution context.
ALTER TABLE testing_features
 ADD COLUMN selected_environment_id BIGINT NULL,
 ADD COLUMN selected_test_version_id BIGINT NULL,
 ADD CONSTRAINT fk_feature_selected_environment FOREIGN KEY(project_id,id,selected_environment_id)
 REFERENCES feature_test_environments(project_id,feature_id,id),
 ADD CONSTRAINT fk_feature_selected_version FOREIGN KEY(project_id,id,selected_test_version_id)
 REFERENCES feature_test_versions(project_id,feature_id,id);
