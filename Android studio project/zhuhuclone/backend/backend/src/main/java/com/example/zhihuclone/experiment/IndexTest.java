package com.example.zhihuclone.experiment;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

@Component
public class IndexTest {

    private final JdbcTemplate jdbcTemplate;
    private static final String LOG_FILE = "index_test_results.log";
    private static final String TEST_USERNAME = "test_user_5000"; // 固定测试用户名

    public IndexTest(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 删除原有的唯一索引
     */
    public void dropUniqueIndex() {
        jdbcTemplate.execute("DROP INDEX idx_username ON user");
    }

    /**
     * 创建普通索引
     */
    public void createIndex() {
        jdbcTemplate.execute("CREATE INDEX idx_username_test ON user(username)");
    }

    /**
     * 删除普通索引
     */
    public void dropIndex() {
        jdbcTemplate.execute("DROP INDEX idx_username_test ON user");
    }

    /**
     * 恢复唯一索引
     */
    public void restoreUniqueIndex() {
        jdbcTemplate.execute("CREATE UNIQUE INDEX idx_username ON user(username)");
    }

    /**
     * 插入测试数据
     */
    public void insertTestData(int count) {
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            jdbcTemplate.update(
                    "INSERT INTO user (username, password, nickname, email, phone) " +
                            "VALUES (?, ?, ?, ?, ?)",
                    "test_user_" + i,
                    "$2a$10$X8/RzWVuYDgMyw3d4OqLK.LXy8zJ9.S7T1fZCGenn7aQG0bz3h.lG",
                    "Test User " + i,
                    "test" + i + "@example.com",
                    generateUniquePhone(i));
        }

        long endTime = System.currentTimeMillis();
        writeResult("INSERT", count, endTime - startTime, "数据准备");
    }

    /**
     * 执行用户名查询测试
     */
    public void usernameQueryTest(int queryCount, String indexType) {
        long startTime = System.currentTimeMillis();
        int successCount = 0;

        for (int i = 0; i < queryCount; i++) {
            List<Map<String, Object>> results = jdbcTemplate.queryForList(
                    "SELECT * FROM user WHERE username = ? AND is_deleted = 0",
                    TEST_USERNAME);
            if (!results.isEmpty()) {
                successCount++;
            }
        }

        long queryTime = System.currentTimeMillis() - startTime;
        writeResult("USERNAME_QUERY", successCount, queryTime, indexType);

        // 输出单次查询的平均时间
        double avgTime = (double) queryTime / queryCount;
        System.out.printf("%s查询 - 总查询次数: %d, 成功次数: %d, 总耗时: %dms, 平均每次查询: %.2fms%n",
                indexType, queryCount, successCount, queryTime, avgTime);
    }

    /**
     * 生成唯一的手机号
     */
    private String generateUniquePhone(int index) {
        return String.format("1%09d", index);
    }

    /**
     * 记录测试结果
     */
    private void writeResult(String operation, int count, long timeMs, String indexType) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.printf("%s,%d,%d,%s%n", operation, count, timeMs, indexType);
        } catch (Exception e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }

    /**
     * 运行完整测试
     */
    public void runFullTest() {
        // 测试数据量
        int dataSize = 10000; // 插入10000条数据
        int queryCount = 1000; // 执行1000次查询

        // 清空日志文件
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE))) {
            writer.println("operation,count,time_ms,index_type");
        } catch (Exception e) {
            System.err.println("Error clearing log file: " + e.getMessage());
        }

        // 删除原有的唯一索引
        System.out.println("删除原有的唯一索引...");
        dropUniqueIndex();

        // 清空表
        jdbcTemplate.execute("TRUNCATE TABLE user");

        // 插入测试数据
        System.out.println("\n开始插入测试数据...");
        insertTestData(dataSize);

        // 无索引测试
        System.out.println("\n开始无索引查询测试...");
        System.out.println("测试用户名: " + TEST_USERNAME);
        usernameQueryTest(queryCount, "无索引");

        // 创建普通索引
        System.out.println("\n创建普通索引...");
        createIndex();

        // 有索引测试
        System.out.println("\n开始有索引查询测试...");
        System.out.println("测试用户名: " + TEST_USERNAME);
        usernameQueryTest(queryCount, "有索引");

        // 删除普通索引
        System.out.println("\n删除普通索引...");
        dropIndex();

        // 恢复唯一索引
        System.out.println("\n恢复唯一索引...");
        restoreUniqueIndex();

        System.out.println("\n测试完成，结果已保存到 " + LOG_FILE);
    }
}