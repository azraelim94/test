/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1_3010
 Source Server Type    : MySQL
 Source Server Version : 50731
 Source Host           : localhost:3310
 Source Schema         : cataclysm.game

 Target Server Type    : MySQL
 Target Server Version : 50731
 File Encoding         : 65001

 Date: 29/07/2020 18:48:03
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for account_event_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `account_event_cooldowns`;
CREATE TABLE `account_event_cooldowns`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `event_id` int(11) NOT NULL,
  `reuse_time` bigint(20) NOT NULL,
  `enter_сount` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
