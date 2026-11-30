# cruddemo3 校园二手交易平台

后端开发考核（Java 方向）项目：Spring Boot + MyBatis + MySQL，在 cruddemo2（快递单 CRUD + JWT）基础上按考核要求全面升级。

## 一、技术栈

| 组件 | 说明 |
| --- | --- |
| Spring Boot 3.2 / JDK 17 | Web 框架 |
| MyBatis 3.0.3 | Mapper 接口 + XML 分离，`<resultMap>` 复杂映射 |
| MySQL | 数据库 `cruddemo3_db`（4 张业务表） |
| Knife4j 4.5 | 在线 API 文档（注解自动生成） |
| jjwt 0.12.6 | JWT 无状态鉴权（拦截器校验） |
| Bean Validation | `@Phone` 自定义校验注解 |

## 二、业务模型（3 张以上关联表）

- `t_user` 用户 —— `t_goods` 商品：**一对多**（一人发布多个商品）
- `t_goods` 商品 —— `t_tag` 标签：**多对多**（`t_goods_tag` 中间表）
- `t_user` 用户 —— `t_order` 订单：**一对多**（一人多个订单）
- 索引：`uk_user_username` 唯一索引、`idx_goods_user_id`、`idx_goods_status_price`（联合索引）、`idx_order_buyer_id` 等

## 三、运行步骤

1. 建库建表（MySQL root/123456，可按需修改 `src/main/resources/application.yml`）：

   ```sql
   source init.sql
   ```

2. IDEA 打开本项目，运行 `Cruddemo3Application`（或 `mvnw spring-boot:run`），端口 `8082`。

3. 自测页面：浏览器打开 http://localhost:8082/index.html

4. 在线 API 文档（Knife4j）：http://localhost:8082/doc.html
   登录后点右上角 Authorize 填入 Token。

5. 跨域验证（考核要求）：用 VSCode Live Server（端口 5500）打开 `docs/cors-test.html`，
   即页面来源为 `http://127.0.0.1:5500`，点击按钮请求后端，无跨域错误即为通过。

## 四、考核点对照

| 考核要求 | 实现位置 |
| --- | --- |
| application.yml（数据源时区、mapper 扫描、别名包、驼峰转换） | `src/main/resources/application.yml` |
| @Phone 自定义校验（字段+参数，默认提示可自定义） | `validation/Phone.java`、`PhoneValidator.java` |
| Mapper 接口与 SQL 分离 | `mapper/*.java` + `resources/mapper/*.xml` |
| Service 接口 + Impl 注入 Mapper | `service/`、`service/impl/` |
| RESTful 接口 + 统一响应（code/msg/data） | `controller/`、`common/Result.java` |
| 全局 CORS（5500 来源、Cookie、Authorization 头） | `config/WebConfig.java` |
| 全局异常处理器（业务/参数/系统三类错误） | `common/GlobalExceptionHandler.java` |
| `<resultMap>` 复杂结果集映射 | `GoodsMapper.xml`、`OrderMapper.xml` |
| JWT 拦截器鉴权（Authorization: Bearer） | `security/JwtUtil.java`、`JwtInterceptor.java` |
| Knife4j API 文档 | `config/OpenApiConfig.java`，启动后访问 `/doc.html` |
| 分页 + 动态条件筛选（进阶） | `GoodsMapper.xml` selectPage |
| DTO 解耦（进阶） | `dto/` 包 |

## 五、演示账号

| 用户名 | 密码 | 手机号 |
| --- | --- | --- |
| zhangsan | 123456 | 13812345678 |
| lisi | 123456 | 15987654321 |

## 六、快速接口验证（curl）

```bash
# 登录
curl -X POST http://localhost:8082/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'

# 带Token发布商品
curl -X POST http://localhost:8082/api/v1/goods \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"title":"测试商品","price":9.9,"tagNames":["生活用品"]}'

# 参数校验失败示例（非法手机号，预期返回 400 + 手机号格式不正确）
curl -X PUT "http://localhost:8082/api/v1/users/me/phone?phone=12345678901" \
  -H "Authorization: Bearer <token>"
```
