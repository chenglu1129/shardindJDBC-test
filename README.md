# ShardingJDBC 学习示例项目

这是一个完整的 ShardingJDBC 学习示例项目，演示了如何使用 ShardingSphere 实现数据库分片功能。

## 📚 项目简介

本项目使用 **Spring Boot 2.x** + **ShardingSphere 5.1.2** + **MySQL 8.0**，实现了基于用户ID的水平分表功能。

### 核心功能

- ✅ 水平分表：根据 `user_id % 2` 将数据分布到 `user_0` 和 `user_1` 两张表
- ✅ 完整的 CRUD 操作
- ✅ 跨分片查询
- ✅ RESTful API 接口
- ✅ 单元测试和集成测试
- ✅ Docker 一键启动数据库

## 🛠️ 技术栈

| 技术 | 版本     | 说明 |
|------|--------|------|
| Java | 8      | 编程语言 |
| Spring Boot | 2.7.18 | 应用框架 |
| ShardingSphere | 5.1.2  | 分片中间件 |
| MySQL | 8.0    | 数据库 |
| JPA/Hibernate | -      | ORM 框架 |
| Lombok | -      | 简化代码 |
| JUnit 5 | -      | 测试框架 |

## 📁 项目结构

```
shardingJDBC-test/
├── docker/
│   └── init.sql                    # 数据库初始化脚本
├── src/
│   ├── main/
│   │   ├── java/com/example/sharding/
│   │   │   ├── entity/
│   │   │   │   └── User.java      # 用户实体类
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java  # 数据访问层
│   │   │   ├── service/
│   │   │   │   └── UserService.java     # 服务层
│   │   │   ├── controller/
│   │   │   │   └── UserController.java  # 控制器层
│   │   │   └── ShardingJdbcDemoApplication.java  # 启动类
│   │   └── resources/
│   │       ├── application.yml           # 应用配置
│   │       └── shardingsphere-config.yaml # 分片配置
│   └── test/
│       └── java/com/example/sharding/
│           ├── service/
│           │   └── UserServiceTest.java  # 单元测试
│           └── integration/
│               └── UserIntegrationTest.java  # 集成测试
├── docker-compose.yml              # Docker Compose 配置
└── pom.xml                         # Maven 配置
```

## 🚀 快速开始

### 前置要求

- JDK 8
- Maven 2.x+
- Docker 和 Docker Compose

### 1. 启动数据库

使用 Docker Compose 快速启动 MySQL 数据库：

```bash
docker-compose up -d
```

这将会：
- 启动 MySQL 8.0 容器
- 自动创建数据库 `sharding_db`
- 创建分表 `user_0` 和 `user_1`
- 插入测试数据

### 2. 验证数据库

```bash
# 查看容器状态
docker-compose ps

# 连接到 MySQL
docker exec -it sharding-mysql mysql -uroot -proot123456 sharding_db

# 查看表结构
SHOW TABLES;
SELECT * FROM user_0;
SELECT * FROM user_1;
```

### 3. 编译项目

```bash
mvn clean install
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

### 5. 运行测试

```bash
# 运行所有测试
mvn test

# 只运行单元测试
mvn test -Dtest=UserServiceTest

# 只运行集成测试
mvn test -Dtest=UserIntegrationTest
```

## 📖 分片规则说明

### 分片策略

- **分片键**：`user_id`
- **分片算法**：`user_id % 2`
- **分片表**：
  - `user_0`：存储 `user_id` 为偶数的数据
  - `user_1`：存储 `user_id` 为奇数的数据

### 示例

| user_id | 路由表 | 说明 |
|---------|--------|------|
| 2, 4, 6, 8, 10 | user_0 | 偶数ID |
| 1, 3, 5, 7, 9 | user_1 | 奇数ID |

## 🔌 API 接口

### 基础 URL

```
http://localhost:8080/api/users
```

### 接口列表

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/users` | 创建用户 |
| GET | `/api/users/{userId}` | 根据ID查询用户 |
| GET | `/api/users` | 查询所有用户 |
| GET | `/api/users/search?username=xxx` | 根据用户名搜索 |
| GET | `/api/users/age-range?minAge=20&maxAge=30` | 根据年龄范围查询 |
| PUT | `/api/users/{userId}` | 更新用户 |
| DELETE | `/api/users/{userId}` | 删除用户 |
| POST | `/api/users/batch` | 批量创建用户 |

### 使用示例

#### 创建用户

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 100,
    "username": "张三",
    "age": 25,
    "email": "zhangsan@example.com"
  }'
```

#### 查询用户

```bash
# 根据ID查询
curl http://localhost:8080/api/users/100

# 查询所有用户
curl http://localhost:8080/api/users

# 根据用户名搜索
curl "http://localhost:8080/api/users/search?username=张三"

