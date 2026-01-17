package com.example.sharding.integration;

import com.example.sharding.entity.User;
import com.example.sharding.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 集成测试 - 测试完整的 API 流程和分片功能
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ShardingJDBC 集成测试")
class UserIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/users";
    }

    @Test
    @Order(1)
    @DisplayName("集成测试 - 创建用户（偶数ID）")
    void testCreateUser_EvenId() {
        // Given
        User user = createTestUser(1000L, "集成测试用户1000", 25, "integration1000@test.com");

        // When
        ResponseEntity<User> response = restTemplate.postForEntity(baseUrl, user, User.class);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1000L, response.getBody().getUserId());
        assertEquals("集成测试用户1000", response.getBody().getUsername());
    }

    @Test
    @Order(2)
    @DisplayName("集成测试 - 创建用户（奇数ID）")
    void testCreateUser_OddId() {
        // Given
        User user = createTestUser(1001L, "集成测试用户1001", 26, "integration1001@test.com");

        // When
        ResponseEntity<User> response = restTemplate.postForEntity(baseUrl, user, User.class);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1001L, response.getBody().getUserId());
    }

    @Test
    @Order(3)
    @DisplayName("集成测试 - 根据ID查询用户")
    void testGetUserById() {
        // Given - 先创建用户
        User user = createTestUser(1002L, "查询测试用户", 27, "query@test.com");
        restTemplate.postForEntity(baseUrl, user, User.class);

        // When
        ResponseEntity<User> response = restTemplate.getForEntity(baseUrl + "/1002", User.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("查询测试用户", response.getBody().getUsername());
    }

    @Test
    @Order(4)
    @DisplayName("集成测试 - 查询所有用户（跨分片）")
    void testGetAllUsers() {
        // Given - 创建多个用户
        restTemplate.postForEntity(baseUrl, createTestUser(1010L, "用户1010", 25, "user1010@test.com"), User.class);
        restTemplate.postForEntity(baseUrl, createTestUser(1011L, "用户1011", 26, "user1011@test.com"), User.class);
        restTemplate.postForEntity(baseUrl, createTestUser(1012L, "用户1012", 27, "user1012@test.com"), User.class);

        // When
        ResponseEntity<List<User>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<User>>() {
                });

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertThat(response.getBody().size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    @Order(5)
    @DisplayName("集成测试 - 批量创建用户")
    void testBatchCreateUsers() {
        // Given
        List<User> users = Arrays.asList(
                createTestUser(1020L, "批量用户1020", 25, "batch1020@test.com"),
                createTestUser(1021L, "批量用户1021", 26, "batch1021@test.com"),
                createTestUser(1022L, "批量用户1022", 27, "batch1022@test.com"),
                createTestUser(1023L, "批量用户1023", 28, "batch1023@test.com"));

        // When
        ResponseEntity<List<User>> response = restTemplate.exchange(
                baseUrl + "/batch",
                HttpMethod.POST,
                new HttpEntity<>(users),
                new ParameterizedTypeReference<List<User>>() {
                });

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(4, response.getBody().size());

        // 验证每个用户都能查询到
        ResponseEntity<User> user1 = restTemplate.getForEntity(baseUrl + "/1020", User.class);
        ResponseEntity<User> user2 = restTemplate.getForEntity(baseUrl + "/1021", User.class);
        assertEquals(HttpStatus.OK, user1.getStatusCode());
        assertEquals(HttpStatus.OK, user2.getStatusCode());
    }

    @Test
    @Order(6)
    @DisplayName("集成测试 - 更新用户")
    void testUpdateUser() {
        // Given - 先创建用户
        User originalUser = createTestUser(1030L, "原始用户", 25, "original@test.com");
        restTemplate.postForEntity(baseUrl, originalUser, User.class);

        // When - 更新用户
        User updateData = new User();
        updateData.setUsername("更新后的用户");
        updateData.setAge(30);
        updateData.setEmail("updated@test.com");

        HttpEntity<User> requestEntity = new HttpEntity<>(updateData);
        ResponseEntity<User> response = restTemplate.exchange(
                baseUrl + "/1030",
                HttpMethod.PUT,
                requestEntity,
                User.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("更新后的用户", response.getBody().getUsername());
        assertEquals(30, response.getBody().getAge());
    }

    @Test
    @Order(7)
    @DisplayName("集成测试 - 删除用户")
    void testDeleteUser() {
        // Given - 先创建用户
        User user = createTestUser(1040L, "待删除用户", 25, "delete@test.com");
        restTemplate.postForEntity(baseUrl, user, User.class);

        // 确认用户存在
        ResponseEntity<User> getResponse = restTemplate.getForEntity(baseUrl + "/1040", User.class);
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());

        // When - 删除用户
        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                baseUrl + "/1040",
                HttpMethod.DELETE,
                null,
                Void.class);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());

        // 验证用户已删除
        ResponseEntity<User> notFoundResponse = restTemplate.getForEntity(baseUrl + "/1040", User.class);
        assertEquals(HttpStatus.NOT_FOUND, notFoundResponse.getStatusCode());
    }

    @Test
    @Order(8)
    @DisplayName("集成测试 - 根据用户名搜索")
    void testSearchByUsername() {
        // Given
        restTemplate.postForEntity(baseUrl, createTestUser(1050L, "搜索测试", 25, "search@test.com"), User.class);

        // When
        ResponseEntity<List<User>> response = restTemplate.exchange(
                baseUrl + "/search?username=搜索测试",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<User>>() {
                });

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertThat(response.getBody()).isNotEmpty();
        assertThat(response.getBody().get(0).getUsername()).isEqualTo("搜索测试");
    }

    @Test
    @Order(9)
    @DisplayName("集成测试 - 根据年龄范围查询")
    void testGetUsersByAgeRange() {
        // Given
        restTemplate.postForEntity(baseUrl, createTestUser(1060L, "年龄测试1", 20, "age1@test.com"), User.class);
        restTemplate.postForEntity(baseUrl, createTestUser(1061L, "年龄测试2", 25, "age2@test.com"), User.class);
        restTemplate.postForEntity(baseUrl, createTestUser(1062L, "年龄测试3", 30, "age3@test.com"), User.class);
        restTemplate.postForEntity(baseUrl, createTestUser(1063L, "年龄测试4", 35, "age4@test.com"), User.class);

        // When
        ResponseEntity<List<User>> response = restTemplate.exchange(
                baseUrl + "/age-range?minAge=23&maxAge=32",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<User>>() {
                });

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertThat(response.getBody()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @Order(10)
    @DisplayName("集成测试 - 验证分片路由（偶数和奇数ID）")
    void testShardingDistribution() {
        // Given & When - 创建10个连续ID的用户
        for (long i = 1100; i < 1110; i++) {
            User user = createTestUser(i, "分片测试" + i, 25, "shard" + i + "@test.com");
            ResponseEntity<User> response = restTemplate.postForEntity(baseUrl, user, User.class);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
        }

        // Then - 验证所有用户都能查询到
        for (long i = 1100; i < 1110; i++) {
            ResponseEntity<User> response = restTemplate.getForEntity(baseUrl + "/" + i, User.class);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        // 验证跨分片查询
        ResponseEntity<List<User>> allUsersResponse = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<User>>() {
                });

        assertEquals(HttpStatus.OK, allUsersResponse.getStatusCode());
        assertThat(allUsersResponse.getBody()).hasSizeGreaterThanOrEqualTo(10);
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
