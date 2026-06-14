# 沃野新声 - Java实体类字段说明文档

## 1. SysUser（用户表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| username | String | 用户名 | 唯一索引 |
| password | String | 密码(加密) | BCrypt加密 |
| nickname | String | 昵称 | 可为空 |
| phone | String | 手机号 | 索引 |
| email | String | 邮箱 | 可为空 |
| avatar | String | 头像URL | 可为空，长度500 |
| role | Integer | 角色 | 0-普通用户, 1-管理员 |
| status | Integer | 状态 | 0-禁用, 1-启用 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 2. ProductCategory（商品分类表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| categoryName | String | 分类名称 | 长度50 |
| categoryIcon | String | 分类图标URL | 可为空，长度500 |
| sortOrder | Integer | 排序 | 默认0 |
| status | Integer | 状态 | 0-禁用, 1-启用 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 3. Product（商品表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| categoryId | Long | 分类ID | 外键，索引 |
| productName | String | 商品名称 | 长度100 |
| productDesc | String | 商品简介 | 可为空，长度500 |
| productDetail | String | 商品详情 | Text类型 |
| coverImage | String | 封面图URL | 可为空，长度500 |
| price | BigDecimal | 价格 | DECIMAL(10,2) |
| originalPrice | BigDecimal | 原价 | 可为空，DECIMAL(10,2) |
| stock | Integer | 库存 | 默认0 |
| sales | Integer | 销量 | 默认0，索引 |
| status | Integer | 状态 | 0-下架, 1-上架，索引 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 4. ProductImage（商品图片表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| productId | Long | 商品ID | 外键，级联删除，索引 |
| imageUrl | String | 图片URL | 长度500 |
| sortOrder | Integer | 排序 | 默认0，索引 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 5. ProductComment（商品评论表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| productId | Long | 商品ID | 外键，级联删除，索引 |
| userId | Long | 用户ID | 外键，索引 |
| rating | Integer | 评分 | 1-5星，默认5 |
| content | String | 评论内容 | 可为空，长度1000 |
| status | Integer | 状态 | 0-隐藏, 1-显示，索引 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 6. Announcement（公告表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| title | String | 公告标题 | 长度200 |
| content | String | 公告内容 | Text类型 |
| sortOrder | Integer | 排序 | 默认0，索引 |
| status | Integer | 状态 | 0-隐藏, 1-显示，索引 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 7. Orders（订单表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| orderNo | String | 订单号 | 唯一索引 |
| userId | Long | 用户ID | 外键，索引 |
| totalAmount | BigDecimal | 订单总金额 | DECIMAL(10,2) |
| status | Integer | 状态 | 0-待付款, 1-待发货, 2-已发货, 3-已完成, 4-已取消，索引 |
| receiverName | String | 收货人姓名 | 可为空，长度50 |
| receiverPhone | String | 收货人电话 | 可为空，长度20 |
| receiverAddress | String | 收货地址 | 可为空，长度500 |
| remark | String | 订单备注 | 可为空，长度500 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## 8. OrderItem（订单详情表）

| 字段名 | Java类型 | 说明 | 备注 |
|--------|----------|------|------|
| id | Long | 主键ID | 自增 |
| orderId | Long | 订单ID | 外键，级联删除，索引 |
| productId | Long | 商品ID | 外键，索引 |
| productName | String | 商品名称 | 长度100 |
| productImage | String | 商品图片 | 可为空，长度500 |
| price | BigDecimal | 商品单价 | DECIMAL(10,2) |
| quantity | Integer | 购买数量 | 默认1 |
| createTime | LocalDateTime | 创建时间 | 自动设置 |
| updateTime | LocalDateTime | 更新时间 | 自动更新 |

---

## Java实体类代码模板示例

### SysUser.java
```java
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private Integer role;
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

### Product.java
```java
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long categoryId;
    private String productName;
    private String productDesc;
    private String productDetail;
    private String coverImage;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

## 注意事项

1. **时间字段**：使用 `LocalDateTime` 类型，配合 MyBatis-Plus 的 `FieldFill.INSERT` 和 `FieldFill.INSERT_UPDATE` 自动填充
2. **价格字段**：使用 `BigDecimal` 类型，避免精度丢失
3. **状态字段**：建议定义枚举类，如 `UserStatus`, `OrderStatus` 等
4. **外键关系**：在实体类中使用 `@TableField(exist = false)` 标注关联对象，避免与数据库字段冲突
5. **逻辑删除**：如需支持逻辑删除，可添加 `deleted` 字段配合 MyBatis-Plus 的 `@TableLogic` 注解
