package com.xhzb.redis;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@SpringBootTest
public class RedisTest1 {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Test
    void testString()
    {
        // set key value    设置指定 key 的值（返回值为 void）
        redisTemplate.opsForValue().set("name", "张三");
        log.info("设置 name = {}", "张三");

        // get key  获取指定 key 的值
        String name = redisTemplate.opsForValue().get("name");
        log.info("name = {}", name);

        // mset key value [key value ...]   同时设置一个或多个 key-value 对（返回值为 void）
        redisTemplate.opsForValue().multiSet(Map.of("age", "18", "gender", "男", "address", "北京"));
        log.info("批量设置 age、gender、address 完成");

        // mget key1 key2 ...   获取所有(一个或多个)给定 key 的值
        List<String> values = redisTemplate.opsForValue().multiGet(List.of("name", "age", "gender", "address"));
        log.info("values = {}", values);

        // setnx key value  只有在 key 不存在时设置 key 的值
        Boolean aBoolean = redisTemplate.opsForValue().setIfAbsent("name", "李四");
        log.info("setnx name 结果: {}", aBoolean);

        // incr key 将 key 中储存的数字值增一
        redisTemplate.opsForValue().increment("age");
        redisTemplate.opsForValue().increment("age");
        redisTemplate.opsForValue().increment("age");
        redisTemplate.opsForValue().increment("age");
        log.info("age = {}", redisTemplate.opsForValue().get("age"));
        // decr key 将 key 中储存的数字值减一
        redisTemplate.opsForValue().decrement("age");
        redisTemplate.opsForValue().decrement("age");
        redisTemplate.opsForValue().decrement("age");
        redisTemplate.opsForValue().decrement("age");
        log.info("age = {}", redisTemplate.opsForValue().get("age"));

        // incrby key increment 将 key 所储存的值加上给定的增量值（increment）
        redisTemplate.opsForValue().increment("age", 10);
        redisTemplate.opsForValue().increment("age", 10);
        redisTemplate.opsForValue().increment("age", 10);
        redisTemplate.opsForValue().increment("age", 10);
        log.info("age = {}", redisTemplate.opsForValue().get("age"));

        // decrby key decrement key 所储存的值减去给定的减量值（decrement）
        redisTemplate.opsForValue().decrement("age", 10);
        redisTemplate.opsForValue().decrement("age", 10);
        redisTemplate.opsForValue().decrement("age", 10);
        redisTemplate.opsForValue().decrement("age", 10);
        log.info("age = {}", redisTemplate.opsForValue().get("age"));

        // setex key seconds value  将值 value 关联到 key ，并将 key 的过期时间设为 seconds (以秒为单位)
        redisTemplate.opsForValue().set("age", "50", 60, TimeUnit.SECONDS);

    }

    @Test
    void testHash() {
        // hset key field value 将哈希表 key 中的字段 field 的值设为 value（返回值为 void）
        redisTemplate.opsForHash().put("person:001", "name", "张三");
        log.info("设置 person:001 的 name = {}", "张三");

        // hget key field   获取存储在哈希表中指定字段的值
        String name = (String) redisTemplate.opsForHash().get("person:001", "name");
        log.info("name = {}", name);

        // hmset key field1 value1 [field2 value2 ]     同时将多个 field-value (域-值)对设置到哈希表 key 中（返回值为 void）
        redisTemplate.opsForHash().putAll("person:001", Map.of("age", "20", "sex", "男"));
        log.info("批量设置 person:001 的 age、sex 完成");

        // hmget key field1 [field2]    获取所有给定字段的值
        List<Object> objects = redisTemplate.opsForHash().multiGet("person:001", List.of("age", "sex"));
        log.info("objects = {}", objects);

        // hdel key field2 [field2]     删除一个或多个哈希表字段
        Long deleteCount = redisTemplate.opsForHash().delete("person:001", "sex");
        log.info("deleteCount = {}", deleteCount);

        objects = redisTemplate.opsForHash().multiGet("person:001", List.of("age", "sex"));
        log.info("objects = {}", objects);

        // hkeys key    获取所有哈希表中的字段
        Set<Object> keys = redisTemplate.opsForHash().keys("person:001");
        log.info("keys = {}", keys);

        // hvals key    获取哈希表中所有值
        List<Object> vals = redisTemplate.opsForHash().values("person:001");
        log.info("vals = {}", vals);

        // hgetall key  获取在哈希表中指定 key 的所有字段和值
        Map<Object, Object> entries = redisTemplate.opsForHash().entries("person:001");
        log.info("entries = {}", entries);
    }

