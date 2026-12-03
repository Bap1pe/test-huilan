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
| 接口测试（正常+异常场景） | 第七节：`ApiInterfaceTest`（23 用例）+ Postman 集合（25 请求）+ `api-tests.http`（23 请求） |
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

# 业务错误示例（购买自己发布的商品，预期 code=1007）
curl -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"goodsId":1}'

# 鉴权异常示例（不带 Token 删除商品，预期 HTTP 401 + code=401）
curl -X DELETE http://localhost:8082/api/v1/goods/1

# CORS 预检示例（预期 200 + Access-Control-Allow-Origin: http://127.0.0.1:5500）
curl -i -X OPTIONS http://localhost:8082/api/v1/goods \
  -H "Origin: http://127.0.0.1:5500" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: authorization,content-type"
```

## 七、接口测试证据（正常场景 + 异常场景）

考核原文“接口测试，需覆盖正常场景与异常场景”，项目提供三层测试证据：

### 1. 自动化接口测试（MockMvc，无需数据库，随时可跑）

`src/test/java/com/example/cruddemo3/controller/ApiInterfaceTest.java`：通过 MockMvc 调用真实 Controller、JWT 拦截器、参数校验框架与全局异常处理器，共 **23 个接口级用例**：

| 场景类型 | 覆盖内容 |
| --- | --- |
| 正常（11 项） | 登录发 Token、注册合法手机号、分页查询、商品详情（resultMap）、发布/更新/删除商品、修改手机号、下单、我的订单、CORS 预检 |
| 参数/校验异常（6 项） | 登录参数为空、JSON 格式错误、非法手机号（字段级 @Phone）、非法价格、订单缺 goodsId、方法参数 @Phone |
| 业务异常（4 项） | 密码错误（1008）、商品不存在（1004）、无权更新（1006）、买自己商品（1007） |
| 鉴权异常（2 项） | 未登录（401）、无效 Token（401） |
| 系统异常（1 项） | RuntimeException 统一兜底 500，断言响应体不泄露内部细节 |

另有工具类测试：`PhoneValidatorTest`（3 项）、`JwtUtilTest`（3 项）。运行：

```bash
./mvnw test
```

实测结果：**Tests run: 29, Failures: 0, Errors: 0, Skipped: 0**。

### 2. Postman 集合（连接真实数据库，端到端）

`postman/cruddemo3.postman_collection.json`：6 个分组、**25 个请求**，每个请求带断言脚本（检查 HTTP 状态、业务 code、提示信息）。先运行“01 认证 / 登录成功”，脚本会自动把 Token 存入集合变量，后续请求自动携带。

导入方式：Postman → Import → 选择该文件。

### 3. IDEA HTTP Client 文件（无需 Postman）

项目根目录 `api-tests.http`：23 个请求，编号 1~23，覆盖同样的正常/异常场景；第 1 个登录请求执行后会自动把 Token 保存到全局变量 `{{token}}`，发布商品请求会自动保存 `{{goodsId}}`。

使用方式：IDEA 打开文件 → 点请求左侧绿色三角 Run（或右键 Run）。

### 4. 页面验证

`docs/cors-test.html`（5500 端口）验证跨域；后端 `static/index.html` 提供快速手工自测入口。
