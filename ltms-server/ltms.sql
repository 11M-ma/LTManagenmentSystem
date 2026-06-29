/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80044
 Source Host           : localhost:3306
 Source Schema         : ltms

 Target Server Type    : MySQL
 Target Server Version : 80044
 File Encoding         : 65001

 Date: 24/06/2026 17:00:18
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for chat_history
-- ----------------------------
DROP TABLE IF EXISTS `chat_history`;
CREATE TABLE `chat_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_id` bigint NOT NULL,
  `role` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_history
-- ----------------------------
INSERT INTO `chat_history` VALUES (1, 'mqrtdmjzzfwjgkgvlp', 2, 'user', '中通快递有多少未发货的', '2026-06-24 16:31:45');
INSERT INTO `chat_history` VALUES (2, 'mqrtdmjzzfwjgkgvlp', 2, 'assistant', '您没有权限查看其他公司的数据。', '2026-06-24 16:31:47');
INSERT INTO `chat_history` VALUES (3, 'mqrtdmjzzfwjgkgvlp', 2, 'user', '其他快递有多少未发货的', '2026-06-24 16:32:00');
INSERT INTO `chat_history` VALUES (4, 'mqrtdmjzzfwjgkgvlp', 2, 'assistant', '您没有权限查看其他公司的数据。如需了解贵公司顺丰速运的信息，我可以为您提供。', '2026-06-24 16:32:02');
INSERT INTO `chat_history` VALUES (5, 'mqrtdmjzzfwjgkgvlp', 2, 'user', '我们有多少未发货的', '2026-06-24 16:32:12');
INSERT INTO `chat_history` VALUES (6, 'mqrtdmjzzfwjgkgvlp', 2, 'assistant', '根据系统数据，您公司（顺丰速运）当前共有7个任务，其中**待发货为0个**。运输中3个，已送达4个。如果您需要了解运输中任务的具体情况或其他信息，可以继续提问。', '2026-06-24 16:32:16');

