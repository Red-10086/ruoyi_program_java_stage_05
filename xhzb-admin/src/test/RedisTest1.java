package com.xhzb.redis;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.Set;

/**
 * RedisTemplate单元测试类
 *
 * @Author mr.wu
 * @Date 2026-8-9 14:42
 */
@SpringBootTest
public class RedisTest1
{

    private RedisTemplate<String, String> redisTemplate;

    @Test
    public void operateString()
    {
        redisTemplate.opsForValue();
    }


}