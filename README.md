# 企业内部福利购物系统

## 项目概述

这是一个基于Java 17的企业内部福利购物系统控制台应用，包含用户管理、商品管理、优惠券系统和订单管理等功能。

## 技术栈

- Java 17
- Maven 3.9+
- SLF4J + Logback (日志)
- Apache POI (Excel导出)
- JUnit 5 (单元测试)
- AssertJ (断言库)
- Mockito (Mock框架)

## 项目结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/welfare/
│   │   │   ├── Application.java          # 主入口
│   │   │   ├── controller/               # 控制器层
│   │   │   ├── entity/                   # 实体类
│   │   │   │   └── enums/                # 枚举类
│   │   │   ├── repository/               # 数据仓储层
│   │   │   ├── service/                  # 业务服务层
│   │   │   ├── strategy/                 # 策略模式实现
│   │   │   └── util/                     # 工具类
│   │   └── resources/
│   │       └── logback.xml               # 日志配置
│   └── test/
│       ├── java/com/welfare/
│       │   ├── BaseTest.java             # 测试基类
│       │   ├── entity/                   # 实体测试
│       │   ├── integration/              # 集成测试
│       │   ├── repository/               # 仓储测试
│       │   ├── service/                  # 服务测试
│       │   ├── strategy/                 # 策略测试
│       │   └── util/                     # 工具类测试
│       └── resources/
│           └── logback-test.xml          # 测试日志配置
└── pom.xml
```

## 启动应用

### 前置条件

- 安装 Java 17 或更高版本
- 安装 Maven 3.9 或更高版本

### 方式一：本地运行（推荐用于开发调试）

```bash
cd backend
mvn clean package -DskipTests
java -jar target/welfare-shopping-1.0.0.jar
```

### 方式二：Docker 运行

```bash
# 构建并启动容器
docker-compose up --build -d

# 进入容器交互（控制台应用需要交互模式），进入后请按 1 回车
docker attach welfare-shopping  

# 退出容器（不停止）：按 Ctrl+P 然后 Ctrl+Q

# 停止容器
docker-compose down
```

### 方式三：在 IDE 中运行

直接运行 `src/main/java/com/welfare/Application.java` 的 `main` 方法。

## 重要说明

> ⚠️ **数据存储说明**：本系统采用内存存储（In-Memory），所有数据（用户、商品、优惠券、订单）仅在运行期间有效。**应用重启后数据将会丢失**，这是设计预期行为，非功能缺陷。如需持久化存储，可扩展为数据库实现。

## 测试账号

| 角色 | 手机号 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | 13800000000 | Admin@123 | 系统默认管理员，可进行商品维护 |

> 普通用户可通过注册功能自行创建

## 运行测试

### 运行所有测试

```bash
cd backend
mvn test
```

### 运行特定测试类

```bash
mvn test -Dtest=UserServiceTest
mvn test -Dtest=ProductServiceTest
mvn test -Dtest=IntegrationTest
```

### 生成测试报告

```bash
mvn test surefire-report:report
```

测试报告将生成在 `target/site/surefire-report.html`

## 测试覆盖

| 测试类 | 测试内容 |
|--------|----------|
| UserServiceTest | 用户注册、登录、查询 |
| ProductServiceTest | 商品增删改查、上下架、库存管理、Excel导出
## 测试覆盖

| 测试类 | 测试内容 |
|--------|----------|
| UserServiceTest | 用户注册、登录、查询 |
| ProductServiceTest | 商品增删改查、上下架、库存管理、Excel导出 |
| CouponServiceTest | 优惠券领取、查询、使用 |
| ShoppingServiceTest | 订单创建、优惠券使用、订单查询 |
| DiscountStrategyTest | 立减券策略、满减券策略、策略上下文 |
| ValidationUtilTest | 手机号校验、密码校验、数字校验 |
| RepositoryTest | 用户/商品/优惠券/订单的CRUD操作 |
| EntityTest | 实体默认值、状态判断、toString方法 |
| IntegrationTest | 完整购物流程、优惠券使用、商品管理、并发安全 |

## 日志配置

系统使用Logback进行日志管理，日志文件输出到 `logs/` 目录：

- `welfare-shopping.log` - 所有日志
- `welfare-shopping-error.log` - 错误日志
- `welfare-shopping-business.log` - 业务操作日志

## 功能模块

1. **注册登录** - 通过姓名、手机号、密码进行注册，密码需包含大小写英文字母、数字、特殊符号，一个手机号只能注册一次
2. **商品维护** - 仅对管理员开放，可对商品信息（名称、价格、数量、描述等）进行维护
3. **商品查询及导出** - 查询全部上架商品，支持导出Excel格式
4. **优惠券管理** - 用户可领取随机金额的满减券或立减券，支持查看个人优惠券
5. **购物** - 查看上架商品并选购，购买时可选择使用一张优惠券结算，使用策略模式实现不同优惠券的结算逻辑

### 技术要求

- 基于面向对象设计思想
- 使用设计模式（单例模式、策略模式）
- Java 17 + Maven

---

**项目标签**: label-02381
