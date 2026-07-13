/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80043
 Source Host           : localhost:3306
 Source Schema         : mobile_app

 Target Server Type    : MySQL
 Target Server Version : 80043
 File Encoding         : 65001

 Date: 29/10/2025 11:50:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for alcohol_type_dict
-- ----------------------------
DROP TABLE IF EXISTS `alcohol_type_dict`;
CREATE TABLE `alcohol_type_dict`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '酒类名称',
  `type_category` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '酒类分类',
  `alcohol_content_range` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '酒精度范围',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `sort_order` int(0) NULL DEFAULT 0 COMMENT '排序顺序',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `type_name`(`type_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '酒类字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alcohol_type_dict
-- ----------------------------
INSERT INTO `alcohol_type_dict` VALUES (1, '啤酒', '发酵酒', '3-12%', 1, 1);
INSERT INTO `alcohol_type_dict` VALUES (2, '红酒', '发酵酒', '11-15%', 1, 2);
INSERT INTO `alcohol_type_dict` VALUES (3, '白酒', '蒸馏酒', '40-60%', 1, 3);
INSERT INTO `alcohol_type_dict` VALUES (4, '洋酒', '蒸馏酒', '35-50%', 1, 4);

-- ----------------------------
-- Table structure for drinking_sessions
-- ----------------------------
DROP TABLE IF EXISTS `drinking_sessions`;
CREATE TABLE `drinking_sessions`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话唯一标识',
  `end_reminder_time` datetime(0) NULL DEFAULT NULL COMMENT '结束提醒时间',
  `send_sms_to_escort` tinyint(1) NULL DEFAULT 0 COMMENT '是否发短信给紧急联系人',
  `emergency_contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '紧急联系人姓名',
  `emergency_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '紧急联系人电话',
  `friend_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '朋友类别(好友/同事/家人等)',
  `record_audio` tinyint(1) NULL DEFAULT 0 COMMENT '是否全程录音',
  `tomorrow_tasks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '明天重要事项',
  `start_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '开始喝酒位置',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime(0) NULL DEFAULT NULL COMMENT '结束时间',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否进行中',
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `user_id` bigint(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `session_id`(`session_id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_start_time`(`start_time`) USING BTREE,
  INDEX `idx_is_active`(`is_active`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `FKmut2ktl7u23r2xn3rhjb9x6ok`(`user_id`) USING BTREE,
  CONSTRAINT `FKmut2ktl7u23r2xn3rhjb9x6ok` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '喝酒会话主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of drinking_sessions
-- ----------------------------
INSERT INTO `drinking_sessions` VALUES (4, '7a39e3ac-aab1-4d33-bbde-897aa4bca99c', NULL, 0, 'ds', '13271321528', '好友', 0, '', '纬度:34.846716, 经度:113.748352', '2025-09-17 21:55:34', '2025-09-17 21:56:10', 0, '2025-09-17 21:55:34', '2025-09-20 14:17:26', 5);
INSERT INTO `drinking_sessions` VALUES (5, '4819544b-881c-4bb1-b549-3be588cdff8a', NULL, 0, 'ds', '13271321528', '好友', 0, '', '纬度:34.846605, 经度:113.748622', '2025-09-17 21:56:53', '2025-09-17 21:58:08', 0, '2025-09-17 21:56:52', '2025-09-20 14:17:26', 5);
INSERT INTO `drinking_sessions` VALUES (6, '54146c96-ca75-4ad3-bc08-83d6f8a165df', NULL, 0, 'ds', '13271321528', '同事', 0, '上班', '纬度:34.846450, 经度:113.748609', '2025-09-20 11:46:09', '2025-09-20 11:58:01', 0, '2025-09-20 11:46:08', '2025-09-20 14:17:26', 5);
INSERT INTO `drinking_sessions` VALUES (7, '0604573d-c097-4ad8-b0cc-a08b757fd7bb', NULL, 0, 'ds', '13271321528', '好友', 0, '', '纬度:34.846912, 经度:113.748445', '2025-09-20 11:58:22', '2025-09-20 12:00:34', 0, '2025-09-20 11:58:22', '2025-09-20 14:17:26', 5);
INSERT INTO `drinking_sessions` VALUES (8, '5496bd73-d1fa-450f-97bd-35e889caa25a', NULL, 0, '张床', '13271321528', '好友', 0, '', '位置获取失败，请手动输入', '2025-09-20 14:08:05', '2025-09-20 14:08:22', 0, '2025-09-20 14:08:05', '2025-09-20 14:08:21', 1);

-- ----------------------------
-- Table structure for emergency_contacts
-- ----------------------------
DROP TABLE IF EXISTS `emergency_contacts`;
CREATE TABLE `emergency_contacts`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户标识',
  `contact_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系人电话',
  `relationship` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关系(家人/朋友/同事等)',
  `is_primary` tinyint(1) NULL DEFAULT 0 COMMENT '是否为主要联系人',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_is_primary`(`is_primary`) USING BTREE,
  INDEX `idx_is_active`(`is_active`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '应急联系人表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for friend_category_dict
-- ----------------------------
DROP TABLE IF EXISTS `friend_category_dict`;
CREATE TABLE `friend_category_dict`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类别名称',
  `description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '类别描述',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用',
  `sort_order` int(0) NULL DEFAULT 0 COMMENT '排序顺序',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `category_name`(`category_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '朋友类别字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of friend_category_dict
-- ----------------------------
INSERT INTO `friend_category_dict` VALUES (1, '好友', '亲密朋友', 1, 1);
INSERT INTO `friend_category_dict` VALUES (2, '同事', '工作同事', 1, 2);
INSERT INTO `friend_category_dict` VALUES (3, '家人', '家庭成员', 1, 3);
INSERT INTO `friend_category_dict` VALUES (4, '同学', '同学关系', 1, 4);
INSERT INTO `friend_category_dict` VALUES (5, '客户', '商务客户', 1, 5);
INSERT INTO `friend_category_dict` VALUES (6, '邻居', '邻里关系', 1, 6);
INSERT INTO `friend_category_dict` VALUES (7, '其他', '其他关系', 1, 7);

-- ----------------------------
-- Table structure for session_alcohol_types
-- ----------------------------
DROP TABLE IF EXISTS `session_alcohol_types`;
CREATE TABLE `session_alcohol_types`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` bigint(0) NOT NULL COMMENT '会话ID(外键)',
  `alcohol_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '酒类类型',
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_alcohol_type`(`alcohol_type`) USING BTREE,
  CONSTRAINT `session_alcohol_types_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `drinking_sessions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会话酒类关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of session_alcohol_types
-- ----------------------------
INSERT INTO `session_alcohol_types` VALUES (6, 4, '啤酒', '2025-09-17 21:55:34');
INSERT INTO `session_alcohol_types` VALUES (7, 4, '红酒', '2025-09-17 21:55:34');
INSERT INTO `session_alcohol_types` VALUES (8, 5, '白酒', '2025-09-17 21:56:52');
INSERT INTO `session_alcohol_types` VALUES (9, 6, '白酒', '2025-09-20 11:46:08');
INSERT INTO `session_alcohol_types` VALUES (10, 6, '洋酒', '2025-09-20 11:46:08');
INSERT INTO `session_alcohol_types` VALUES (11, 6, '啤酒', '2025-09-20 11:46:08');
INSERT INTO `session_alcohol_types` VALUES (12, 7, '啤酒', '2025-09-20 11:58:22');
INSERT INTO `session_alcohol_types` VALUES (13, 7, '红酒', '2025-09-20 11:58:22');
INSERT INTO `session_alcohol_types` VALUES (14, 7, '白酒', '2025-09-20 11:58:22');
INSERT INTO `session_alcohol_types` VALUES (15, 8, '红酒', '2025-09-20 14:08:05');
INSERT INTO `session_alcohol_types` VALUES (16, 8, '啤酒', '2025-09-20 14:08:05');

-- ----------------------------
-- Table structure for session_companions
-- ----------------------------
DROP TABLE IF EXISTS `session_companions`;
CREATE TABLE `session_companions`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` bigint(0) NOT NULL COMMENT '会话ID(外键)',
  `companion_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '同伴姓名',
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_companion_name`(`companion_name`) USING BTREE,
  CONSTRAINT `session_companions_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `drinking_sessions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会话同伴关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of session_companions
-- ----------------------------
INSERT INTO `session_companions` VALUES (7, 4, '人', '2025-09-17 21:55:34');
INSERT INTO `session_companions` VALUES (8, 5, '土地', '2025-09-17 21:56:52');
INSERT INTO `session_companions` VALUES (9, 6, '老表', '2025-09-20 11:46:08');
INSERT INTO `session_companions` VALUES (10, 7, '老表', '2025-09-20 11:58:22');
INSERT INTO `session_companions` VALUES (11, 8, '张弛', '2025-09-20 14:08:05');

-- ----------------------------
-- Table structure for user_settings
-- ----------------------------
DROP TABLE IF EXISTS `user_settings`;
CREATE TABLE `user_settings`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户标识',
  `default_emergency_contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '默认紧急联系人',
  `default_emergency_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '默认紧急联系人电话',
  `default_friend_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '默认朋友类别',
  `default_alcohol_types` json NULL COMMENT '默认酒类偏好(JSON数组)',
  `notification_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用通知',
  `location_tracking_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用位置跟踪',
  `audio_recording_enabled` tinyint(1) NULL DEFAULT 0 COMMENT '是否启用录音',
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户设置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` enum('USER','ADMIN') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'USER',
  `enabled` tinyint(1) NULL DEFAULT 1,
  `created_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0),
  `last_login_at` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE,
  UNIQUE INDEX `email`(`email`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'xkx', '1010446583@qq.com', '$2a$10$.ijFnnboJ6yv2oJjNUFVZOJ73mS4vqsdMYWKKTfFy80TYUEzQs.VS', '', '', 'USER', 1, '2025-09-20 12:57:48', '2025-09-23 23:15:34', '2025-09-23 23:15:33');
INSERT INTO `users` VALUES (2, 'testuser', 'test@example.com', '$2a$10$ttqIh5HdV0cocLHoWqcojOY3zZStqsEyV.4211qLnuD70IyHU40Ve', NULL, NULL, 'USER', 1, '2025-09-20 13:54:38', '2025-09-20 13:54:38', NULL);
INSERT INTO `users` VALUES (3, 'testuser2', 'test2@example.com', '$2a$10$I8RLh0aduzf8Ss/YpAEP8uAdGjNW1Wl4O8YU5tL6QvqNIwQI.KHRi', '1234567890', 'Test User', 'USER', 1, '2025-09-20 13:54:45', '2025-09-20 13:54:45', NULL);
INSERT INTO `users` VALUES (4, 'xkx1', 'win_back98@163.com', '$2a$10$Rb59331yXo.4MEkX698P9.RGnJwnKGlTULKb7PY1ciaM/1Y0PH72q', '13271321528', 'fsf', 'USER', 1, '2025-09-20 13:57:33', '2025-09-20 14:18:32', '2025-09-20 14:18:32');
INSERT INTO `users` VALUES (5, 'system_default', 'system@default.com', '$2a$10$dXJ3SW6G7P2lHpOYs6z8.eVzQmLmyH8H8DXRR8mZVVNVD5r5lQ5Eq', NULL, 'System Default User', 'USER', 1, '2025-09-20 14:17:26', '2025-09-20 14:17:26', NULL);
