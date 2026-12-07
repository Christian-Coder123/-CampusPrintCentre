CREATE DATABASE IF NOT EXISTS campus_print_centre CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_print_centre;

CREATE TABLE users (
  user_id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(150) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('staff_requester','print_operator') NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE print_requests (
  request_id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  requester_id INT UNSIGNED NOT NULL,
  document_title VARCHAR(150) NOT NULL,
  page_count INT NOT NULL,
  copies INT NOT NULL,
  print_mode ENUM('black_white','colour') NOT NULL,
  file_path VARCHAR(255) NOT NULL,
  status ENUM('pending','in_progress','ready') NOT NULL DEFAULT 'pending',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL DEFAULT NULL,
  CONSTRAINT chk_page_count CHECK (page_count >= 1),
  CONSTRAINT chk_copies CHECK (copies >= 1),
  CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE auth_tokens (
  token_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id INT UNSIGNED NOT NULL,
  token_hash CHAR(64) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at DATETIME NOT NULL,
  CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO users(full_name,username,password_hash,role) VALUES
('Print Operator','operator1','$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','print_operator'),
('Staff Requester','requester1','$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','staff_requester');
