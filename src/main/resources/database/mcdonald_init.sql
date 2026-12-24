-- ============================================================================
-- McDonald 点餐系统 建表 + 初始化数据
-- 环境：MySQL 5.5+ / InnoDB / utf8mb4
-- 执行：SQLyog SQL 窗口粘贴 -> 执行全部(Ctrl+Enter)
-- 说明：脚本自带 USE，无需手动选中左侧库
-- 注意：create_time/update_time 不使用 DB 端 DEFAULT CURRENT_TIMESTAMP
--       （MySQL 5.6.5 以下报 Error 1067），改由应用层统一填充
-- ============================================================================

USE `mcdonald`;

SET NAMES utf8mb4;

-- 建表顺序：先删子表再删父表（虽未建物理外键，保持顺序便于以后加约束）
DROP TABLE IF EXISTS `t_order_detail`;
DROP TABLE IF EXISTS `t_order`;
DROP TABLE IF EXISTS `t_menu`;
DROP TABLE IF EXISTS `t_user`;

-- ---------------------------------------------------------------------------
-- 1. 用户表
-- ---------------------------------------------------------------------------
CREATE TABLE `t_user` (
                          `id`          BIGINT        NOT NULL AUTO_INCREMENT       COMMENT '主键ID',
                          `username`    VARCHAR(50)   NOT NULL                      COMMENT '昵称',
                          `password`    VARCHAR(100)  NOT NULL                      COMMENT '密码，明文存储（教学演示用）',
                          `phone`       VARCHAR(20)   NOT NULL                      COMMENT '手机号，登录账号',
                          `email`       VARCHAR(100)  DEFAULT NULL                  COMMENT '邮箱',
                          `avatar`      VARCHAR(255)  DEFAULT NULL                  COMMENT '头像URL',
                          `gender`      TINYINT       NOT NULL DEFAULT 0            COMMENT '性别 0未知 1男 2女',
                          `address`     VARCHAR(255)  DEFAULT NULL                  COMMENT '默认收货地址',
                          `balance`     DECIMAL(10,2) NOT NULL DEFAULT 0.00         COMMENT '账户余额',
                          `points`      INT           NOT NULL DEFAULT 0            COMMENT '积分',
                          `create_time` DATETIME      NOT NULL                      COMMENT '创建时间',
                          `update_time` DATETIME      NOT NULL                      COMMENT '更新时间',
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_phone` (`phone`),
                          KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ---------------------------------------------------------------------------
-- 2. 菜单(商品)表
-- ---------------------------------------------------------------------------
CREATE TABLE `t_menu` (
                          `id`             BIGINT        NOT NULL AUTO_INCREMENT    COMMENT '主键ID',
                          `name`           VARCHAR(100)  NOT NULL                   COMMENT '商品名称',
                          `category`       VARCHAR(30)   NOT NULL                   COMMENT '分类：汉堡/小食/饮料/甜品/套餐/早餐',
                          `description`    VARCHAR(255)  DEFAULT NULL               COMMENT '商品描述',
                          `price`          DECIMAL(10,2) NOT NULL                   COMMENT '售价',
                          `image`          VARCHAR(255)  DEFAULT NULL               COMMENT '图片URL',
                          `stock`          INT           NOT NULL DEFAULT 0         COMMENT '库存',
                          `sales`          INT           NOT NULL DEFAULT 0         COMMENT '累计销量',
                          `is_combo`       TINYINT       NOT NULL DEFAULT 0         COMMENT '0单品 1套餐',
                          `status`         TINYINT       NOT NULL DEFAULT 1         COMMENT '0下架 1上架',
                          `sort`           INT           NOT NULL DEFAULT 0         COMMENT '排序，值越小越靠前',
                          `create_time`    DATETIME      NOT NULL                   COMMENT '创建时间',
                          `update_time`    DATETIME      NOT NULL                   COMMENT '更新时间',
                          PRIMARY KEY (`id`),
                          KEY `idx_category_status` (`category`, `status`),
                          KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单表';

-- ---------------------------------------------------------------------------
-- 3. 订单表
--    注意：ORDER 是 MySQL 保留字，表名用 t_order 且必须带反引号
-- ---------------------------------------------------------------------------
CREATE TABLE `t_order` (
                           `id`              BIGINT        NOT NULL AUTO_INCREMENT   COMMENT '主键ID',
                           `order_no`        VARCHAR(32)   NOT NULL                  COMMENT '订单号，业务唯一',
                           `user_id`         BIGINT        NOT NULL                  COMMENT '下单用户ID',
                           `order_type`      TINYINT       NOT NULL DEFAULT 1        COMMENT '1到店自取 2外送',
                           `total_amount`    DECIMAL(10,2) NOT NULL DEFAULT 0.00     COMMENT '商品总额',
                           `delivery_fee`    DECIMAL(10,2) NOT NULL DEFAULT 0.00     COMMENT '配送费',
                           `pay_amount`      DECIMAL(10,2) NOT NULL DEFAULT 0.00     COMMENT '实付金额=总额+配送费',
                           `status`          TINYINT       NOT NULL DEFAULT 0        COMMENT '0待付款 1已付款 2制作中 3待取餐/配送中 4已完成 5已取消',
                           `finish_time`     DATETIME      DEFAULT NULL              COMMENT '完成时间',
                           `receiver_name`   VARCHAR(50)   DEFAULT NULL              COMMENT '收货人姓名(下单快照)',
                           `receiver_phone`  VARCHAR(20)   DEFAULT NULL              COMMENT '收货人手机(下单快照)',
                           `address`         VARCHAR(255)  DEFAULT NULL              COMMENT '收货地址(下单快照)',
                           `remark`          VARCHAR(255)  DEFAULT NULL              COMMENT '备注，如：去冰、不要酱',
                           `create_time`     DATETIME      NOT NULL                  COMMENT '创建时间',
                           `update_time`     DATETIME      NOT NULL                  COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_order_no` (`order_no`),
                           KEY `idx_user_status` (`user_id`, `status`),
                           KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- ---------------------------------------------------------------------------
-- 4. 订单明细表（关键：菜单名称/单价为下单时快照，不随改价变化）
--    明细只追加不修改，故不需要 update_time
-- ---------------------------------------------------------------------------
CREATE TABLE `t_order_detail` (
                                  `id`          BIGINT        NOT NULL AUTO_INCREMENT       COMMENT '主键ID',
                                  `order_id`    BIGINT        NOT NULL                      COMMENT '订单ID',
                                  `order_no`    VARCHAR(32)   NOT NULL                      COMMENT '订单号，冗余便于直查',
                                  `menu_id`     BIGINT        NOT NULL                      COMMENT '商品ID',
                                  `menu_name`   VARCHAR(100)  NOT NULL                      COMMENT '商品名称快照',
                                  `image`       VARCHAR(255)  DEFAULT NULL                  COMMENT '商品图片快照',
                                  `price`       DECIMAL(10,2) NOT NULL                      COMMENT '下单时单价快照',
                                  `quantity`    INT           NOT NULL DEFAULT 1            COMMENT '数量',
                                  `amount`      DECIMAL(10,2) NOT NULL                      COMMENT '小计=单价*数量',
                                  `create_time` DATETIME      NOT NULL                      COMMENT '创建时间',
                                  PRIMARY KEY (`id`),
                                  KEY `idx_order_id` (`order_id`),
                                  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单明细表';

-- ===========================================================================
-- 初始化数据
-- ===========================================================================

-- 用户（password 明文存储，仅用于教学演示；生产环境必须改为哈希）
INSERT INTO `t_user` (`id`, `username`, `password`, `phone`, `email`, `gender`, `address`, `balance`, `points`, `create_time`, `update_time`) VALUES
                                                                                                                                                  (1, '张三', '123456', '13800138000', 'zhangsan@example.com', 1, '北京市朝阳区建国路88号', 200.00, 120, '2026-11-01 09:00:00', '2026-11-16 11:00:00'),
                                                                                                                                                  (2, '李四', '123456', '13900139001', 'lisi@example.com',     2, '北京市海淀区中关村大街1号', 50.00,  30, '2026-11-05 14:20:00', '2026-11-16 12:00:00'),
                                                                                                                                                  (3, '王五', '123456', '13700137002', 'wangwu@example.com',   1, '上海市浦东新区世纪大道100号', 0.00,   0, '2026-11-15 20:30:00', '2026-11-16 12:30:00');

-- 菜单（显式指定 id，便于订单明细引用）
INSERT INTO `t_menu` (`id`, `name`, `category`, `description`, `price`, `image`, `stock`, `sales`, `is_combo`, `sort`, `create_time`, `update_time`) VALUES
                                                                                                                                                                           (1,  '巨无霸',         '汉堡', '双层牛肉夹芝士与生菜，经典之选',       32.00, '/img/menu/big-mac.png',        100, 520, 0, 1,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (2,  '麦辣鸡腿堡',     '汉堡', '香辣鸡腿肉，外酥里嫩',                 24.50, '/img/menu/spicy-chicken.png',  100, 610, 0, 2,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (3,  '板烧鸡腿堡',     '汉堡', '整块鸡腿肉铁板煎制，不添加调味料',     27.00, '/img/menu/grilled.png',        100, 330, 0, 3,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (4,  '双层鳕鱼堡',     '汉堡', '两块鳕鱼排搭配塔塔酱',                 25.00, '/img/menu/fish.png',            80, 210, 0, 4,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (5,  '薯条(大)',       '小食', '金黄酥脆，外脆内软',                   19.00, '/img/menu/fries-l.png',        200, 880, 0, 5,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (6,  '薯条(中)',       '小食', '经典中份薯条',                         15.00, '/img/menu/fries-m.png',        200, 760, 0, 6,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (7,  '麦乐鸡(5块)',    '小食', '搭配甜辣酱或烧烤酱',                   14.50, '/img/menu/nuggets.png',        150, 540, 0, 7,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (8,  '玉米杯(中)',     '小食', '甜玉米粒，清爽健康',                   12.00, '/img/menu/corn.png',           120, 190, 0, 8,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (9,  '可乐(中)',       '饮料', '加冰更爽口',                           12.00, '/img/menu/cola.png',           300, 990, 0, 9,  '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (10, '鲜萃咖啡(中)',   '饮料', '阿拉比卡豆现磨',                       13.00, '/img/menu/coffee.png',         200, 420, 0, 10, '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (11, '圆筒冰淇淋',     '甜品', '奶香浓郁，入口即化',                    8.00, '/img/menu/icecream.png',       300, 700, 0, 11, '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (12, '巧克力麦旋风',   '甜品', '冰淇淋拌巧克力酱',                     15.00, '/img/menu/mcflurry.png',       150, 360, 0, 12, '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (13, '巨无霸超值套餐', '套餐', '巨无霸+中薯+中可乐',                   45.00, '/img/menu/combo-bigmec.png',    90, 450, 1, 13, '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (14, '全家桶',         '套餐', '原味鸡6块+大薯2份+中可乐4杯',          89.00, '/img/menu/family.png',          40, 160, 1, 14, '2026-11-01 09:00:00', '2026-11-16 09:00:00'),
                                                                                                                                                                           (15, '全麦早餐套餐',   '早餐', '猪柳蛋麦满分+薯饼+鲜萃咖啡',           22.00, '/img/menu/breakfast.png',       100, 280, 1, 15, '2026-11-01 09:00:00', '2026-11-16 09:00:00');

-- 订单 1：已完成（张三，到店自取）
INSERT INTO `t_order` (`id`, `order_no`, `user_id`, `order_type`, `total_amount`, `delivery_fee`, `pay_amount`, `status`, `finish_time`, `remark`, `create_time`, `update_time`) VALUES
    (1, 'MC202611160001', 1, 1, 107.00, 0.00, 107.00, 4, '2026-11-16 11:52:00', '可乐少冰', '2026-11-16 11:25:00', '2026-11-16 11:52:00');

INSERT INTO `t_order_detail` (`order_id`, `order_no`, `menu_id`, `menu_name`, `image`, `price`, `quantity`, `amount`, `create_time`) VALUES
                                                                                                                                         (1, 'MC202611160001', 1,  '巨无霸',      '/img/menu/big-mac.png', 32.00, 2, 64.00, '2026-11-16 11:25:00'),
                                                                                                                                         (1, 'MC202611160001', 5,  '薯条(大)',    '/img/menu/fries-l.png', 19.00, 1, 19.00, '2026-11-16 11:25:00'),
                                                                                                                                         (1, 'MC202611160001', 9,  '可乐(中)',    '/img/menu/cola.png',    12.00, 2, 24.00, '2026-11-16 11:25:00');

-- 订单 2：制作中（李四，外送，含配送费）
INSERT INTO `t_order` (`id`, `order_no`, `user_id`, `order_type`, `total_amount`, `delivery_fee`, `pay_amount`, `status`, `receiver_name`, `receiver_phone`, `address`, `remark`, `create_time`, `update_time`) VALUES
    (2, 'MC202611160002', 2, 2, 39.00, 6.00, 45.00, 2, '李四', '13900139001', '北京市海淀区中关村大街1号', '尽快送达', '2026-11-16 12:00:00', '2026-11-16 12:05:00');

INSERT INTO `t_order_detail` (`order_id`, `order_no`, `menu_id`, `menu_name`, `image`, `price`, `quantity`, `amount`, `create_time`) VALUES
                                                                                                                                         (2, 'MC202611160002', 2, '麦辣鸡腿堡',  '/img/menu/spicy-chicken.png', 24.50, 1, 24.50, '2026-11-16 12:00:00'),
                                                                                                                                         (2, 'MC202611160002', 7, '麦乐鸡(5块)', '/img/menu/nuggets.png',       14.50, 1, 14.50, '2026-11-16 12:00:00');

-- 订单 3：待付款（王五，未支付）
INSERT INTO `t_order` (`id`, `order_no`, `user_id`, `order_type`, `total_amount`, `pay_amount`, `status`, `create_time`, `update_time`) VALUES
    (3, 'MC202611160003', 3, 1, 45.00, 45.00, 0, '2026-11-16 12:30:00', '2026-11-16 12:30:00');

INSERT INTO `t_order_detail` (`order_id`, `order_no`, `menu_id`, `menu_name`, `image`, `price`, `quantity`, `amount`, `create_time`) VALUES
    (3, 'MC202611160003', 13, '巨无霸超值套餐', '/img/menu/combo-bigmec.png', 45.00, 1, 45.00, '2026-11-16 12:30:00');