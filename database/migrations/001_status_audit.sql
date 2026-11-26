-- Migration for databases created before the admin status-audit feature.
USE banking_management_system;

CREATE TABLE IF NOT EXISTS account_status_changes (
    change_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id  BIGINT NOT NULL,
    admin_id    BIGINT NOT NULL,
    old_status  VARCHAR(20) NOT NULL,
    new_status  VARCHAR(20) NOT NULL,
    changed_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_status_change_account FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_status_change_admin FOREIGN KEY (admin_id) REFERENCES admins (admin_id)
);
