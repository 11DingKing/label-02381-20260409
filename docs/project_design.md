# 企业内部福利购物系统 - 设计文档

## 1. 系统架构

```mermaid
flowchart TD
    A[控制台入口 Main] --> B[菜单控制器 MenuController]
    B --> C[用户服务 UserService]
    B --> D[商品服务 ProductService]
    B --> E[优惠券服务 CouponService]
    B --> F[购物服务 ShoppingService]
    
    C --> G[用户仓储 UserRepository]
    D --> H[商品仓储 ProductRepository]
    E --> I[优惠券仓储 CouponRepository]
    F --> J[订单仓储 OrderRepository]
    
    F --> K[策略模式: 优惠券结算]
    K --> K1[立减券策略 DirectDiscountStrategy]
    K --> K2[满减券策略 FullDiscountStrategy]
    
    D --> L[Excel导出工具 ExcelExporter]
```

## 2. ER 图

```mermaid
erDiagram
    USER {
        Long id PK
        String name
        String phone UK
        String password
        Integer role "0-普通用户 1-管理员"
        DateTime createTime
    }
    
    PRODUCT {
        Long id PK
        String name
        BigDecimal price
        Integer stock
        String description
        Integer status "0-下架 1-上架"
        DateTime createTime
        DateTime updateTime
    }
    
    COUPON {
        Long id PK
        Long userId FK
        Integer type "1-立减券 2-满减券"
        BigDecimal amount
        BigDecimal threshold "满减门槛,立减券为0"
        Integer status "0-未使用 1-已使用"
        DateTime createTime
    }
    
    ORDER {
        Long id PK
        Long userId FK
        Long productId FK
        Integer quantity
        BigDecimal originalPrice
        Long couponId FK "可为空"
        BigDecimal discountAmount
        BigDecimal finalPrice
        DateTime createTime
    }
    
    USER ||--o{ COUPON : owns
    USER ||--o{ ORDER : places
    PRODUCT ||--o{ ORDER : contains
    COUPON ||--o| ORDER : appliedTo
```

## 3. 功能模块清单

| 模块 | 功能 | 权限 |
|------|------|------|
| 注册登录 | 用户注册、登录、退出 | 所有人 |
| 商品维护 | 商品增删改、上下架 | 管理员 |
| 商品查询 | 查询上架商品、导出Excel | 登录用户 |
| 优惠券管理 | 领取优惠券、查看我的优惠券 | 登录用户 |
| 购物 | 选购商品、使用优惠券结算 | 登录用户 |

## 4. 设计模式应用

### 4.1 策略模式 - 优惠券结算

```mermaid
classDiagram
    class DiscountStrategy {
        <<interface>>
        +calculate(originalPrice, coupon) BigDecimal
        +getDescription() String
    }
    
    class DirectDiscountStrategy {
        +calculate(originalPrice, coupon) BigDecimal
        +getDescription() String
    }
    
    class FullDiscountStrategy {
        +calculate(originalPrice, coupon) BigDecimal
        +getDescription() String
    }
    
    class DiscountContext {
        -strategy: DiscountStrategy
        +setStrategy(strategy)
        +executeDiscount(originalPrice, coupon) BigDecimal
    }
    
    DiscountStrategy <|.. DirectDiscountStrategy
    DiscountStrategy <|.. FullDiscountStrategy
    DiscountContext --> DiscountStrategy
```

### 4.2 单例模式 - 数据仓储

所有Repository采用单例模式，确保数据一致性。

## 5. 密码校验规则

密码必须同时包含：
- 大写字母 (A-Z)
- 小写字母 (a-z)
- 数字 (0-9)
- 特殊符号 (!@#$%^&*等)

正则表达式：`^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$`
