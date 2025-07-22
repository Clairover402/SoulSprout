package com.future;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
class SoulSproutApplicationTests {

    //使用该类需要redis依赖
    @Autowired
    private StringRedisTemplate redisTemplate;
    //SpringMvc默认Json处理工具
    private static final ObjectMapper mapper =new ObjectMapper();
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void contextLoads() {
    }
    @Test
    void testSaveUserToRedis() throws JsonProcessingException {
        User user = new User(1L, "admin", "admin", "123456", "admin@163.com", "张三", "123456789012345678", "12345678901", "https://avatars.githubusercontent.com/u/10251080?s=200&v=4", 1, null, null, null);
        //手动序列化
           String json= mapper.writeValueAsString( user);
           //写入redis
        redisTemplate.opsForValue().set("user:2",json);

        //获取数据
        String jsonUser = stringRedisTemplate.opsForValue().get("user:1");
        //手动反序列化
        User user1 = mapper.readValue(jsonUser, User.class);
        System.out.println(user1);
    }
}
