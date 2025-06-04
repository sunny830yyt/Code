-- 1. 单表查询：根据用户ID查询用户信息
DELIMITER //
CREATE PROCEDURE sp_get_user_by_id(IN user_id BIGINT)
BEGIN
    SELECT id, username, nickname, email, phone, status, 
           followers_count, following_count
    FROM user 
    WHERE id = user_id AND is_deleted = 0;
END //
DELIMITER ;

-- 2. 数据插入：添加新用户
DROP PROCEDURE IF EXISTS sp_insert_user //
DELIMITER //
CREATE PROCEDURE sp_insert_user(
    IN p_username VARCHAR(64),
    IN p_password CHAR(60),
    IN p_nickname VARCHAR(64),
    IN p_email VARCHAR(100),
    IN p_phone CHAR(11)
)
BEGIN
    INSERT INTO user (username, password, nickname, email, phone)
    VALUES (p_username, p_password, p_nickname, p_email, 
            CASE WHEN p_phone IS NULL THEN NULL ELSE p_phone END);
    
    -- 返回新插入的用户ID
    SELECT LAST_INSERT_ID() as new_user_id;
END //
DELIMITER ;

-- 3. 数据删除：删除用户（软删除）
DELIMITER //
CREATE PROCEDURE sp_delete_user(IN user_id BIGINT)
BEGIN
    UPDATE user 
    SET is_deleted = 1,
        update_time = NOW()
    WHERE id = user_id;
END //
DELIMITER ;

-- 4. 数据修改：更新用户状态
DELIMITER //
CREATE PROCEDURE sp_update_user_status(
    IN user_id BIGINT,
    IN new_status TINYINT
)
BEGIN
    UPDATE user 
    SET status = new_status,
        update_time = NOW()
    WHERE id = user_id AND is_deleted = 0;
END //
DELIMITER ; 