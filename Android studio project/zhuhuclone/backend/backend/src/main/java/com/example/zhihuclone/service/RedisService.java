package com.example.zhihuclone.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Redis操作服务
 */
public interface RedisService {
    /**
     * 存储键值对
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 获取键值对
     */
    Object get(String key);

    /**
     * 删除键
     */
    Boolean delete(String key);

    /**
     * 判断键是否存在
     */
    Boolean hasKey(String key);

    /**
     * 设置过期时间
     */
    Boolean expire(String key, long timeout, TimeUnit unit);

    /**
     * 向集合中添加元素
     */
    Long sAdd(String key, String... values);

    /**
     * 判断元素是否在集合中
     */
    Boolean sIsMember(String key, String value);

    /**
     * 批量判断元素是否在集合中
     */
    List<Boolean> sMIsMember(List<String> keys, String value);

    /**
     * 从集合中移除元素
     */
    Long sRemove(String key, Object... values);
}
