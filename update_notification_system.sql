-- 就诊通知系统更新脚本
-- 执行时间: 2026-03-08

USE cl515882190;

-- 1. 为jiuzhentongzhi表添加通知状态字段 (0-待发送, 1-已发送, 2-发送失败)
ALTER TABLE jiuzhentongzhi ADD COLUMN tongzhizhuangtai INT DEFAULT 0 COMMENT '通知状态: 0-待发送, 1-已发送, 2-发送失败' AFTER tongzhibeizhu;

-- 2. 创建tongzhijilu表（通知发送记录表）
-- 状态: 0-待发送, 1-已发送, 2-发送失败, 3-重试失败
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `jiuzhentongzhi_id` bigint(20) NULL DEFAULT NULL COMMENT '就诊通知ID',
  `tongzhibianhao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机',
  `status` INT DEFAULT 0 COMMENT '发送状态: 0-待发送, 1-已发送, 2-发送失败, 3-重试失败',
  `retry_count` int(11) NULL DEFAULT 0 COMMENT '重试次数',
  `last_retry_time` datetime(0) NULL DEFAULT NULL COMMENT '最后重试时间',
  `error_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误信息',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知发送记录' ROW_FORMAT = Dynamic;

-- 更新完成提示
SELECT '数据库更新成功！' AS message;
