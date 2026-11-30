package com.example.cruddemo3.common;

/**
 * 业务错误码约定：
 * 200 成功；400 参数校验/绑定错误；401 未登录或 Token 无效；
 * 500 系统错误（统一兜底）；1001 起为业务错误。
 */
public final class ErrorCode {

    private ErrorCode() {
    }

    /** 用户不存在 */
    public static final int USER_NOT_FOUND = 1001;
    /** 用户名已存在 */
    public static final int USERNAME_EXISTS = 1002;
    /** 手机号已存在 */
    public static final int PHONE_EXISTS = 1003;
    /** 商品不存在 */
    public static final int GOODS_NOT_FOUND = 1004;
    /** 商品已售出或已下架 */
    public static final int GOODS_NOT_ON_SALE = 1005;
    /** 无权操作该商品 */
    public static final int GOODS_NO_PERMISSION = 1006;
    /** 不能购买自己发布的商品 */
    public static final int CANNOT_BUY_OWN_GOODS = 1007;
    /** 用户名或密码错误 */
    public static final int LOGIN_FAILED = 1008;
}
