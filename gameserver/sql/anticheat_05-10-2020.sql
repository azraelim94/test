/*
 Navicat Premium Data Transfer

 Source Server         : 93.84.84.246
 Source Server Type    : MySQL
 Source Server Version : 80021
 Source Host           : 93.84.84.246:3309
 Source Schema         : cataclysm.game

 Target Server Type    : MySQL
 Target Server Version : 80021
 File Encoding         : 65001

 Date: 05/10/2020 22:19:43
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for anticheat
-- ----------------------------
DROP TABLE IF EXISTS `anticheat`;
CREATE TABLE `anticheat`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `account_id` int NOT NULL,
  `on_attack_target` int NOT NULL,
  `create_date` timestamp(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