-- ----------------------------
-- Table structure for cost_config
-- ----------------------------
DROP TABLE IF EXISTS `cost_config`;
CREATE TABLE `cost_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `distance_rate` decimal(10, 4) NOT NULL,
  `weight_rate` decimal(10, 4) NOT NULL,
  `effective_from` date NOT NULL,
  `effective_to` date NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cost_config
-- ----------------------------
INSERT INTO `cost_config` VALUES (1, 2.0000, 1.0000, '2026-01-01', NULL, '2026-06-23 20:16:15', '2026-06-23 20:16:15');

-- ----------------------------
-- Table structure for driver
-- ----------------------------
DROP TABLE IF EXISTS `driver`;
CREATE TABLE `driver`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `license_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '空闲',
  `company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of driver
-- ----------------------------
INSERT INTO `driver` VALUES (1, '张建国', '13905310001', '370102197805120011', '运输中', '顺丰速运', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (2, '李卫东', '13905310002', '370103198203080015', '空闲', '顺丰速运', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (3, '王海涛', '13905310003', '370112198511200013', '空闲', '顺丰速运', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (4, '刘长河', '13905320004', '370203199006150019', '空闲', '顺丰速运', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (5, '陈永强', '13905320005', '370211198809220017', '空闲', '顺丰速运', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (6, '赵大龙', '13805160001', '320102198004100010', '空闲', '德邦物流', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (7, '孙志刚', '13805160002', '320103198507180012', '空闲', '德邦物流', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (8, '周德胜', '13805160003', '320111199203250018', '空闲', '德邦物流', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (9, '吴晓东', '13501010001', '110108199106200015', '空闲', '京东物流', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (10, '郑国华', '13501010002', '110105198910080011', '空闲', '京东物流', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (11, '钱小军', '13702110001', '310105199308120016', '运输中', '中通快递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (12, '蒋志强', '13702110002', '310107199512010013', '空闲', '中通快递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (13, '沈建国', '13605710001', '330102199411050012', '空闲', '圆通速递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (14, '韩大伟', '13605710002', '330103199608150014', '空闲', '圆通速递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (15, '杨光明', '13407550001', '440305199710220010', '空闲', '韵达速递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);
INSERT INTO `driver` VALUES (16, '马永胜', '13407550002', '440306199809180011', '空闲', '韵达速递', '2026-06-24 15:42:22', '2026-06-24 15:42:22', 0);

-- ----------------------------
-- Table structure for settlement
-- ----------------------------
DROP TABLE IF EXISTS `settlement`;
CREATE TABLE `settlement`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `settlement_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `task_id` bigint NOT NULL,
  `base_freight` decimal(10, 2) NULL DEFAULT 0.00,
  `distance_fee` decimal(10, 2) NULL DEFAULT 0.00,
  `weight_fee` decimal(10, 2) NULL DEFAULT 0.00,
  `total_amount` decimal(10, 2) NOT NULL,
  `settled` tinyint NULL DEFAULT 0,
  `settled_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_settlement_no`(`settlement_no`) USING BTREE,
  UNIQUE INDEX `uk_task_id`(`task_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of settlement
-- ----------------------------
INSERT INTO `settlement` VALUES (1, 'JS20260610001', 6, 500.00, 280.00, 300.00, 900.00, 1, '2026-06-24 10:46:47', '2026-06-24 10:23:13', '2026-06-24 10:23:13', 0);
INSERT INTO `settlement` VALUES (2, 'JS20260610002', 7, 500.00, 640.00, 4800.00, 5000.00, 1, NULL, '2026-06-24 10:23:13', '2026-06-24 10:23:13', 0);
INSERT INTO `settlement` VALUES (3, 'JS20260605001', 11, 800.00, 1040.00, 36000.00, 22800.00, 1, '2026-06-24 15:58:08', '2026-06-24 10:23:13', '2026-06-24 10:23:13', 0);
INSERT INTO `settlement` VALUES (4, 'JS20260612001', 17, 200.00, 340.00, 375.00, 700.00, 1, NULL, '2026-06-24 10:23:13', '2026-06-24 10:23:13', 0);
INSERT INTO `settlement` VALUES (5, 'JS2026062421958', 14, 200.00, 340.00, 200.00, 740.00, 0, NULL, '2026-06-24 15:32:02', '2026-06-24 15:32:02', 0);
INSERT INTO `settlement` VALUES (6, 'JS2026062469686', 1, 500.00, 4400.00, 500.00, 5400.00, 0, NULL, '2026-06-24 16:26:10', '2026-06-24 16:26:10', 0);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `status` tinyint NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$pXd2YPYzp.6UZ3TYHULBZ.28APZLBA2abJ6LtDs3RI.EtX0CAK/wm', '系统管理员', '13800000001', NULL, 'ADMIN', 1, '2026-06-23 20:16:15', '2026-06-23 20:16:15', 0);
INSERT INTO `sys_user` VALUES (2, 'company', '$2a$10$2yRB/IrtYqxDmFlQkFY3y.kALwOms/SMVRreMSMHYZXBjq/4eGbfm', '顺丰速运', '13800000002', NULL, 'COMPANY', 1, '2026-06-23 20:16:15', '2026-06-23 20:16:15', 0);
INSERT INTO `sys_user` VALUES (4, 'zhongtong', '$2a$10$2CSRz8tg4uJxKsDmuFJ5mOWL8C93lCYnUe54PCMpWIB.s9WpkLM02', '中通快递', '13800000003', NULL, 'COMPANY', 1, '2026-06-24 10:31:52', '2026-06-24 10:31:52', 0);

-- ----------------------------
-- Table structure for transport_status_log
-- ----------------------------
DROP TABLE IF EXISTS `transport_status_log`;
CREATE TABLE `transport_status_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `from_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `to_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `operator_id` bigint NULL DEFAULT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_id`(`task_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of transport_status_log
-- ----------------------------
INSERT INTO `transport_status_log` VALUES (1, 1, '待发货', '运输中', 2, NULL, '2026-06-24 15:29:18');
INSERT INTO `transport_status_log` VALUES (2, 14, '待发货', '运输中', 4, NULL, '2026-06-24 15:31:28');
INSERT INTO `transport_status_log` VALUES (3, 14, '运输中', '已送达', 4, NULL, '2026-06-24 15:31:54');
INSERT INTO `transport_status_log` VALUES (4, 16, '运输中', '已送达', 4, NULL, '2026-06-24 15:45:25');
INSERT INTO `transport_status_log` VALUES (5, 2, '待发货', '运输中', 2, NULL, '2026-06-24 15:57:36');
INSERT INTO `transport_status_log` VALUES (6, 3, '待发货', '运输中', 2, NULL, '2026-06-24 15:57:41');
INSERT INTO `transport_status_log` VALUES (7, 3, '运输中', '已送达', 2, NULL, '2026-06-24 15:57:43');
INSERT INTO `transport_status_log` VALUES (8, 15, '待发货', '运输中', 4, NULL, '2026-06-24 16:08:21');
INSERT INTO `transport_status_log` VALUES (9, 1, '运输中', '已送达', 2, NULL, '2026-06-24 16:16:26');

-- ----------------------------
-- Table structure for transport_task
-- ----------------------------
DROP TABLE IF EXISTS `transport_task`;
CREATE TABLE `transport_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `task_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `goods_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `goods_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '货物类型',
  `goods_weight` decimal(10, 2) NULL DEFAULT NULL,
  `from_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `to_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `transport_company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `estimated_ship_time` datetime NULL DEFAULT NULL,
  `actual_ship_time` datetime NULL DEFAULT NULL,
  `actual_arrive_time` datetime NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '待发货',
  `driver_id` bigint NULL DEFAULT NULL,
  `vehicle_id` bigint NULL DEFAULT NULL,
  `distance_km` decimal(10, 2) NULL DEFAULT NULL,
  `base_freight` decimal(10, 2) NULL DEFAULT 0.00,
  `total_cost` decimal(10, 2) NULL DEFAULT NULL,
  `created_by` bigint NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_task_no`(`task_no`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of transport_task
-- ----------------------------
INSERT INTO `transport_task` VALUES (1, 'TK20260620001', '笔记本电脑一批', '电子产品', 500.00, '深圳 南山区科技园', '北京 朝阳区望京', '顺丰速运', '2026-06-25 09:00:00', '2026-06-24 15:29:18', '2026-06-24 16:16:26', '已送达', NULL, NULL, 2200.00, 500.00, 5400.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (2, 'TK20260620002', '冷冻海鲜', '食品饮料', 2000.00, '青岛 市南区', '上海 浦东新区', '顺丰速运', '2026-06-26 08:00:00', '2026-06-24 15:57:36', NULL, '运输中', 1, 1, 750.00, 500.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (3, 'TK20260620003', '医疗检测设备', '医疗器械', 800.00, '北京 海淀区中关村', '广州 天河区', '顺丰速运', '2026-06-25 14:00:00', '2026-06-24 15:57:41', '2026-06-24 15:57:43', '已送达', 2, 2, 2130.00, 500.00, 5560.00, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (4, 'TK20260618001', '品牌服装(夏装)', '服装', 300.00, '杭州 西湖区', '成都 锦江区', '顺丰速运', '2026-06-18 08:00:00', '2026-06-18 10:30:00', NULL, '运输中', NULL, NULL, 1800.00, 500.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (5, 'TK20260618002', '办公日用品', '日用品', 1200.00, '上海 徐汇区', '武汉 洪山区', '顺丰速运', '2026-06-18 14:00:00', '2026-06-18 15:00:00', NULL, '运输中', NULL, NULL, 820.00, 500.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (6, 'TK20260610001', '高端护肤品套装', '日用品', 150.00, '广州 白云区', '深圳 福田区', '顺丰速运', '2026-06-10 09:00:00', '2026-06-10 10:00:00', '2026-06-10 16:00:00', '已送达', NULL, NULL, 140.00, 500.00, 930.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (7, 'TK20260610002', '中药材原料', '医疗器械', 600.00, '成都 武侯区', '重庆 渝中区', '顺丰速运', '2026-06-08 08:00:00', '2026-06-08 09:00:00', '2026-06-08 18:00:00', '已送达', NULL, NULL, 320.00, 500.00, 5000.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (8, 'TK20260620004', '实木办公家具', '家具', 5000.00, '广州 番禺区', '北京 通州区', '德邦物流', '2026-06-28 08:00:00', NULL, NULL, '待发货', NULL, NULL, 2200.00, 800.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (9, 'TK20260620005', '建筑材料(瓷砖)', '建材', 8000.00, '佛山 禅城区', '深圳 龙岗区', '德邦物流', '2026-06-25 10:00:00', NULL, NULL, '待发货', NULL, NULL, 180.00, 800.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (10, 'TK20260615001', '大型冷柜', '家具', 3500.00, '上海 嘉定区', '南京 江宁区', '德邦物流', '2026-06-15 09:00:00', '2026-06-15 11:00:00', NULL, '运输中', NULL, NULL, 300.00, 800.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (11, 'TK20260605001', '钢材建材', '建材', 9000.00, '武汉 青山区', '郑州 金水区', '德邦物流', '2026-06-01 08:00:00', '2026-06-01 10:00:00', '2026-06-03 14:00:00', '已送达', NULL, NULL, 520.00, 800.00, 10840.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (12, 'TK20260620006', '畅销图书200册', '图书', 200.00, '北京 大兴区', '天津 和平区', '京东物流', '2026-06-27 08:00:00', NULL, NULL, '待发货', NULL, NULL, 130.00, 300.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (13, 'TK20260620007', '智能音箱', '电子产品', 50.00, '北京 朝阳区', '石家庄 长安区', '京东物流', '2026-06-25 16:00:00', NULL, NULL, '待发货', NULL, NULL, 280.00, 300.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (14, 'TK20260620008', '夏季T恤500件', '服装', 200.00, '杭州 滨江区', '上海 闵行区', '中通快递', '2026-06-25 09:00:00', '2026-06-24 15:31:28', '2026-06-24 15:31:54', '已送达', NULL, NULL, 170.00, 200.00, 740.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (15, 'TK20260620009', '零食大礼包', '食品饮料', 100.00, '成都 高新区', '重庆 江北区', '中通快递', '2026-06-26 10:00:00', '2026-06-24 16:08:21', NULL, '运输中', 11, 16, 310.00, 200.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (16, 'TK20260619001', '畅销小说300册', '图书', 250.00, '北京 西城区', '济南 历下区', '中通快递', '2026-06-19 08:00:00', '2026-06-19 09:30:00', '2026-06-24 15:45:25', '已送达', NULL, NULL, 420.00, 200.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (17, 'TK20260612001', '品牌运动服装', '服装', 150.00, '上海 静安区', '杭州 西湖区', '中通快递', '2026-06-12 09:00:00', '2026-06-12 10:00:00', '2026-06-12 15:00:00', '已送达', NULL, NULL, 170.00, 200.00, 690.00, NULL, '2026-06-24 10:10:48', '2026-06-24 15:40:38', 0);
INSERT INTO `transport_task` VALUES (18, 'TK20260620010', '儿童绘本100册', '图书', 80.00, '南京 鼓楼区', '合肥 蜀山区', '圆通速递', '2026-06-25 09:00:00', NULL, NULL, '待发货', NULL, NULL, 180.00, 200.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);
INSERT INTO `transport_task` VALUES (19, 'TK20260620011', '时尚配饰', '服装', 30.00, '深圳 宝安区', '广州 越秀区', '韵达速递', '2026-06-25 10:00:00', NULL, NULL, '待发货', NULL, NULL, 140.00, 150.00, NULL, NULL, '2026-06-24 10:10:48', '2026-06-24 10:10:48', 0);

-- ----------------------------
-- Table structure for vehicle
-- ----------------------------
DROP TABLE IF EXISTS `vehicle`;
CREATE TABLE `vehicle`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `plate_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `vehicle_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `max_load_kg` decimal(10, 2) NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '空闲',
  `owner_company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_plate_number`(`plate_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vehicle
-- ----------------------------
INSERT INTO `vehicle` VALUES (1, '鲁A·SF001', '东风天龙KL', '厢式货车', 5000.00, '运输中', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (2, '鲁A·SF002', '解放J6P领航版', '高栏车', 8000.00, '空闲', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (3, '鲁A·SF003', '福田欧曼EST', '冷藏车', 3000.00, '空闲', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (4, '鲁A·SF005', '江淮格尔发A5', '厢式货车', 4500.00, '空闲', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (5, '鲁B·SF006', '中国重汽豪沃TX', '平板货车', 10000.00, '空闲', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (6, '鲁B·SF007', '东风天锦KR', '厢式货车', 6000.00, '空闲', '顺丰速运', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (7, '苏A·DB001', '一汽解放JH6', '高栏车', 12000.00, '空闲', '德邦物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (8, '苏A·DB002', '福田欧曼GTL', '平板货车', 15000.00, '空闲', '德邦物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (9, '苏A·DB003', '东风天龙VL', '厢式货车', 9000.00, '空闲', '德邦物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (10, '苏B·DB005', '陕汽德龙X6000', '高栏车', 13000.00, '空闲', '德邦物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (11, '京A·JD001', '比亚迪T5电动', '厢式货车', 2500.00, '空闲', '京东物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (12, '京A·JD002', '东风凯普特EV', '厢式货车', 2000.00, '空闲', '京东物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (13, '京A·JD003', '福田智蓝电动', '冷藏车', 1800.00, '空闲', '京东物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (14, '京B·JD005', '解放虎VN电动', '厢式货车', 1500.00, '空闲', '京东物流', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (15, '沪A·ZT001', '东风多利卡D9', '厢式货车', 400.00, '空闲', '中通快递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (16, '沪A·ZT002', '福田奥铃速运', '厢式货车', 350.00, '运输中', '中通快递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (17, '沪B·ZT003', '江淮骏铃V6', '厢式货车', 300.00, '空闲', '中通快递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (18, '浙A·YT001', '东风凯普特星', '厢式货车', 500.00, '空闲', '圆通速递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (19, '浙A·YT002', '福田时代M3', '厢式货车', 400.00, '空闲', '圆通速递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (20, '粤B·YD001', '五菱荣光小卡', '厢式货车', 200.00, '空闲', '韵达速递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);
INSERT INTO `vehicle` VALUES (21, '粤B·YD002', '长安跨越王X5', '厢式货车', 250.00, '空闲', '韵达速递', '2026-06-24 15:40:38', '2026-06-24 15:40:38', 0);

SET FOREIGN_KEY_CHECKS = 1;
