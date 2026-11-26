-- Demo data for lectures and testing. All values are fictional.
USE banking_management_system;

-- Demo administrator: username = admin, password = Admin@123
-- The value below is a PBKDF2-HMAC-SHA256 hash produced by PasswordHasher (fixed demo salt).
INSERT IGNORE INTO admins (admin_id, username, full_name)
VALUES (1, 'admin', 'OLY Bank Administrator');

INSERT IGNORE INTO admin_credentials (admin_id, password_hash)
VALUES (1, '$PBKDF2-HMAC-SHA256$120000$T0xZQkFOS0RFTU8xMjM0$QoyoImQvv+1pibJn+s0ID7qQsEA8swK3dRv/J+qgQ7Q=');
