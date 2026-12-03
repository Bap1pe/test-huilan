package com.example.cruddemo3.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cruddemo3.common.BusinessException;
import com.example.cruddemo3.common.ErrorCode;
import com.example.cruddemo3.dto.GoodsQueryRequest;
import com.example.cruddemo3.dto.PageResult;
import com.example.cruddemo3.entity.Order;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.security.JwtUtil;
import com.example.cruddemo3.service.GoodsService;
import com.example.cruddemo3.service.OrderService;
import com.example.cruddemo3.service.TagService;
import com.example.cruddemo3.service.UserService;
import com.example.cruddemo3.validation.Phone;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * 接口层自动化测试：通过 MockMvc 直接调用真实 Controller / 拦截器 / 全局异常处理器 / 校验框架，
 * 覆盖正常场景与异常场景（Service 用 MockBean 隔离，不依赖数据库，可随时运行）。
 *
 * 同时提供 Postman 集合（postman/cruddemo3.postman_collection.json）与
 * IDEA HTTP Client 文件（api-tests.http）用于连接真实数据库的端到端手工测试。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiInterfaceTest {

    private static final String TOKEN = "test-valid-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private Validator validator;

    @MockBean
    private UserService userService;

    @MockBean
    private GoodsService goodsService;

    @MockBean
    private OrderService orderService;

    @MockBean
    private TagService tagService;

    @MockBean
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        // 模拟 JWT 校验：合法 Token 解析出当前登录用户
        when(jwtUtil.parseUsername(TOKEN)).thenReturn("zhangsan");
        when(jwtUtil.generateToken(anyString())).thenReturn(TOKEN);
    }

    private User currentUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("zhangsan");
        user.setPhone("13812345678");
        return user;
    }

    /** 断言响应体中的业务 code（直接按字节解析，避免 Windows 平台默认 GBK 解码导致中文乱码） */
    private JsonNode expectCode(MvcResult result, int expectedCode) throws Exception {
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsByteArray());
        assertEquals(expectedCode, body.path("code").asInt(), "响应体：" + body);
        assertEquals(3, body.size(), "统一响应应包含 code/msg/data 三个字段");
        return body;
    }

    private String bearer() {
        return "Bearer " + TOKEN;
    }

    // ==================== 认证接口 ====================

    @Test
    @DisplayName("正常：登录成功返回 JWT Token")
    void loginSuccess() throws Exception {
        when(userService.login("zhangsan", "123456")).thenReturn(currentUser());

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"zhangsan\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = expectCode(result, 200);
        assertEquals(TOKEN, body.path("data").path("token").asText());
        assertEquals("zhangsan", body.path("data").path("username").asText());
    }

    @Test
    @DisplayName("异常：用户名或密码错误 -> 业务码 1008")
    void loginWrongPassword() throws Exception {
        doThrow(new BusinessException(ErrorCode.LOGIN_FAILED, "用户名或密码错误"))
                .when(userService).login("zhangsan", "wrong-password");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"zhangsan\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = expectCode(result, ErrorCode.LOGIN_FAILED);
        assertEquals("用户名或密码错误", body.path("msg").asText());
    }

    @Test
    @DisplayName("异常：登录参数为空 -> 400 字段级提示")
    void loginMissingFields() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = expectCode(result, 400);
        assertFalse(body.path("msg").asText().isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("不能为空"));
    }

    @Test
    @DisplayName("异常：请求体 JSON 格式错误 -> 400")
    void malformedJson() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = expectCode(result, 400);
        assertEquals("请求体格式错误，请检查 JSON 格式", body.path("msg").asText());
    }

    @Test
    @DisplayName("正常：注册成功（合法手机号）")
    void registerSuccess() throws Exception {
        when(userService.register(any())).thenReturn(currentUser());

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"123456\",\"phone\":\"13812345678\"}"))
                .andExpect(status().isOk())
                .andReturn();

        expectCode(result, 200);
    }

    @Test
    @DisplayName("异常：注册手机号非法 -> @Phone 默认提示“手机号格式不正确”")
    void registerInvalidPhone() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"123456\",\"phone\":\"12345678901\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = expectCode(result, 400);
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("手机号格式不正确"));
    }

    // ==================== 商品接口（正常 + 异常） ====================

    @Test
    @DisplayName("正常：分页查询商品")
    void goodsPageSuccess() throws Exception {
        when(goodsService.page(any(GoodsQueryRequest.class)))
                .thenReturn(new PageResult<>(List.of(), 0, 1, 10));

        MvcResult result = mockMvc.perform(get("/api/v1/goods").param("page", "1").param("size", "10"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 200);
        assertEquals(0, body.path("data").path("total").asInt());
    }

    @Test
    @DisplayName("异常：商品不存在 -> 业务码 1004")
    void goodsDetailNotFound() throws Exception {
        when(goodsService.findById(999L))
                .thenThrow(new BusinessException(ErrorCode.GOODS_NOT_FOUND, "商品不存在：999"));

        MvcResult result = mockMvc.perform(get("/api/v1/goods/999"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, ErrorCode.GOODS_NOT_FOUND);
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("商品不存在"));
    }

    @Test
    @DisplayName("异常：发布商品未登录 -> 401")
    void goodsCreateWithoutToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/goods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"test\",\"price\":9.9}"))
                .andExpect(status().isUnauthorized()).andReturn();

        JsonNode body = expectCode(result, 401);
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("请先登录"));
    }

    @Test
    @DisplayName("异常：Token 无效 -> 401")
    void goodsCreateWithInvalidToken() throws Exception {
        when(jwtUtil.parseUsername("bad-token")).thenThrow(new RuntimeException("invalid token"));

        MvcResult result = mockMvc.perform(post("/api/v1/goods")
                        .header("Authorization", "Bearer bad-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"test\",\"price\":9.9}"))
                .andExpect(status().isUnauthorized()).andReturn();

        expectCode(result, 401);
    }

    @Test
    @DisplayName("正常：带 Token 发布商品成功，且以当前登录用户为卖家")
    void goodsCreateSuccess() throws Exception {
        when(goodsService.create(eq("zhangsan"), any())).thenReturn(new com.example.cruddemo3.entity.Goods());

        MvcResult result = mockMvc.perform(post("/api/v1/goods")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"接口测试商品\",\"price\":9.9,\"tagNames\":[\"数码\"]}"))
                .andExpect(status().isOk()).andReturn();

        expectCode(result, 200);
        verify(goodsService).create(eq("zhangsan"), any());
    }

    @Test
    @DisplayName("异常：发布商品价格非法 -> 400 字段级提示")
    void goodsCreateInvalidPrice() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/goods")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"test\",\"price\":-1}"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 400);
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("价格必须大于0"));
    }

    @Test
    @DisplayName("异常：更新他人商品 -> 业务码 1006")
    void goodsUpdateForbidden() throws Exception {
        doThrow(new BusinessException(ErrorCode.GOODS_NO_PERMISSION, "无权操作他人发布的商品"))
                .when(goodsService).update(eq("zhangsan"), eq(1L), any());

        MvcResult result = mockMvc.perform(put("/api/v1/goods/1")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"hack\",\"price\":1}"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, ErrorCode.GOODS_NO_PERMISSION);
        assertEquals("无权操作他人发布的商品", body.path("msg").asText());
    }

    @Test
    @DisplayName("正常：带 Token 删除商品成功")
    void goodsDeleteSuccess() throws Exception {
        MvcResult result = mockMvc.perform(delete("/api/v1/goods/1").header("Authorization", bearer()))
                .andExpect(status().isOk()).andReturn();

        expectCode(result, 200);
        verify(goodsService).delete("zhangsan", 1L);
    }

    // ==================== 用户与 @Phone 参数校验 ====================

    @Test
    @DisplayName("正常：修改手机号（合法手机号）")
    void updatePhoneSuccess() throws Exception {
        when(userService.findByUsername("zhangsan")).thenReturn(currentUser());

        MvcResult result = mockMvc.perform(put("/api/v1/users/me/phone")
                        .header("Authorization", bearer())
                        .param("phone", "13912345678"))
                .andExpect(status().isOk()).andReturn();

        expectCode(result, 200);
        verify(userService).updatePhone(1L, "13912345678");
    }

    @Test
    @DisplayName("异常：方法参数 @Phone 校验失败 -> 400“手机号格式不正确”")
    void updatePhoneInvalid() throws Exception {
        MvcResult result = mockMvc.perform(put("/api/v1/users/me/phone")
                        .header("Authorization", bearer())
                        .param("phone", "12345678901"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 400);
        assertEquals("手机号格式不正确", body.path("msg").asText());
    }

    @Test
    @DisplayName("校验：@Phone(message=...) 支持自定义失败提示")
    void phoneCustomMessage() {
        PhoneBean bean = new PhoneBean("12345678901");
        Set<ConstraintViolation<PhoneBean>> violations = validator.validate(bean);
        assertEquals(1, violations.size());
        assertEquals("这里写自定义提示", violations.iterator().next().getMessage());
    }

    /** 仅用于验证 @Phone 的 message 属性可自定义 */
    private static class PhoneBean {
        @Phone(message = "这里写自定义提示")
        private final String phone;

        PhoneBean(String phone) {
            this.phone = phone;
        }
    }

    // ==================== 订单接口 ====================

    @Test
    @DisplayName("正常：下单成功")
    void orderCreateSuccess() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setGoodsId(1L);
        when(orderService.create(eq("zhangsan"), any())).thenReturn(order);

        MvcResult result = mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goodsId\":1}"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 200);
        assertEquals(1, body.path("data").path("id").asInt());
    }

    @Test
    @DisplayName("异常：购买自己发布的商品 -> 业务码 1007")
    void orderBuyOwnGoods() throws Exception {
        doThrow(new BusinessException(ErrorCode.CANNOT_BUY_OWN_GOODS, "不能购买自己发布的商品"))
                .when(orderService).create(eq("zhangsan"), any());

        MvcResult result = mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goodsId\":1}"))
                .andExpect(status().isOk()).andReturn();

        expectCode(result, ErrorCode.CANNOT_BUY_OWN_GOODS);
    }

    @Test
    @DisplayName("异常：订单缺少 goodsId -> 400 字段级提示")
    void orderMissingGoodsId() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 400);
        org.junit.jupiter.api.Assertions.assertTrue(body.path("msg").asText().contains("goodsId"));
    }

    @Test
    @DisplayName("正常：查询我的订单")
    void myOrdersSuccess() throws Exception {
        when(orderService.listMyOrders("zhangsan")).thenReturn(List.of(new Order()));

        MvcResult result = mockMvc.perform(get("/api/v1/orders/me").header("Authorization", bearer()))
                .andExpect(status().isOk()).andReturn();

        expectCode(result, 200);
    }

    // ==================== 系统错误与 CORS ====================

    @Test
    @DisplayName("异常：系统错误统一兜底 500，不暴露内部堆栈/细节")
    void systemErrorFallback() throws Exception {
        when(goodsService.page(any(GoodsQueryRequest.class)))
                .thenThrow(new RuntimeException("SECRET_DB_CONNECTION_DETAIL_SHOULD_NOT_LEAK"));

        MvcResult result = mockMvc.perform(get("/api/v1/goods"))
                .andExpect(status().isOk()).andReturn();

        JsonNode body = expectCode(result, 500);
        assertEquals("系统繁忙，请稍后重试", body.path("msg").asText());
        assertFalse(new String(result.getResponse().getContentAsByteArray(), java.nio.charset.StandardCharsets.UTF_8)
                .contains("SECRET_DB_CONNECTION_DETAIL_SHOULD_NOT_LEAK"));
    }

    @Test
    @DisplayName("正常：CORS 预检放行且返回允许的来源/方法/请求头/Cookie")
    void corsPreflight() throws Exception {
        mockMvc.perform(options("/api/v1/goods")
                        .header("Origin", "http://127.0.0.1:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(header().string("Access-Control-Allow-Methods",
                        org.hamcrest.Matchers.containsString("POST")));
    }
}
