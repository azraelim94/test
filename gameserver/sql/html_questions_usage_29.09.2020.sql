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

 Date: 29/09/2020 22:24:49
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for html_questions_usage
-- ----------------------------
DROP TABLE IF EXISTS `html_questions_usage`;
CREATE TABLE `html_questions_usage`  (
  `id` int NOT NULL,
  `player_id` int NOT NULL,
  `account_id` int NOT NULL,
  `question_id` int NOT NULL,
  `text` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `date` datetime(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