    @Test
    void testList()
    {
        // LPUSH KEY_NAME VALUE1.. VALUEN   将一个或多个值插入到列表头部
        redisTemplate.opsForList().leftPush("message_list", "m1");
        log.info("入队成功, m1");
        redisTemplate.opsForList().leftPushAll("message_list", "m2", "m3", "m4");
        log.info("入队成功, m2-m4");
        redisTemplate.opsForList().leftPushAll("message_list", List.of("m5", "m6", "m7"));
        log.info("入队成功, m5-m7");

        // LRANGE KEY_NAME START END    返回列表中指定区间内的元素，区间以偏移量 START 和 END 指定。 其中 0 表示列表的第一个元素， 1 表示列表的第二个元素，以此类推。
        List<String> messageList = redisTemplate.opsForList().range("message_list", 0, -1);
        log.info("messageList = {}", messageList);

        // RPOP KEY_NAME    Redis Rpop 命令用于移除并返回列表的最后一个元素
        String rightedPop = redisTemplate.opsForList().rightPop("message_list");
        log.info("出队成功, rightedPop = {}", rightedPop);

    }

    @Test
    void testSet() {
        // sadd key member1 [member2]   向集合添加一个或多个成员
        redisTemplate.opsForSet().add("names:set1", "张三");
        redisTemplate.opsForSet().add("names:set1", "李四");
        redisTemplate.opsForSet().add("names:set1", "王五");
        redisTemplate.opsForSet().add("names:set1", "赵六");
        redisTemplate.opsForSet().add("names:set1", "郭靖");
        redisTemplate.opsForSet().add("names:set1", "黄蓉");
        redisTemplate.opsForSet().add("names:set1", "黄蓉");

        // scard key    获取集合的成员数
        Long size = redisTemplate.opsForSet().size("names:set1");
        log.info("size = {}", size);

        // smembers key     返回集合中的所有成员
        Set<String> members = redisTemplate.opsForSet().members("names:set1");
        log.info("members = {}", members);

        // spop key     移除并返回集合中的一个随机元素
        String popped = redisTemplate.opsForSet().pop("names:set1");
        log.info("popped = {}", popped);

        // 再放回去
        redisTemplate.opsForSet().add("names:set1", popped);

        // sinter key1 [key2]   返回给定所有集合的交集
        redisTemplate.opsForSet().add("names:set2", "郭靖", "黄蓉", "洪七公", "金轮法王", "欧阳锋");
        Set<String> intersect = redisTemplate.opsForSet().intersect("names:set1", "names:set2");
        log.info("intersect = {}", intersect);

        // sunion key1 [key2]   返回所有给定集合的并集
        Set<String> union = redisTemplate.opsForSet().union("names:set1", "names:set2");
        log.info("union = {}", union);

        // sdiff key1 [key2]    返回给定所有集合的差集
        Set<String> difference1 = redisTemplate.opsForSet().difference("names:set1", "names:set2");
        log.info("difference1 = {}", difference1);
        Set<String> difference2 = redisTemplate.opsForSet().difference("names:set2", "names:set1");
        log.info("difference2 = {}", difference2);

        // srem key member1 [member2]   移除集合中一个或多个成员
        Long removed = redisTemplate.opsForSet().remove("names:set1", "郭靖", "黄蓉");
        log.info("removed = {}", removed);
        log.info("names:set1 = {}", redisTemplate.opsForSet().members("names:set1"));

    }

