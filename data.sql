-- ========================
-- 1. 用户表（升级版）
-- ========================
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID，自增主键',
  `openid` varchar(64) DEFAULT NULL COMMENT '微信openid，用于微信登录',
  `username` varchar(50) DEFAULT NULL COMMENT '账号（非微信登录）',
  `password` varchar(100) DEFAULT NULL COMMENT '密码，加密存储',
  `nickname` varchar(32) NOT NULL COMMENT '昵称',
  `real_name` varchar(32) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(11) DEFAULT NULL COMMENT '手机号，唯一',
  `avatar_url` varchar(256) DEFAULT NULL COMMENT '头像URL',
  `community_id` bigint DEFAULT NULL COMMENT '所属社区ID，关联社区表',
  `role` tinyint NOT NULL DEFAULT 0 COMMENT '角色：0居民 1志愿者 2社区管理员 3平台管理员',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号，唯一',
  `volunteer_status` tinyint DEFAULT 0 COMMENT '志愿者认证状态：0未认证 1认证中 2已认证',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_id_card` (`id_card`),
  KEY `idx_community_id` (`community_id`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================
-- 2. 志愿活动表
-- ========================
CREATE TABLE volunteer_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID，自增主键',
    title VARCHAR(100) COMMENT '活动标题',
    content TEXT COMMENT '活动内容描述',
    cover_img VARCHAR(255) COMMENT '封面图片URL',
    location VARCHAR(255) COMMENT '活动地点',
    start_time DATETIME COMMENT '活动开始时间',
    end_time DATETIME COMMENT '活动结束时间',
    max_people INT COMMENT '最大参与人数',
    creator_id BIGINT COMMENT '创建者用户ID',
    category_id BIGINT COMMENT '分类ID，关联category表',
    status TINYINT COMMENT '活动状态：0招募中 1进行中 2已结束',
    create_time DATETIME COMMENT '创建时间',

    INDEX idx_creator_id (creator_id),
    INDEX idx_category_id (category_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动表';

-- ========================
-- 3. 志愿报名表
-- ========================
CREATE TABLE volunteer_signup (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名记录ID，自增主键',
    activity_id BIGINT COMMENT '活动ID',
    user_id BIGINT COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '报名状态：0已报名 1已签到 2已取消',
    create_time DATETIME COMMENT '报名时间',

    UNIQUE KEY uk_user_activity (user_id, activity_id),
    INDEX idx_activity_id (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿报名表';

-- ========================
-- 4. 失物招领表
-- ========================
CREATE TABLE lost_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '失物ID，自增主键',
    title VARCHAR(100) COMMENT '标题',
    description TEXT COMMENT '描述',
    image VARCHAR(255) COMMENT '图片URL',
    location VARCHAR(255) COMMENT '丢失/拾到地点',
    type TINYINT COMMENT '类型：0丢失 1拾到',
    status TINYINT DEFAULT 0 COMMENT '状态：0待认领 1已认领 2已过期',
    user_id BIGINT COMMENT '发布者用户ID',
    claimer_id BIGINT COMMENT '认领者用户ID',
    phone VARCHAR(20) COMMENT '联系电话',
    contact VARCHAR(100) COMMENT '其他联系方式',
    create_time DATETIME COMMENT '发布时间',

    INDEX idx_user_id (user_id),
    INDEX idx_claimer_id (claimer_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领表';

-- ========================
-- 5. 帖子表
-- ========================
CREATE TABLE post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID，自增主键',
    user_id BIGINT COMMENT '发布用户ID',
    title VARCHAR(100) COMMENT '帖子标题',
    content TEXT COMMENT '帖子内容',
    category_id BIGINT COMMENT '分类ID，关联category表',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    create_time DATETIME COMMENT '发布时间',
    is_top TINYINT DEFAULT 0 comment  '是否置顶帖子，1为置顶， 0为不置顶，只有管理员能够设置是否置顶',

    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    -- 为 category_id 添加索引
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- ========================
-- 6. 评论表
-- ========================
CREATE TABLE comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID，自增主键',
    post_id BIGINT COMMENT '所属帖子ID',
    user_id BIGINT COMMENT '评论用户ID',
    content TEXT COMMENT '评论内容',
    parent_id BIGINT DEFAULT NULL COMMENT '父评论ID，用于回复',
    create_time DATETIME COMMENT '评论时间',

    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ========================
-- 7. 点赞表
-- ========================
CREATE TABLE post_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞记录ID，自增主键',
    user_id BIGINT COMMENT '点赞用户ID',
    post_id BIGINT COMMENT '被点赞帖子ID',
    create_time DATETIME COMMENT '点赞时间',

    UNIQUE KEY uk_user_post (user_id, post_id),
    INDEX idx_post_id (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- ========================
-- 8. 分类表（新增）
-- ========================
CREATE TABLE category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID，自增主键',
    name VARCHAR(50) NOT NULL COMMENT '分类名称，如：建议、求助、社区清洁等',
    sort_order INT DEFAULT 0 COMMENT '排序顺序，数值越小越靠前',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_name (name) COMMENT '分类名称唯一'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用分类表';
-- ========================
-- 测试数据（保持不变）
-- ========================

INSERT INTO category (name, type, sort_order)
VALUES
('社区建议', 1, 1),
('求助帮忙', 1, 2),
('社区清洁', 1, 3),
('活动通知', 1, 4),
('文明宣传', 1, 5),
('环保活动', 2, 1),
('敬老服务', 2, 2),
('助学帮扶', 2, 3),
('疫情防控', 2, 4),
('便民服务', 2, 5);


INSERT INTO user (openid, username, password, nickname, real_name, phone, avatar_url, community_id, role, id_card, volunteer_status)
VALUES
('o123456789', 'user001', 'e10adc3949ba59abbe56e057f20f883e', '张三', '张三', '13800138001', 'https://images.pexels.com/photos/100582/pexels-photo-100582.jpeg', 1, 0, '110101199001011234', 0),
('o123456790', 'user002', 'e10adc3949ba59abbe56e057f20f883e', '李四', '李四', '13800138002', 'https://images.pexels.com/photos/101292/pexels-photo-101292.jpeg', 1, 1, '110101199002022345', 2),
('o123456791', 'user003', 'e10adc3949ba59abbe56e057f20f883e', '王管理员', '王五', '13800138003', 'https://images.pexels.com/photos/102583/pexels-photo-102583.jpeg', 1, 2, '110101198003033456', 0),
('o123456792', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '平台管理员', '赵六', '13800138004', 'https://images.pexels.com/photos/102771/pexels-photo-102771.jpeg', 1, 3, '110101197004044567', 0);


INSERT INTO lost_item (title, description, image, location, type, status, user_id, claimer_id, phone, contact)
VALUES
('丢失苹果耳机', '白色AirPods，在小区广场丢失', 'https://images.pexels.com/photos/5081497/pexels-photo-5081497.jpeg', '中心广场', 0, 0, 1, NULL, '13800138001', '微信：zhangsan'),
('拾到身份证', '姓名李四，身份证号开头110', 'https://images.pexels.com/photos/5490915/pexels-photo-5490915.jpeg', '2号楼楼下', 1, 0, 2, NULL, '13800138002', '微信：lisi');




INSERT INTO volunteer_activity (title, content, cover_img, location, start_time, end_time, max_people, creator_id, category_id, status, audit_status, audit_remark, auditor_id)
VALUES
('小区环保清洁活动', '清理楼道、绿化带垃圾，宣传垃圾分类', 'https://images.pexels.com/photos/1366957/pexels-photo-1366957.jpeg', 'A区花园', '2025-12-20 09:00:00', '2025-12-20 11:00:00', 20, 3, 6, 0, 1, '已通过', 3),
('敬老院慰问服务', '为老人表演节目、打扫房间、聊天陪伴', 'https://images.pexels.com/photos/5668858/pexels-photo-5668858.jpeg', '社区敬老院', '2025-12-25 14:00:00', '2025-12-25 16:30:00', 15, 3, 7, 0, 1, '已通过', 3);


INSERT INTO post (user_id, title, content, category_id, view_count, like_count, comment_count, is_top)
VALUES
(1, '小区垃圾桶摆放建议', '希望物业能调整垃圾桶位置，方便居民投放。', 1, 120, 0, 0, 0),
(2, '家中老人需要帮忙代购药品', '行动不便，求邻居帮忙代购常用药。', 2, 85, 0, 0, 0),
(3, '本周六社区大扫除通知', '请各位居民积极参与，共同维护环境。', 3, 300, 0, 0, 1),
(1, '文明养犬宣传', '遛狗请牵绳，及时清理粪便，共建文明社区。', 5, 180, 0, 0, 0);
