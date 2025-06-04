-- 创建数据库
CREATE DATABASE IF NOT EXISTS zhihu_clone DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE zhihu_clone;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
  -- 登录信息
  `username` VARCHAR(64) NOT NULL COMMENT '用户名（唯一）',
  `password` CHAR(60) NOT NULL COMMENT '密码（加密存储）',
  `phone` CHAR(11) NOT NULL default '' COMMENT '手机号（国内11位）',
  `email` VARCHAR(100) NOT NULL default '' COMMENT '邮箱（唯一）',
  -- 账号信息
  `nickname` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '显示昵称',
  `photo` VARCHAR(256) NOT NULL DEFAULT 'https://zlisten-1323337406.cos.ap-beijing.myqcloud.com/default.jpg' COMMENT '头像URL',
  `gender` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女 3-其他',
  `birthdate` DATE NULL COMMENT '出生日期',
  `role` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户角色：0-普通 1-VIP 2-管理员 3-超级管理员',
  `status` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '账户状态：0-未激活 1-正常 2-封禁 3-注销 4-永久封禁',
  `vip_expire_time` TIMESTAMP NULL COMMENT 'VIP 过期时间',
  -- 增加字段:地域信息
  `country` VARCHAR(50) NOT NULL DEFAULT '中国' COMMENT '国家（默认中国）',
  `province` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '省份',
  `city` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '城市',
  -- 个人简介
  `profile` TEXT COMMENT '个人简介',
  -- 增加字段:教育信息
  `education_level` ENUM('junior', 'high_school', 'bachelor', 'master', 'phd', 'other') NOT NULL DEFAULT 'other' COMMENT '学历：初中，高中，本科，硕士，博士，其他',
  `school_name` VARCHAR(128) NOT NULL DEFAULT '' COMMENT '院校',
  `major` VARCHAR(128) NOT NULL DEFAULT '' COMMENT '专业',
  -- 增加字段: 工作信息
  `industry` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '行业（如互联网、金融、教育等）',
  `position` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '职位',
  `company` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '公司名称',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-已删除',
  -- 增加字段:粉丝数量,关注数量
  `followers_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '粉丝数量',
  `following_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '关注数量',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `idx_username` (`username`),
  UNIQUE INDEX `idx_email` (`email`),
  UNIQUE INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表';

-- 问题表
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `title` VARCHAR(255) NOT NULL COMMENT '问题标题',
  `description` TEXT NOT NULL COMMENT '问题描述',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '提问用户ID',
  `nickname` VARCHAR(64) NOT NULL COMMENT '提问用户昵称',
  `photo` VARCHAR(256) NOT NULL DEFAULT 'https://zlisten-1323337406.cos.ap-beijing.myqcloud.com/default.jpg' COMMENT '提问用户头像URL',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提问时间',
  `view_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `answer_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '回答数',
  `follow_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '关注人数',
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问题表';

-- 回答表
DROP TABLE IF EXISTS `answer`;
CREATE TABLE `answer` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '回答ID',
  `question_id` BIGINT UNSIGNED NOT NULL COMMENT '问题ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '回答用户ID',
  `nickname` VARCHAR(64) NOT NULL COMMENT '回答用户昵称',
  `photo` VARCHAR(256) NOT NULL DEFAULT '' COMMENT '回答用户头像URL',
  `content` TEXT NOT NULL COMMENT '回答内容',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回答时间',
  `is_markdown` TINYINT(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否为Markdown格式：0-否, 1-是',
  `markdown_content` TEXT COMMENT 'Markdown内容（如果是Markdown格式）',
  `collect_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '收藏数',
  `like_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '评论数',
  PRIMARY KEY (`id`),
  INDEX `idx_question_id` (`question_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='回答表';

-- 插入测试数据：创建一个测试用户（密码：123456）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`)
VALUES ('test', '$2a$10$X8/RzWVuYDgMyw3d4OqLK.LXy8zJ9.S7T1fZCGenn7aQG0bz3h.lG', '测试用户', 'test@example.com');
