/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1_2
 Source Server Type    : MySQL
 Source Server Version : 50729
 Source Host           : localhost:3307
 Source Schema         : cataclysm

 Target Server Type    : MySQL
 Target Server Version : 50729
 File Encoding         : 65001

 Date: 02/06/2020 02:25:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for player_event_rating
-- ----------------------------
DROP TABLE IF EXISTS `player_event_rating`;
CREATE TABLE `player_event_rating`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `player_id` int(11) NOT NULL,
  `blodu_rating` int(11) NOT NULL,
  `battleground_solo_rating` int(11) NOT NULL,
  `battleground_group_rating` int(11) NOT NULL,
  `battleground_alliance_rating` int(11) NOT NULL,
  `rvr_rating` int(11) NOT NULL,
  `ffa_rating` int(11) NOT NULL,
  `mix_fight_rating` int(11) NOT NULL,
  `healing_rating` int(11) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_unicode_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
