# cruddemo3 校园二手交易平台

后端开发考核（Java 方向）项目：Spring Boot + MyBatis + MySQL，在 cruddemo2（快递单 CRUD + JWT）基础上按考核要求全面升级。

学生注册登录后可发布二手商品（带标签、可筛选），其他用户浏览下单，下单成功后商品自动置为已售。代码按 Controller / Service / Mapper 三层组织，统一响应结构、全局异常处理、JWT 无状态鉴权、PageHelper 分页。

## 一、技术栈

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Spring Boot | 3.2.0 / JDK 17 | Web 框架 |
| MyBatis | 3.0.3 | Mapper 接口 + XML 分离，`<resultMap>` 复杂映射 |
| MySQL | 8.x | 数据库 `cruddemo3_db`，5 张表 |
| PageHelper | 2.1.0 | 分页插件，自动追加 LIMIT 并执行 count |
| Knife4j | 4.5.0 | 在线 API 文档（注解自动生成） |
| jjwt | 0.12.6 | JWT 无状态鉴权（拦截器校验） |
| spring-security-crypto | 6.3.4 | 仅取 BCrypt 密码加密，不引入完整安全框架 |
| Bean Validation | — | `@Phone` 自定义校验注解 |

## 二、功能清单

- 认证：注册（用户名查重、`@Phone` 校验手机号）、登录（BCrypt 比对、签发 JWT）
- 商品：分页查询（关键字 / 状态 / 价格区间）、详情（含卖家与标签）、发布、更新、删除（仅限本人）
- 标签：列表查询；发布或更新商品时可传标签名，不存在的自动创建
- 订单：下单（校验在售、禁止买自己的；用条件更新抢占商品状态，并发下只有一人能成交）、我的订单
- 用户：当前用户信息、按 ID 查询、修改手机号

## 三、业务模型与表设计

5 张表，三种关联关系：

- `t_user` 用户 —— `t_goods` 商品：**一对多**（一人发布多个商品，`t_goods.user_id` 外键）
- `t_goods` 商品 —— `t_tag` 标签：**多对多**（`t_goods_tag` 中间表，联合主键 `(goods_id, tag_id)`）
- `t_user` 用户 —— `t_order` 订单：**一对多**（一人多个订单，`t_order.buyer_id` 外键）

索引设计：`uk_user_username`、`uk_tag_name` 唯一索引保证唯一性；`idx_goods_user_id` 加速按卖家查；`idx_goods_status_price` 联合索引服务"在售 + 价格区间"这一最常用条件；`idx_order_buyer_id` 加速我的订单。

金额字段统一用 `DECIMAL(10,2)` 与 Java 的 `BigDecimal`，避免浮点精度问题。

## 四、项目结构

```
src/main/java/com/example/cruddemo3/
├── Cruddemo3Application.java      启动类，@MapperScan 扫描 Mapper
├── common/                        统一响应 Result、错误码 ErrorCode、
│                                  业务异常 BusinessException、全局异常处理器
├── config/                        跨域与拦截器注册 WebConfig、接口文档 OpenApiConfig
├── controller/                    Auth / Goods / Order / Tag / User 五个控制器
├── dto/                           请求响应对象（含校验注解）、分页结果 PageResult
├── entity/                        User / Goods / Tag / Order 四个实体
├── mapper/                        数据库访问接口（SQL 在 resources/mapper/*.xml）
├── security/                      JwtUtil 生成解析 Token、JwtInterceptor 鉴权拦截
├── service/  service/impl/        业务接口与实现（业务规则、事务边界）
└── validation/                    自定义手机号注解 Phone 与校验器 PhoneValidator

src/main/resources/
├── application.yml                端口、数据源、MyBatis、PageHelper、JWT 配置
├── mapper/*.xml                   四个 Mapper 的 SQL
└── static/index.html              手工自测页面
```

