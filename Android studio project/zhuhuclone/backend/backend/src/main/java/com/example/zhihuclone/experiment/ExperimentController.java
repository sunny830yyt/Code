package com.example.zhihuclone.experiment;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/experiment")
@RequiredArgsConstructor
public class ExperimentController {

    private final StoredProcedureTest storedProcedureTest;
    private final IndexTest indexTest;

    /**
     * 1. 查询用户信息
     */
    @GetMapping("/stored-procedure/user/{userId}")
    public Map<String, Object> testGetUser(@PathVariable Long userId) {
        return storedProcedureTest.getUserById(userId);
    }

    /**
     * 2. 插入新用户
     */
    @PostMapping("/stored-procedure/user")
    public Long testInsertUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String nickname,
            @RequestParam String email,
            @RequestParam(required = false) String phone) {
        return storedProcedureTest.insertUser(username, password, nickname, email, phone);
    }

    /**
     * 3. 删除用户
     */
    @DeleteMapping("/stored-procedure/user/{userId}")
    public void testDeleteUser(@PathVariable Long userId) {
        storedProcedureTest.deleteUser(userId);
    }

    /**
     * 4. 更新用户状态
     */
    @PutMapping("/stored-procedure/user/{userId}/status")
    public void testUpdateUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer newStatus) {
        storedProcedureTest.updateUserStatus(userId, newStatus);
    }

    /**
     * 查看用户操作日志
     */
    @GetMapping("/stored-procedure/user/logs")
    public List<Map<String, Object>> testGetUserLogs() {
        return storedProcedureTest.getUserOperationLogs();
    }

    /**
     * 运行索引测试
     */
    @PostMapping("/index-test/run")
    public void runIndexTest() {
        indexTest.runFullTest();
    }
}