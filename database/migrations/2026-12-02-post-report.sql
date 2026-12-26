-- Run once on an existing database (new installs get this table from schema.sql):
--   mysql -u root -p intl_hub < database/migrations/2026-12-02-post-report.sql
-- status: OPEN (waiting for an admin), ACTIONED (post removed), DISMISSED (admin found no problem)
CREATE TABLE IF NOT EXISTS post_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  post_id BIGINT NOT NULL,
  reporter_id BIGINT NOT NULL,
  reason VARCHAR(255) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_report_once (post_id, reporter_id),
  FOREIGN KEY (post_id) REFERENCES post(id) ON DELETE CASCADE,
  FOREIGN KEY (reporter_id) REFERENCES user(id) ON DELETE CASCADE
);
