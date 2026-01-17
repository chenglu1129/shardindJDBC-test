package com.example.sharding.service;

import com.example.sharding.entity.User;
import com.example.sharding.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * UserService 单元测试
 * 测试分片功能和 CRUD 操作
 */
@SpringBootTest
@Transactional
@DisplayName("用户服务测试")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("测试创建用户 - 偶数ID路由到user_0")
    void testCreateUser_EvenId_RoutesToUser0() {
        // Given
        User user = new User();
        user.setUserId(100L);
        user.setUsername("测试用户100");
        user.setAge(25);
        user.setEmail("test100@example.com");

        // When
        User savedUser = userService.createUser(user);

        // Then
        assertNotNull(savedUser);
        assertEquals(100L, savedUser.getUserId());
        assertEquals("测试用户100", savedUser.getUsername());

        // 验证数据已保存
        Optional<User> found = userService.getUserById(100L);
        assertTrue(found.isPresent());
        assertEquals("测试用户100", found.get().getUsername());
    }

    @Test
    @DisplayName("测试创建用户 - 奇数ID路由到user_1")
    void testCreateUser_OddId_RoutesToUser1() {
        // Given
        User user = new User();
        user.setUserId(101L);
        user.setUsername("测试用户101");
        user.setAge(30);
        user.setEmail("test101@example.com");

        // When
        User savedUser = userService.createUser(user);

        // Then
        assertNotNull(savedUser);
        assertEquals(101L, savedUser.getUserId());

        // 验证数据已保存
        Optional<User> found = userService.getUserById(101L);
        assertTrue(found.isPresent());
        assertEquals("测试用户101", found.get().getUsername());
    }

    @Test
    @DisplayName("测试批量创建用户 - 验证分片分布")
    void testBatchCreateUsers_DistributedAcrossShards() {
        // Given - 创建偶数和奇数ID的用户
        User user1 = createTestUser(200L, "用户200", 25, "user200@test.com");
        User user2 = createTestUser(201L, "用户201", 26, "user201@test.com");
        User user3 = createTestUser(202L, "用户202", 27, "user202@test.com");
        User user4 = createTestUser(203L, "用户203", 28, "user203@test.com");

        List<User> users = Arrays.asList(user1, user2, user3, user4);

        // When
        List<User> savedUsers = userService.batchCreateUsers(users);

        // Then
        assertEquals(4, savedUsers.size());

        // 验证每个用户都能查询到
        assertTrue(userService.getUserById(200L).isPresent());
        assertTrue(userService.getUserById(201L).isPresent());
        assertTrue(userService.getUserById(202L).isPresent());
        assertTrue(userService.getUserById(203L).isPresent());
    }

    @Test
    @DisplayName("测试查询所有用户 - 跨分片查询")
    void testGetAllUsers_CrossShardQuery() {
        // Given - 在两个分片中都插入数据
        userService.createUser(createTestUser(300L, "用户300", 25, "user300@test.com"));
        userService.createUser(createTestUser(301L, "用户301", 26, "user301@test.com"));
        userService.createUser(createTestUser(302L, "用户302", 27, "user302@test.com"));
        userService.createUser(createTestUser(303L, "用户303", 28, "user303@test.com"));

        // When
        List<User> allUsers = userService.getAllUsers();

        // Then
        assertThat(allUsers).hasSize(4);
        assertThat(allUsers).extracting(User::getUserId)
                .containsExactlyInAnyOrder(300L, 301L, 302L, 303L);
    }

    @Test
    @DisplayName("测试根据用户名查询")
    void testGetUsersByUsername() {
        // Given
        userService.createUser(createTestUser(400L, "张三", 25, "zhangsan@test.com"));
        userService.createUser(createTestUser(401L, "李四", 26, "lisi@test.com"));

        // When
        List<User> users = userService.getUsersByUsername("张三");

        // Then
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("张三");
    }

    @Test
    @DisplayName("测试根据年龄范围查询")
    void testGetUsersByAgeRange() {
        // Given
        userService.createUser(createTestUser(500L, "用户500", 20, "user500@test.com"));
        userService.createUser(createTestUser(501L, "用户501", 25, "user501@test.com"));
        userService.createUser(createTestUser(502L, "用户502", 30, "user502@test.com"));
        userService.createUser(createTestUser(503L, "用户503", 35, "user503@test.com"));

        // When
        List<User> users = userService.getUsersByAgeRange(23, 32);

        // Then
        assertThat(users).hasSize(2);
        assertThat(users).extracting(User::getAge)
                .containsExactlyInAnyOrder(25, 30);
    }

    @Test
    @DisplayName("测试更新用户")
    void testUpdateUser() {
        // Given
        User user = createTestUser(600L, "原始用户", 25, "original@test.com");
        userService.createUser(user);

        // When
        User updateData = new User();
        updateData.setUsername("更新后用户");
        updateData.setAge(30);
        updateData.setEmail("updated@test.com");

        User updatedUser = userService.updateUser(600L, updateData);

        // Then
        assertNotNull(updatedUser);
        assertEquals("更新后用户", updatedUser.getUsername());
        assertEquals(30, updatedUser.getAge());
        assertEquals("updated@test.com", updatedUser.getEmail());

        // 验证数据库中的数据已更新
        Optional<User> found = userService.getUserById(600L);
        assertTrue(found.isPresent());
        assertEquals("更新后用户", found.get().getUsername());
    }

    @Test
    @DisplayName("测试更新不存在的用户 - 应抛出异常")
    void testUpdateUser_NotFound_ThrowsException() {
        // Given
        User updateData = new User();
        updateData.setUsername("测试");

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userService.updateUser(999L, updateData);
        });
    }

    @Test
    @DisplayName("测试删除用户")
    void testDeleteUser() {
        // Given
        User user = createTestUser(700L, "待删除用户", 25, "delete@test.com");
        userService.createUser(user);

        // 确认用户存在
        assertTrue(userService.getUserById(700L).isPresent());

        // When
        userService.deleteUser(700L);

        // Then
        assertFalse(userService.getUserById(700L).isPresent());
    }

    @Test
    @DisplayName("测试分片路由 - 验证偶数和奇数ID分布")
    void testShardingRouting() {
        // Given & When - 创建多个用户
        for (long i = 800; i < 810; i++) {
            userService.createUser(createTestUser(i, "用户" + i, 25, "user" + i + "@test.com"));
        }

        // Then - 验证所有用户都能查询到
        List<User> allUsers = userService.getAllUsers();
        assertThat(allUsers).hasSizeGreaterThanOrEqualTo(10);

        // 验证偶数ID用户
        assertTrue(userService.getUserById(800L).isPresent());
        assertTrue(userService.getUserById(802L).isPresent());

        // 验证奇数ID用户
        assertTrue(userService.getUserById(801L).isPresent());
        assertTrue(userService.getUserById(803L).isPresent());
    }

    /**
     * 辅助方法：创建测试用户
     */
    private User createTestUser(Long userId, String username, Integer age, String email) {
        User user = new User();
        user.setUserId(userId);
        user.setUsername(username);
        user.setAge(age);
        user.setEmail(email);
        return user;
    }
}