## 五、接口清单

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | 否 | 注册用户 |
| POST | `/api/v1/auth/login` | 否 | 登录，返回 token |
| GET | `/api/v1/goods` | 否（游客可浏览） | 分页查询，支持 keyword/status/minPrice/maxPrice |
| GET | `/api/v1/goods/{id}` | 否 | 商品详情，含卖家与标签 |
| POST | `/api/v1/goods` | 是 | 发布商品 |
| PUT | `/api/v1/goods/{id}` | 是 | 更新商品（仅本人） |
| DELETE | `/api/v1/goods/{id}` | 是 | 删除商品（仅本人，连带清理标签关联） |
| GET | `/api/v1/orders/me` | 是 | 我的订单 |
| POST | `/api/v1/orders` | 是 | 下单购买 |
| GET | `/api/v1/tags` | 是 | 标签列表 |
| GET | `/api/v1/users/me` | 是 | 当前登录用户 |
| GET | `/api/v1/users/{id}` | 是 | 用户详情 |
| PUT | `/api/v1/users/me/phone` | 是 | 修改手机号 |

鉴权方式：登录后在请求头带 `Authorization: Bearer <token>`。拦截器放行 `OPTIONS` 预检请求与 `GET /api/v1/goods**`（游客浏览），其余接口必须携带有效 Token。

## 六、统一响应与错误码

所有接口返回 `{ "code": 200, "msg": "操作成功", "data": ... }`。

| 错误码 | 含义 | 典型场景 |
| --- | --- | --- |
| 200 | 成功 | — |
| 400 | 参数校验或格式错误 | 手机号格式错、JSON 语法错、必填为空 |
| 401 | 未登录或 Token 无效 | 缺少 Authorization、Token 过期或被篡改 |
| 500 | 系统错误 | 未预料异常统一兜底，不向前端暴露堆栈 |
| 1001 | 用户不存在 | 按 ID 查不到、Token 中用户已被删 |
| 1002 | 用户名已存在 | 注册重名 |
| 1003 | 手机号已存在 | 修改手机号撞号 |
| 1004 | 商品不存在 | 详情 / 更新 / 下单传入不存在的 ID |
| 1005 | 商品已售出或已下架 | 重复购买 |
| 1006 | 无权操作该商品 | 修改或删除他人商品 |
| 1007 | 不能购买自己发布的商品 | 卖家给自己下单 |
| 1008 | 用户名或密码错误 | 登录失败 |

## 七、分页说明

分页由 PageHelper 完成，`GoodsServiceImpl.page()` 中：

```java
PageHelper.startPage(pageNum, pageSize);          // 参数放入 ThreadLocal
List<Goods> list = goodsMapper.selectPage(query); // 紧挨着的查询被拦截改写
PageInfo<Goods> pageInfo = new PageInfo<>(list);  // 取 total 与实际页码
```

- XML 中**不写 LIMIT**，插件自动追加；count 语句也由插件自动生成，where 条件只需写一遍。
- `page` 默认 1，`size` 默认 10、上限 100（防止一次拉全表）。
- `reasonable: true`：页码小于 1 查第一页，超出总页数查最后一页，返回的 `page` 是被修正后的实际页码。
- `startPage` 必须紧挨着那条查询，中间不能插入其他 Mapper 调用，否则分页参数会被错误的查询消费掉。

## 八、运行步骤

1. 建库建表（MySQL 账号 root/123456，可按需修改 `src/main/resources/application.yml`）：

   ```sql
   source init.sql
   ```

   脚本幂等，重复执行不会产生重复数据；内含 2 个演示用户、4 个商品、4 个标签。

2. IDEA 打开本项目，运行 `Cruddemo3Application`（或 `./mvnw spring-boot:run`），端口 `8082`。

3. 自测页面：浏览器打开 http://localhost:8082/index.html

4. 在线 API 文档（Knife4j）：http://localhost:8082/doc.html
   登录后点右上角 Authorize 填入 Token，之后所有接口自动携带。

5. 跨域验证（考核要求）：用 VSCode Live Server（端口 5500）打开 `docs/cors-test.html`，
   即页面来源为 `http://127.0.0.1:5500`，点击按钮请求后端，无跨域错误即为通过。

