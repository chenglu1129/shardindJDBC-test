package com.example.sharding.service;

import com.example.sharding.entity.User;
import com.example.sharding.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * 创建用户
     * @param user 用户对象
     * @return 保存后的用户对象
     */
    @Transactional
    public User createUser(User user) {
        log.info("创建用户: userId={}, username={}", user.getUserId(), user.getUsername());
        User savedUser = userRepository.save(user);
        log.info("用户创建成功，路由到分片表: user_{}", user.getUserId() % 2);
        return savedUser;
    }

    /**
     * 根据ID查询用户
     * @param userId 用户ID
     * @return 用户对象
     */
    public Optional<User> getUserById(Long userId) {
        log.info("查询用户: userId={}, 路由到分片表: user_{}", userId, userId % 2);
        return userRepository.findById(userId);
    }

    /**
     * 查询所有用户（跨分片查询）
     * @return 所有用户列表
     */
    public List<User> getAllUsers() {
        log.info("查询所有用户（跨分片查询）");
        return userRepository.findAllOrderByUserId();
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户列表
     */
    public List<User> getUsersByUsername(String username) {
        log.info("根据用户名查询: username={}", username);
        return userRepository.findByUsername(username);
    }

    /**
     * 根据年龄范围查询用户
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 用户列表
     */
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        log.info("根据年龄范围查询: minAge={}, maxAge={}", minAge, maxAge);
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param user 更新的用户信息
     * @return 更新后的用户对象
     */
    @Transactional
    public User updateUser(Long userId, User user) {
        log.info("更新用户: userId={}", userId);
        Optional<User> existingUser = userRepository.findById(userId);
        if (existingUser.isPresent()) {
            User userToUpdate = existingUser.get();
            userToUpdate.setUsername(user.getUsername());
            userToUpdate.setAge(user.getAge());
            userToUpdate.setEmail(user.getEmail());
            User updatedUser = userRepository.save(userToUpdate);
            log.info("用户更新成功");
            return updatedUser;
        } else {
            log.warn("用户不存在: userId={}", userId);
            throw new RuntimeException("用户不存在: " + userId);
        }
    }

    /**
     * 删除用户
     * @param userId 用户ID
     */
    @Transactional
    public void deleteUser(Long userId) {
        log.info("删除用户: userId={}, 路由到分片表: user_{}", userId, userId % 2);
        userRepository.deleteById(userId);
        log.info("用户删除成功");
    }

    /**
     * 批量创建用户（演示批量插入到不同分片）
     * @param users 用户列表
     * @return 保存后的用户列表
     */
    @Transactional
    public List<User> batchCreateUsers(List<User> users) {
        log.info("批量创建用户: count={}", users.size());
        List<User> savedUsers = userRepository.saveAll(users);
        log.info("批量创建完成，数据已分布到不同分片表");
        return savedUsers;
    }
}