# 根据年龄范围查询
curl "http://localhost:8080/api/users/age-range?minAge=20&maxAge=30"
```

#### 更新用户

```bash
curl -X PUT http://localhost:8080/api/users/100 \
  -H "Content-Type: application/json" \
  -d '{
    "username": "李四",
    "age": 30,
    "email": "lisi@example.com"
  }'
```

#### 删除用户

```bash
curl -X DELETE http://localhost:8080/api/users/100
```

#### 批量创建用户

```bash
curl -X POST http://localhost:8080/api/users/batch \
  -H "Content-Type: application/json" \
  -d '[
    {"userId": 200, "username": "用户200", "age": 25, "email": "user200@test.com"},
    {"userId": 201, "username": "用户201", "age": 26, "email": "user201@test.com"}
  ]'
```

## 🧪 测试说明

### 单元测试 (UserServiceTest)

测试内容：
- ✅ 创建用户（偶数ID路由到 user_0）
- ✅ 创建用户（奇数ID路由到 user_1）
- ✅ 批量创建用户（验证分片分布）
- ✅ 查询所有用户（跨分片查询）
- ✅ 根据用户名查询
- ✅ 根据年龄范围查询
- ✅ 更新用户
- ✅ 删除用户
- ✅ 验证分片路由

### 集成测试 (UserIntegrationTest)

测试内容：
- ✅ 完整的 API 调用流程
- ✅ HTTP 请求和响应验证
- ✅ 跨分片数据查询
- ✅ 批量操作验证
- ✅ 分片路由验证

## 📊 查看分片效果

### 方法1：查看日志

应用启动时会输出 SQL 日志，可以看到实际执行的 SQL 语句和路由的表：

```
Logic SQL: SELECT * FROM user WHERE user_id = ?
Actual SQL: ds0 ::: SELECT * FROM user_0 WHERE user_id = ? ::: [100]
```

### 方法2：直接查询数据库

```sql
-- 查看 user_0 表（偶数ID）
SELECT * FROM user_0;

-- 查看 user_1 表（奇数ID）
SELECT * FROM user_1;
```

## 🔧 配置说明

### ShardingSphere 配置 (shardingsphere-config.yaml)

```yaml
# 数据源配置
dataSources:
  ds0:
    jdbcUrl: jdbc:mysql://localhost:3306/sharding_db
    username: root
    password: root123456

# 分片规则
rules:
  - !SHARDING
    tables:
      user:
        actualDataNodes: ds0.user_$->{0..1}
        tableStrategy:
          standard:
            shardingColumn: user_id
            shardingAlgorithmName: user-inline
    
    shardingAlgorithms:
      user-inline:
        type: INLINE
        props:
          algorithm-expression: user_$->{user_id % 2}
```

## 🐛 常见问题

### 1. 数据库连接失败

**问题**：`Communications link failure`

**解决**：
- 确保 Docker 容器正在运行：`docker-compose ps`
- 检查端口是否被占用：`netstat -ano | findstr 3306`
- 重启容器：`docker-compose restart`

### 2. 测试失败

**问题**：测试用例执行失败

**解决**：
- 确保数据库已启动
- 清理测试数据：连接数据库后执行 `DELETE FROM user_0; DELETE FROM user_1;`
- 重新运行测试

### 3. Maven 依赖下载慢

**解决**：配置国内镜像源（阿里云）

## 📝 学习要点

### 1. ShardingSphere 核心概念

- **逻辑表**：应用中使用的表名（如 `user`）
- **实际表**：数据库中的物理表（如 `user_0`, `user_1`）
- **数据节点**：数据分片的最小单元
- **分片键**：用于分片路由的字段
- **分片算法**：决定数据路由到哪个分片的规则

### 2. 分片策略类型

- **标准分片**：单一分片键的分片策略
- **复合分片**：多个分片键的分片策略
- **Hint分片**：通过 Hint 指定分片值

### 3. 常用分片算法

- **INLINE**：行表达式分片（本项目使用）
- **MOD**：取模分片
- **HASH**：哈希分片
- **RANGE**：范围分片

## 🎯 扩展建议

1. **添加更多分片表**：扩展到 4 个或 8 个分片
2. **实现分库分表**：不仅分表，还分库
3. **添加读写分离**：配置主从数据库
4. **实现分布式事务**：使用 Seata 等分布式事务框架
5. **添加缓存**：集成 Redis 提升性能

## 📚 参考资料

- [ShardingSphere 官方文档](https://shardingsphere.apache.org/document/current/cn/overview/)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [MySQL 官方文档](https://dev.mysql.com/doc/)

## 📄 许可证

MIT License

## 👨‍💻 作者

ShardingJDBC 学习示例项目

---

**祝您学习愉快！** 🎉