## 九、演示账号

| 用户名 | 密码 | 手机号 |
| --- | --- | --- |
| zhangsan | 123456 | 13812345678 |
| lisi | 123456 | 15987654321 |

## 十、快速接口验证（curl）

```bash
# 登录
curl -X POST http://localhost:8082/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'

# 带 Token 发布商品
curl -X POST http://localhost:8082/api/v1/goods \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"title":"测试商品","price":9.9,"tagNames":["生活用品"]}'

# 分页查询（预期 total 为总数，list 长度为 size）
curl "http://localhost:8082/api/v1/goods?page=1&size=2&keyword=教材"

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

## 十一、接口测试证据（正常场景 + 异常场景）

考核原文"接口测试，需覆盖正常场景与异常场景"，项目提供三层测试证据。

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

`postman/cruddemo3.postman_collection.json`：6 个分组、**28 个请求**，每个请求带断言脚本（检查 HTTP 状态、业务 code、提示信息）。先运行"01 认证 / 登录成功"，脚本会自动把 Token 存入集合变量，后续请求自动携带。

集合可反复运行：注册用户名带 `{{$timestamp}}` 保证不撞名；"05 订单"开头有 3 个"准备"请求（lisi 登录、lisi 发布待购商品、zhangsan 发布自购商品），把待测商品 ID 保存到集合变量，因此下单与"不能买自己商品"两条用例不依赖固定的商品 ID；商品发布/更新/删除在同一个分组内闭环完成。

导入方式：Postman → Import → 选择该文件。

### 3. IDEA HTTP Client 文件（无需 Postman）

项目根目录 `api-tests.http`：23 个请求，编号 1~23，覆盖同样的正常/异常场景；第 1 个登录请求执行后会自动把 Token 保存到全局变量 `{{token}}`，发布商品请求会自动保存 `{{goodsId}}`。

使用方式：IDEA 打开文件 → 点请求左侧绿色三角 Run（或右键 Run）。

### 4. 页面验证

`docs/cors-test.html`（5500 端口）验证跨域；后端 `static/index.html` 提供快速手工自测入口。

## 十二、考核点对照

| 考核要求 | 实现位置 |
| --- | --- |
| application.yml（数据源时区、mapper 扫描、别名包、驼峰转换） | `src/main/resources/application.yml` |
| @Phone 自定义校验（字段 + 参数，默认提示可自定义） | `validation/Phone.java`、`PhoneValidator.java` |
| Mapper 接口与 SQL 分离 | `mapper/*.java` + `resources/mapper/*.xml` |
| Service 接口 + Impl 注入 Mapper | `service/`、`service/impl/` |
| RESTful 接口 + 统一响应（code/msg/data） | `controller/`、`common/Result.java` |
| 全局 CORS（5500 来源、Cookie、Authorization 头） | `config/WebConfig.java` |
| 全局异常处理器（业务/参数/系统三类错误） | `common/GlobalExceptionHandler.java` |
| `<resultMap>` 复杂结果集映射 | `GoodsMapper.xml`、`OrderMapper.xml` |
| JWT 拦截器鉴权（Authorization: Bearer） | `security/JwtUtil.java`、`JwtInterceptor.java` |
| Knife4j API 文档 | `config/OpenApiConfig.java`，启动后访问 `/doc.html` |
| 接口测试（正常 + 异常场景） | 第十一节：`ApiInterfaceTest`（23 用例）+ Postman 集合（28 请求）+ `api-tests.http`（23 请求） |
| 分页 + 动态条件筛选（进阶） | `GoodsServiceImpl.page()` + `GoodsMapper.xml` selectPage（PageHelper） |
| DTO 解耦（进阶） | `dto/` 包，含 `@NotBlank` / `@Size` / `@DecimalMin` 校验 |
| 并发控制（进阶） | `GoodsMapper.xml` markSold 条件更新，靠行锁避免商品被重复售出 |