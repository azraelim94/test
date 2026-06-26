/*
 Navicat Premium Data Transfer

 Source Server         : AionCataclysm
 Source Server Type    : MySQL
 Source Server Version : 50730
 Source Host           : 188.68.216.101:3309
 Source Schema         : game.aioncataclysm.net

 Target Server Type    : MySQL
 Target Server Version : 50730
 File Encoding         : 65001

 Date: 31/07/2020 14:33:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for web_shop_requests
-- ----------------------------
DROP TABLE IF EXISTS `web_shop_requests`;
CREATE TABLE `web_shop_requests`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `item_id` int(11) NOT NULL,
  `item_count` bigint(20) NOT NULL,
  `player_id` int(11) NOT NULL,
  `status` int(1) NOT NULL DEFAULT 0,
  `create_date` datetime(0) NOT NULL,
  `end_date` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
