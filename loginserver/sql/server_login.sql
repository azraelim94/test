/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1
 Source Server Type    : MySQL
 Source Server Version : 80019
 Source Host           : localhost:3306
 Source Schema         : server_login

 Target Server Type    : MySQL
 Target Server Version : 80019
 File Encoding         : 65001

 Date: 28/06/2020 01:44:03
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for account_passports
-- ----------------------------
DROP TABLE IF EXISTS `account_passports`;
CREATE TABLE `account_passports`  (
  `account_id` int(0) NOT NULL,
  `passportid` int(0) NOT NULL,
  `rewarded` int(0) NOT NULL,
  `arrive_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`account_id`, `passportid`, `arrive_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for account_stamps
-- ----------------------------
DROP TABLE IF EXISTS `account_stamps`;
CREATE TABLE `account_stamps`  (
  `account_id` int(0) NOT NULL,
  `stamps` tinyint(0) NOT NULL DEFAULT 0,
  `last_stamp` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`account_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for account_time
-- ----------------------------
DROP TABLE IF EXISTS `account_time`;
CREATE TABLE `account_time`  (
  `account_id` int(0) NOT NULL,
  `last_active` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `expiration_time` timestamp(0) NULL DEFAULT NULL,
  `session_duration` int(0) NULL DEFAULT 0,
  `accumulated_online` int(0) NULL DEFAULT 0,
  `accumulated_rest` int(0) NULL DEFAULT 0,
  `penalty_end` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`account_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for accounts_log
-- ----------------------------
DROP TABLE IF EXISTS `accounts_log`;
CREATE TABLE `accounts_log`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `account_id` int(0) NOT NULL,
  `gameserver_id` int(0) NOT NULL DEFAULT 0,
  `date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `ip` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `mac` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'xx-xx-xx-xx-xx-xx',
  `hdd_serial` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `account_id`(`account_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 781 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for gameservers
-- ----------------------------
DROP TABLE IF EXISTS `gameservers`;
CREATE TABLE `gameservers`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `mask` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `password` varchar(65) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `access_level` int(0) NOT NULL DEFAULT 0,
  `port` int(0) NOT NULL,
  `launcher` int(0) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_account_data
-- ----------------------------
DROP TABLE IF EXISTS `login_account_data`;
CREATE TABLE `login_account_data`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `activated` int(0) NOT NULL DEFAULT 0,
  `access_level` int(0) NOT NULL DEFAULT 0,
  `last_server` int(0) NOT NULL DEFAULT -1,
  `last_ip` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'xxx.xxx.xxx.xxx',
  `last_mac` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'xx-xx-xx-xx-xx-xx',
  `last_hdd` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'xxxxxxxxxxxxx',
  `allowed_ip` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `allowed_mac` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `allowed_hdd` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `session_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `create_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `edit_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `password_edit_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `security_ip` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '127.0.0.1',
  `balance` int(0) NOT NULL DEFAULT 0,
  `password_sha1` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `is_banned` int(0) NOT NULL DEFAULT 0,
  `two_factor` int(0) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_account_privileges
-- ----------------------------
DROP TABLE IF EXISTS `login_account_privileges`;
CREATE TABLE `login_account_privileges`  (
  `id` int(0) NOT NULL,
  `account_id` int(0) NOT NULL,
  `day_duration` int(0) NOT NULL,
  `status` int(0) NOT NULL,
  `start_date` timestamp(0) NOT NULL,
  `end_date` timestamp(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_banned_account
-- ----------------------------
DROP TABLE IF EXISTS `login_banned_account`;
CREATE TABLE `login_banned_account`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `account_id` int(0) NOT NULL,
  `date_end` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_banned_hdd
-- ----------------------------
DROP TABLE IF EXISTS `login_banned_hdd`;
CREATE TABLE `login_banned_hdd`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `hw_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `date_end` timestamp(0) NOT NULL ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_banned_ip
-- ----------------------------
DROP TABLE IF EXISTS `login_banned_ip`;
CREATE TABLE `login_banned_ip`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `ip` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `date_end` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `mask`(`ip`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for login_banned_mac
-- ----------------------------
DROP TABLE IF EXISTS `login_banned_mac`;
CREATE TABLE `login_banned_mac`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `mac` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `date_end` timestamp(0) NOT NULL ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for web_shop_requests
-- ----------------------------
DROP TABLE IF EXISTS `web_shop_requests`;
CREATE TABLE `web_shop_requests`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `player_id` int(0) NOT NULL,
  `item_id` int(0) NOT NULL,
  `item_count` int(0) NOT NULL,
  `status` int(0) NOT NULL DEFAULT 0,
  `create_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
