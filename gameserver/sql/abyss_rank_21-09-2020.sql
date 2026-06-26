/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1_3009
 Source Server Type    : MySQL
 Source Server Version : 80021
 Source Host           : localhost:3309
 Source Schema         : cataclysm.game

 Target Server Type    : MySQL
 Target Server Version : 80021
 File Encoding         : 65001

 Date: 21/09/2020 22:01:49
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for abyss_rank
-- ----------------------------
DROP TABLE IF EXISTS `abyss_rank`;
CREATE TABLE `abyss_rank`  (
  `player_id` int NOT NULL,
  `daily_ap` int NOT NULL,
  `daily_gp` int NOT NULL,
  `weekly_ap` int NOT NULL,
  `weekly_gp` int NOT NULL,
  `ap` int NOT NULL,
  `gp` int NOT NULL,
  `rank` int NOT NULL DEFAULT 1,
  `top_ranking` int NOT NULL,
  `daily_kill` int NOT NULL,
  `weekly_kill` int NOT NULL,
  `all_kill` int NOT NULL DEFAULT 0,
  `max_rank` int NOT NULL DEFAULT 1,
  `last_kill` int NOT NULL,
  `last_ap` int NOT NULL,
  `last_gp` int NOT NULL,
  `last_update` decimal(20, 0) NOT NULL,
  `rank_pos` int NOT NULL DEFAULT 0,
  `old_rank_pos` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `abyss_rank_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
