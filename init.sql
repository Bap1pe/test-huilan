-- ============================================================
-- cruddemo3 校园二手交易平台 建库建表脚本
-- 业务表：t_user（用户）/ t_goods（商品）/ t_tag（标签）/ t_goods_tag（商品-标签 多对多）/ t_order（订单）
-- 关联关系：
--   用户 1 -> N 商品（t_goods.user_id）
--   商品 N <-> N 标签（t_goods_tag 中间表）
--   用户 1 -> N 订单（t_order.buyer_id）
-- ============================================================

CREATE DATABASE IF NOT EXISTS cruddemo3_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cruddemo3_db;

-- 用户表（登录账号 + 手机号，用于 @Phone 校验演示）
CREATE TABLE IF NOT EXISTS t_user
(
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username   VARCHAR(50)  NOT NULL COMMENT '用户名（登录账号）',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 登录密码',
    phone      VARCHAR(11)  NOT NULL COMMENT '手机号（11位，13/14/15/17/18/19开头）',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 商品表（一个用户可发布多个商品：一对多）
CREATE TABLE IF NOT EXISTS t_goods
(
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    user_id     BIGINT        NOT NULL COMMENT '卖家用户ID（外键 t_user.id）',
    title       VARCHAR(100)  NOT NULL COMMENT '商品标题',
    description VARCHAR(500)  DEFAULT NULL COMMENT '商品描述',
    price       DECIMAL(10,2) NOT NULL COMMENT '价格（元）',
    status      TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0在售 1已售 2已下架',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (id),
    KEY idx_goods_user_id (user_id),
    KEY idx_goods_status_price (status, price),
    CONSTRAINT fk_goods_user FOREIGN KEY (user_id) REFERENCES t_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品表';

-- 标签表
CREATE TABLE IF NOT EXISTS t_tag
(
    id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    name VARCHAR(30) NOT NULL COMMENT '标签名称',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品标签表';

-- 商品-标签 中间表（多对多）
CREATE TABLE IF NOT EXISTS t_goods_tag
(
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    tag_id   BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (goods_id, tag_id),
    KEY idx_goods_tag_tag_id (tag_id),
    CONSTRAINT fk_gt_goods FOREIGN KEY (goods_id) REFERENCES t_goods (id),
    CONSTRAINT fk_gt_tag FOREIGN KEY (tag_id) REFERENCES t_tag (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品-标签关联表';

-- 订单表（一个买家可下多个订单：一对多）
CREATE TABLE IF NOT EXISTS t_order
(
    id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    buyer_id   BIGINT        NOT NULL COMMENT '买家用户ID（外键 t_user.id）',
    goods_id   BIGINT        NOT NULL COMMENT '商品ID（外键 t_goods.id）',
    amount     DECIMAL(10,2) NOT NULL COMMENT '成交金额',
    remark     VARCHAR(200)  DEFAULT NULL COMMENT '买家备注',
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (id),
    KEY idx_order_buyer_id (buyer_id),
    KEY idx_order_goods_id (goods_id),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES t_user (id),
    CONSTRAINT fk_order_goods FOREIGN KEY (goods_id) REFERENCES t_goods (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='订单表';

-- ============ 演示数据 ============
-- 初始密码统一为 123456（BCrypt 哈希）
INSERT INTO t_user (username, password, phone)
SELECT 'zhangsan', '$2a$10$Yu1XFS.Bd1BZS9vjUlTWKeQnVrC9PYsG0V/5/vn9FcfVWU8rH9Rve', '13812345678'
WHERE NOT EXISTS (SELECT 1 FROM t_user WHERE username = 'zhangsan');

INSERT INTO t_user (username, password, phone)
SELECT 'lisi', '$2a$10$Yu1XFS.Bd1BZS9vjUlTWKeQnVrC9PYsG0V/5/vn9FcfVWU8rH9Rve', '15987654321'
WHERE NOT EXISTS (SELECT 1 FROM t_user WHERE username = 'lisi');

INSERT INTO t_tag (name)
SELECT '教材' WHERE NOT EXISTS (SELECT 1 FROM t_tag WHERE name = '教材');
INSERT INTO t_tag (name)
SELECT '数码' WHERE NOT EXISTS (SELECT 1 FROM t_tag WHERE name = '数码');
INSERT INTO t_tag (name)
SELECT '生活用品' WHERE NOT EXISTS (SELECT 1 FROM t_tag WHERE name = '生活用品');
INSERT INTO t_tag (name)
SELECT '运动' WHERE NOT EXISTS (SELECT 1 FROM t_tag WHERE name = '运动');

INSERT INTO t_goods (user_id, title, description, price, status)
SELECT u.id, '高等数学第七版教材', '九成新，无笔记划线，考研可复用', 25.50, 0
FROM t_user u
WHERE u.username = 'zhangsan'
  AND NOT EXISTS (SELECT 1 FROM t_goods WHERE title = '高等数学第七版教材');

INSERT INTO t_goods (user_id, title, description, price, status)
SELECT u.id, '二手机械键盘 87键', '青轴，键帽完好，仅使用一学期', 128.00, 0
FROM t_user u
WHERE u.username = 'zhangsan'
  AND NOT EXISTS (SELECT 1 FROM t_goods WHERE title = '二手机械键盘 87键');

INSERT INTO t_goods (user_id, title, description, price, status)
SELECT u.id, '护眼台灯', 'LED 调光台灯，宿舍学习必备', 45.00, 0
FROM t_user u
WHERE u.username = 'lisi'
  AND NOT EXISTS (SELECT 1 FROM t_goods WHERE title = '护眼台灯');

INSERT INTO t_goods (user_id, title, description, price, status)
SELECT u.id, '篮球', '室外水泥地专用，气足', 60.00, 0
FROM t_user u
WHERE u.username = 'lisi'
  AND NOT EXISTS (SELECT 1 FROM t_goods WHERE title = '篮球');

-- 商品-标签关联
INSERT INTO t_goods_tag (goods_id, tag_id)
SELECT g.id, t.id FROM t_goods g, t_tag t
WHERE g.title = '高等数学第七版教材' AND t.name = '教材'
  AND NOT EXISTS (SELECT 1 FROM t_goods_tag WHERE goods_id = g.id AND tag_id = t.id);

INSERT INTO t_goods_tag (goods_id, tag_id)
SELECT g.id, t.id FROM t_goods g, t_tag t
WHERE g.title = '二手机械键盘 87键' AND t.name = '数码'
  AND NOT EXISTS (SELECT 1 FROM t_goods_tag WHERE goods_id = g.id AND tag_id = t.id);

INSERT INTO t_goods_tag (goods_id, tag_id)
SELECT g.id, t.id FROM t_goods g, t_tag t
WHERE g.title = '护眼台灯' AND t.name = '生活用品'
  AND NOT EXISTS (SELECT 1 FROM t_goods_tag WHERE goods_id = g.id AND tag_id = t.id);

INSERT INTO t_goods_tag (goods_id, tag_id)
SELECT g.id, t.id FROM t_goods g, t_tag t
WHERE g.title = '篮球' AND t.name = '运动'
  AND NOT EXISTS (SELECT 1 FROM t_goods_tag WHERE goods_id = g.id AND tag_id = t.id);
