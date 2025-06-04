package com.example.zhihuclone.service.impl;

import com.example.zhihuclone.exception.BusinessException;
import com.example.zhihuclone.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            throw new BusinessException("Redis设置值失败", e);
        }
    }

    @Override
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            throw new BusinessException("Redis获取值失败", e);
        }
    }

    @Override
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            throw new BusinessException("Redis删除键失败", e);
        }
    }

    @Override
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            throw new BusinessException("Redis判断键是否存在失败", e);
        }
    }

    @Override
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            return redisTemplate.expire(key, timeout, unit);
        } catch (Exception e) {
            throw new BusinessException("Redis设置过期时间失败", e);
        }
    }

    @Override
    public Long sAdd(String key, String... values) {
        try {
            return redisTemplate.opsForSet().add(key, (Object[]) values);
        } catch (Exception e) {
            throw new BusinessException("Redis添加集合元素失败", e);
        }
    }

    @Override
    public Boolean sIsMember(String key, String value) {
        try {
            return redisTemplate.opsForSet().isMember(key, value);
        } catch (Exception e) {
            throw new BusinessException("Redis判断集合是否包含元素失败", e);
        }
    }

    @Override
    public List<Boolean> sMIsMember(List<String> keys, String value) {
        try {
            return keys.stream()
                    .map(key -> {
                        try {
                            return redisTemplate.opsForSet().isMember(key, value);
                        } catch (Exception e) {
                            throw new BusinessException("Redis判断集合是否包含元素失败", e);
                        }
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new BusinessException("Redis批量判断集合是否包含元素失败", e);
        }
    }

    @Override
    public Long sRemove(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            throw new BusinessException("Redis移除集合元素失败", e);
        }
    }
}
