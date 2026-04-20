/*
 Navicat Premium Dump SQL

 Source Server         : MySQL
 Source Server Type    : MySQL
 Source Server Version : 80404 (8.4.4)
 Source Host           : localhost:3306
 Source Schema         : server_manage

 Target Server Type    : MySQL
 Target Server Version : 80404 (8.4.4)
 File Encoding         : 65001

 Date: 10/04/2026 15:40:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_device
-- ----------------------------
DROP TABLE IF EXISTS `t_device`;
CREATE TABLE `t_device`  (
  `device_id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '设备主键ID（自增）',
  `device_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备名称（如：浪潮英政服务器）',
  `sn_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备SN码（唯一标识，单台设备唯一）',
  `params` json NOT NULL COMMENT '设备配置参数（JSON数组格式，[\"1.xxx\",\"2.xxx\"...]，保证前端按序号换行）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '设备状态（0-在库 1-已领用）',
  `location` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '当前所在位置（冗余字段，便于快速查询）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（入库时间）',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动更新）',
  PRIMARY KEY (`device_id`) USING BTREE,
  UNIQUE INDEX `uk_sn_code`(`sn_code` ASC) USING BTREE,
  INDEX `idx_device_name`(`device_name` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务器设备基础信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_device_apply
-- ----------------------------
DROP TABLE IF EXISTS `t_device_apply`;
CREATE TABLE `t_device_apply`  (
  `apply_id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '领用申请主键ID（自增）',
  `unit_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '领用单位名称',
  `contact_person` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '领用联系人',
  `contact_phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系方式（手机号）',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '领用事由',
  `pre_location` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '领用前位置',
  `post_location` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '领用后位置',
  `device_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备名称（冗余存储）',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '领用数量',
  `config_params` json NULL COMMENT '设备配置参数（JSON数组格式，冗余存储领用当时的配置）',
  `serial_numbers` json NOT NULL COMMENT '设备序列号数组（JSON格式，如[\"SN001\",\"SN002\"]）',
  `asset_owner_sign` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '服务器资产所有单位负责人签字',
  `apply_unit_owner_sign` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '服务器领用单位负责人签字',
  `receiver_sign` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '设备领用人签字（存储电子签图片路径，如：/uploads/sign/xxx.png）',
  `apply_image_base64` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '申请导入图片Base64内容',
  `apply_image_content_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '申请导入图片MIME类型',
  `apply_image_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '申请导入图片文件名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`apply_id`) USING BTREE,
  INDEX `idx_unit_name`(`unit_name` ASC) USING BTREE,
  INDEX `idx_contact_person`(`contact_person` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务器设备领用申请表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
