/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

/* 这些是为了规范不同版本sql的标准写法，前面是数字是版本号*/

CREATE DATABASE /*!32312 IF NOT EXISTS*/`My_blog_db` /*!40100 DEFAULT CHARACTER SET utf8 */;

/*使用这个表*/

USE `My_blog_db`;

/*如果表存在的就把表删了，保证初始化！！，平时别动这个*/

DROP TABLE IF EXISTS `generator_test`;

/*建表*/

CREATE TABLE `generator_test` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
                                  `test` varchar(100) NOT NULL COMMENT '测试字段',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*同上*/

DROP TABLE IF EXISTS `jdbc_test`;

CREATE TABLE `jdbc_test` (
                             `type` varchar(100) DEFAULT NULL COMMENT '类型',
                             `name` varchar(100) DEFAULT NULL COMMENT '名称'
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*测试数据*/

insert  into `jdbc_test`(`type`,`name`) values ('com.zaxxer.hikari.HikariDataSource','hikari数据源');
insert  into `jdbc_test`(`type`,`name`) values ('org.apache.commons.dbcp2.BasicDataSource','dbcp2数据源');
insert  into `jdbc_test`(`type`,`name`) values ('test','测试类');
insert  into `jdbc_test`(`type`,`name`) values ('类别2','测试类2');

/*管理员数据*/

DROP TABLE IF EXISTS `tb_admin_user`;

CREATE TABLE `tb_admin_user` (
                                 `admin_user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '管理员id',
                                 `login_user_name` varchar(50) NOT NULL COMMENT '管理员登陆名称',
                                 `login_password` varchar(50) NOT NULL COMMENT '管理员登陆密码',
                                 `nick_name` varchar(50) NOT NULL COMMENT '管理员显示昵称',
                                 `locked` tinyint(4) DEFAULT '0' COMMENT '是否锁定 0未锁定 1已锁定无法登陆',
                                 PRIMARY KEY (`admin_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/* 首次使用时自行创建管理员，不预置登录凭据。 */

-- 管理员数据已从公开脚本移除。请按 README 创建自己的管理员。

/*表格首页博客的数据表*/

/*接下来都是文章的主内容，分类，评论，标签体系*/
/*反正就我一个人看，就不一个个打了，啊八八八八八八*/

DROP TABLE IF EXISTS `tb_blog`;

CREATE TABLE `tb_blog` (
                           `blog_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '博客表主键id',
                           `blog_title` varchar(200) NOT NULL COMMENT '博客标题',
                           `blog_sub_url` varchar(200) NOT NULL COMMENT '博客自定义路径url',
                           `blog_cover_image` varchar(200) NOT NULL COMMENT '博客封面图',
                           `blog_content` mediumtext NOT NULL COMMENT '博客内容',
                           `blog_category_id` int(11) NOT NULL COMMENT '博客分类id',
                           `blog_category_name` varchar(50) NOT NULL COMMENT '博客分类(冗余字段)',
                           `blog_tags` varchar(200) NOT NULL COMMENT '博客标签',
                           `blog_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0-草稿 1-发布',
                           `blog_views` bigint(20) NOT NULL DEFAULT '0' COMMENT '阅读量',
                           `enable_comment` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0-允许评论 1-不允许评论',
                           `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0=否 1=是',
                           `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
                           `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
                           PRIMARY KEY (`blog_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*我这里就不搞初始化文章了*/

DROP TABLE IF EXISTS `tb_blog_category`;

CREATE TABLE `tb_blog_category` (
                                    `category_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '分类表主键',
                                    `category_name` varchar(50) NOT NULL COMMENT '分类的名称',
                                    `category_icon` varchar(50) NOT NULL COMMENT '分类的图标',
                                    `category_rank` int(11) NOT NULL DEFAULT '1' COMMENT '分类的排序值 被使用的越多数值越大',
                                    `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0=否 1=是',
                                    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*这一部分同上*/

DROP TABLE IF EXISTS `tb_blog_comment`;

CREATE TABLE `tb_blog_comment` (
                                   `comment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                   `blog_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联的blog主键',
                                   `commentator` varchar(50) NOT NULL DEFAULT '' COMMENT '评论者名称',
                                   `email` varchar(100) NOT NULL DEFAULT '' COMMENT '评论人的邮箱',
                                   `website_url` varchar(50) NOT NULL DEFAULT '' COMMENT '网址',
                                   `comment_body` varchar(200) NOT NULL DEFAULT '' COMMENT '评论内容',
                                   `comment_create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论提交时间',
                                   `commentator_ip` varchar(20) NOT NULL DEFAULT '' COMMENT '评论时的ip地址',
                                   `reply_body` varchar(200) NOT NULL DEFAULT '' COMMENT '回复内容',
                                   `reply_create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
                                   `comment_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否审核通过 0-未审核 1-审核通过',
                                   `is_deleted` tinyint(4) DEFAULT '0' COMMENT '是否删除 0-未删除 1-已删除',
                                   PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*也不初始化了*/

/*接下来是给文章打标签的2个表，挺有用的功能，可以一个文章有多个标签，也可以通过标签找文章*/

DROP TABLE IF EXISTS `tb_blog_tag`;

CREATE TABLE `tb_blog_tag` (
                               `tag_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '标签表主键id',
                               `tag_name` varchar(100) NOT NULL COMMENT '标签名称',
                               `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0=否 1=是',
                               `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               PRIMARY KEY (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


DROP TABLE IF EXISTS `tb_blog_tag_relation`;

CREATE TABLE `tb_blog_tag_relation` (
                                        `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关系表id',
                                        `blog_id` bigint(20) NOT NULL COMMENT '博客id',
                                        `tag_id` int(11) NOT NULL COMMENT '标签id',
                                        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
                                        PRIMARY KEY (`relation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*接下来是配置表*/
/*方便配置网站的全局设置*/

DROP TABLE IF EXISTS `tb_config`;

CREATE TABLE `tb_config` (
                             `config_name` varchar(100) NOT NULL DEFAULT '' COMMENT '配置项的名称',
                             `config_value` varchar(200) NOT NULL DEFAULT '' COMMENT '配置项的值',
                             `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
                             PRIMARY KEY (`config_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*我想放上去的别的网站的链接表*/

DROP TABLE IF EXISTS `tb_link`;

CREATE TABLE `tb_link` (
                           `link_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '友链表主键id',
                           `link_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '友链类别 0-友链 1-推荐 2-个人网站',
                           `link_name` varchar(50) NOT NULL COMMENT '网站名称',
                           `link_url` varchar(100) NOT NULL COMMENT '网站链接',
                           `link_description` varchar(100) NOT NULL COMMENT '网站描述',
                           `link_rank` int(11) NOT NULL DEFAULT '0' COMMENT '用于列表排序',
                           `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0-未删除 1-已删除',
                           `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
                           PRIMARY KEY (`link_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*连接测试表，看这个表里的数据就知道数据通没通*/

DROP TABLE IF EXISTS `tb_test`;

CREATE TABLE `tb_test` (
                           `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                           `test_info` varchar(50) NOT NULL COMMENT '测试内容',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

insert  into `tb_test`(`id`,`test_info`) values (1,'SpringBoot-MyBatis测试');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

/*结束啦，其实数据类型没我想象的多*/