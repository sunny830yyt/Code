-- 创建用户操作日志表
DELIMITER //
CREATE TABLE IF NOT EXISTS user_operation_log (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    operation_type ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    operation_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    operation_details TEXT,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. 插入触发器：记录新用户创建
CREATE TRIGGER tr_user_after_insert
AFTER INSERT ON user
FOR EACH ROW
BEGIN
    INSERT INTO user_operation_log (user_id, operation_type, operation_details)
    VALUES (NEW.id, 'INSERT', CONCAT('Created new user: ', NEW.username));
END //

-- 2. 更新触发器：记录用户状态变更
CREATE TRIGGER tr_user_after_update
AFTER UPDATE ON user
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO user_operation_log (user_id, operation_type, operation_details)
        VALUES (NEW.id, 'UPDATE', 
            CONCAT('Status changed from ', OLD.status, ' to ', NEW.status));
    END IF;
END //

-- 3. 删除触发器：记录用户删除
CREATE TRIGGER tr_user_after_delete
AFTER UPDATE ON user
FOR EACH ROW
BEGIN
    IF NEW.is_deleted = 1 AND OLD.is_deleted = 0 THEN
        INSERT INTO user_operation_log (user_id, operation_type, operation_details)
        VALUES (NEW.id, 'DELETE', CONCAT('User deleted: ', NEW.username));
    END IF;
END //
DELIMITER ; 