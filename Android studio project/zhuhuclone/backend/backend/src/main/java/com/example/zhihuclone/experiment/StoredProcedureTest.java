package com.example.zhihuclone.experiment;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class StoredProcedureTest {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 1. 查询用户信息
     */
    public Map<String, Object> getUserById(Long userId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "CALL sp_get_user_by_id(?)",
                userId);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * 2. 插入新用户
     */
    public Long insertUser(String username, String password, String nickname, String email, String phone) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "CALL sp_insert_user(?, ?, ?, ?, ?)",
                username, password, nickname, email, phone);
        return ((Number) results.get(0).get("new_user_id")).longValue();
    }

    /**
     * 3. 删除用户
     */
    public void deleteUser(Long userId) {
        jdbcTemplate.update(
                "CALL sp_delete_user(?)",
                userId);
    }

    /**
     * 4. 更新用户状态
     */
    public void updateUserStatus(Long userId, Integer newStatus) {
        jdbcTemplate.update(
                "CALL sp_update_user_status(?, ?)",
                userId,
                newStatus);
    }

    /**
     * 查看用户操作日志
     */
    public List<Map<String, Object>> getUserOperationLogs() {
        return jdbcTemplate.queryForList(
                "SELECT * FROM user_operation_log ORDER BY operation_time DESC");
    }
}