    @Test
    void testZset() {
        // zadd key score1 member1 [score2 member2] 向有序集合添加一个或多个成员，或者更新已存在成员的分数
        redisTemplate.opsForZSet().add("exam_scores", "张三", 80);
        redisTemplate.opsForZSet().add("exam_scores",   Set.of(
                new DefaultTypedTuple<String>("李四", 90d),
                new DefaultTypedTuple<String>("王五", 99.5),
                new DefaultTypedTuple<String>("赵六", 74.5),
                new DefaultTypedTuple<String>("田七", 88.5),
                new DefaultTypedTuple<String>("任八", 64d),
                new DefaultTypedTuple<String>("小九", 68.5),
                new DefaultTypedTuple<String>("老十", 100d)
        ));

        Set<String> exam_scores = redisTemplate.opsForZSet().range("exam_scores", 0, -1);
        log.info("exam_scores = {}", exam_scores);


        // zrange key start stop [withscores]   通过索引区间返回有序集合成指定区间内的成员，分数从低到高
        Set<String> ranged1 = redisTemplate.opsForZSet().range("exam_scores", 0, -1);
        log.info("ranged1 = {}", ranged1);
        Set<String> ranged2 = redisTemplate.opsForZSet().reverseRange("exam_scores", 0, -1);
        log.info("ranged2 = {}", ranged2);
        // zrevrange key start stop [withscores]    返回有序集中指定区间内的成员，通过索引，分数从高到低
        Set<ZSetOperations.TypedTuple<String>> ranged3 = redisTemplate.opsForZSet().rangeWithScores("exam_scores", 0, -1);
        log.info("ranged3 = {}", ranged3);
        Set<ZSetOperations.TypedTuple<String>> ranged4 = redisTemplate.opsForZSet().reverseRangeWithScores("exam_scores", 0, -1);
        log.info("ranged4 = {}", ranged4);



        // zrangebyscore key min max [withscores] [limit]   通过分数返回有序集合指定区间内的成员
        Set<String> ranged5 = redisTemplate.opsForZSet().rangeByScore("exam_scores", 60, 80);
        log.info("ranged5 = {}", ranged5);
        Set<String> ranged6 = redisTemplate.opsForZSet().reverseRangeByScore("exam_scores", 60, 80);
        log.info("ranged6 = {}", ranged6);

        // zrevrangebyscore key max min [withscores]    返回有序集中指定分数区间内的成员，分数从高到低排序
        Set<ZSetOperations.TypedTuple<String>> ranged7 = redisTemplate.opsForZSet().rangeByScoreWithScores("exam_scores", 60, 80);
        log.info("ranged7 = {}", ranged7);
        Set<ZSetOperations.TypedTuple<String>> ranged8 = redisTemplate.opsForZSet().rangeByScoreWithScores("exam_scores", 60, 80);
        log.info("ranged8 = {}", ranged8);


        // zincrby key increment member 有序集合中对指定成员的分数加上增量 increment
        redisTemplate.opsForZSet().incrementScore("exam_scores", "张三", 5);
        redisTemplate.opsForZSet().incrementScore("exam_scores", "李四", 10);

        log.info("张三, 李四 加分后: {}", redisTemplate.opsForZSet().range("exam_scores", 0, -1));

        // zrem key member [member ...] 移除有序集合中的一个或多个成员
        redisTemplate.opsForZSet().remove("exam_scores", "张三", "李四");
        log.info("集合中移除 张三,李四 后: {}", redisTemplate.opsForZSet().range("exam_scores", 0, -1));


        // zcard key    获取有序集合的成员数
        Long size = redisTemplate.opsForZSet().size("exam_scores");
        log.info("集合大小: {}", size);

    }

    @Test
    void testCommon() {
        // keys pattern 查找所有符合给定模式( pattern)的 key
        Set<String> keys = redisTemplate.keys("*");
        log.info("keys * : {}", keys);
        redisTemplate.keys("*name*");
        log.info("keys *name* : {}", keys);

        // exists key 检查给定 key 是否存在
        Boolean hasKey1 = redisTemplate.hasKey("name");
        log.info("exists name: {}", hasKey1);
        Boolean hasKey2 = redisTemplate.hasKey("names:set1");
        log.info("exists names:set1 : {}", hasKey2);

        // type key 返回 key 所储存的值的类型
        redisTemplate.type("names:set1");
        redisTemplate.type("message_list");

        // del key 该命令用于在 key 存在时删除 key
        redisTemplate.opsForList().range("message_list",0,-1);
        redisTemplate.delete("message_list");
        redisTemplate.opsForList().range("message_list",0,-1);

        // ttl key 返回该key的剩余过期时间
        // EXPIRE key seconds 为Key设置过期时间
        redisTemplate.getExpire("names:set1", TimeUnit.SECONDS);
        redisTemplate.expire("names:set1", 10, TimeUnit.SECONDS);
        redisTemplate.getExpire("names:set1", TimeUnit.SECONDS);
    }


}