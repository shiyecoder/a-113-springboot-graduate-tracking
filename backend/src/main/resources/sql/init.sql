-- =====================================================
-- 宁大科院毕业生信息跟踪与服务平台 数据库初始化脚本
-- =====================================================

DROP DATABASE IF EXISTS graduate_platform;
CREATE DATABASE graduate_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE graduate_platform;

-- =====================================================
-- 1. 菜单表
-- =====================================================
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) DEFAULT '' COMMENT '路由路径',
    component VARCHAR(200) DEFAULT '' COMMENT '组件路径',
    icon VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    visible TINYINT DEFAULT 1 COMMENT '是否可见 1-是 0-否',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '菜单表';

-- =====================================================
-- 2. 角色表
-- =====================================================
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    description VARCHAR(200) DEFAULT '' COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '角色表';

-- =====================================================
-- 3. 角色菜单关联表
-- =====================================================
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID'
) COMMENT '角色菜单关联表';

-- =====================================================
-- 4. 用户表
-- =====================================================
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(SHA-256)',
    real_name VARCHAR(50) DEFAULT '' COMMENT '真实姓名',
    avatar VARCHAR(500) DEFAULT '' COMMENT '头像路径',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    status TINYINT DEFAULT 0 COMMENT '状态 0-待审核 1-正常 2-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- =====================================================
-- 5. 院系表
-- =====================================================
CREATE TABLE department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '院系ID',
    name VARCHAR(100) NOT NULL COMMENT '院系名称',
    code VARCHAR(50) DEFAULT '' COMMENT '院系代码',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '院系表';

-- =====================================================
-- 6. 专业表
-- =====================================================
CREATE TABLE major (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '专业ID',
    department_id BIGINT NOT NULL COMMENT '所属院系ID',
    name VARCHAR(100) NOT NULL COMMENT '专业名称',
    code VARCHAR(50) DEFAULT '' COMMENT '专业代码',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '专业表';

-- =====================================================
-- 7. 毕业生信息表
-- =====================================================
CREATE TABLE graduate (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '关联用户ID',
    student_no VARCHAR(50) DEFAULT '' COMMENT '学号',
    real_name VARCHAR(50) DEFAULT '' COMMENT '姓名',
    gender TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
    department_id BIGINT DEFAULT NULL COMMENT '院系ID',
    major_id BIGINT DEFAULT NULL COMMENT '专业ID',
    class_name VARCHAR(50) DEFAULT '' COMMENT '班级',
    enrollment_year INT DEFAULT NULL COMMENT '入学年份',
    graduation_year INT DEFAULT NULL COMMENT '毕业年份',
    phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    hometown VARCHAR(200) DEFAULT '' COMMENT '籍贯',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '毕业生信息表';

-- =====================================================
-- 8. 就业信息表
-- =====================================================
CREATE TABLE employment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    graduate_id BIGINT NOT NULL COMMENT '毕业生ID',
    company_name VARCHAR(200) DEFAULT '' COMMENT '就业单位',
    job_title VARCHAR(100) DEFAULT '' COMMENT '岗位名称',
    salary_range VARCHAR(50) DEFAULT '' COMMENT '薪资范围',
    industry VARCHAR(100) DEFAULT '' COMMENT '所属行业',
    city VARCHAR(100) DEFAULT '' COMMENT '工作城市',
    entry_date DATE DEFAULT NULL COMMENT '入职时间',
    employment_status VARCHAR(20) DEFAULT '待业' COMMENT '就业状态：就业/待业/升学/创业/入伍/出国深造',
    is_major_related TINYINT DEFAULT 0 COMMENT '是否专业对口 1-是 0-否',
    remark VARCHAR(500) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '就业信息表';

-- =====================================================
-- 9. 就业信息变更日志表
-- =====================================================
CREATE TABLE employment_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    employment_id BIGINT NOT NULL COMMENT '就业信息ID',
    graduate_id BIGINT NOT NULL COMMENT '毕业生ID',
    change_field VARCHAR(50) DEFAULT '' COMMENT '变更字段',
    old_value VARCHAR(500) DEFAULT '' COMMENT '旧值',
    new_value VARCHAR(500) DEFAULT '' COMMENT '新值',
    change_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间'
) COMMENT '就业信息变更日志表';

-- =====================================================
-- 10. 用人单位信息表
-- =====================================================
CREATE TABLE company (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '关联用户ID',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    credit_code VARCHAR(50) DEFAULT '' COMMENT '统一社会信用代码',
    contact_person VARCHAR(50) DEFAULT '' COMMENT '联系人',
    contact_phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    address VARCHAR(300) DEFAULT '' COMMENT '企业地址',
    industry VARCHAR(100) DEFAULT '' COMMENT '所属行业',
    scale VARCHAR(50) DEFAULT '' COMMENT '企业规模',
    description TEXT COMMENT '企业简介',
    logo VARCHAR(500) DEFAULT '' COMMENT '企业LOGO',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用人单位信息表';

-- =====================================================
-- 11. 招聘信息表
-- =====================================================
CREATE TABLE recruitment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    company_id BIGINT NOT NULL COMMENT '用人单位ID',
    job_title VARCHAR(100) NOT NULL COMMENT '职位名称',
    job_description TEXT COMMENT '岗位描述',
    salary_range VARCHAR(50) DEFAULT '' COMMENT '薪资范围',
    work_city VARCHAR(100) DEFAULT '' COMMENT '工作地点',
    education_req VARCHAR(50) DEFAULT '' COMMENT '学历要求',
    major_req VARCHAR(200) DEFAULT '' COMMENT '专业要求',
    hire_count INT DEFAULT 1 COMMENT '招聘人数',
    deadline DATE DEFAULT NULL COMMENT '截止日期',
    status TINYINT DEFAULT 0 COMMENT '状态 0-待审核 1-已通过 2-已拒绝 3-已关闭',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '招聘信息表';

-- =====================================================
-- 12. 求职意向表
-- =====================================================
CREATE TABLE job_intention (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    graduate_id BIGINT NOT NULL COMMENT '毕业生ID',
    expected_job VARCHAR(100) DEFAULT '' COMMENT '期望岗位',
    expected_city VARCHAR(100) DEFAULT '' COMMENT '期望城市',
    expected_salary VARCHAR(50) DEFAULT '' COMMENT '期望薪资',
    expected_industry VARCHAR(100) DEFAULT '' COMMENT '期望行业',
    self_introduction TEXT COMMENT '自我介绍',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '求职意向表';

-- =====================================================
-- 13. 就业指导资源表
-- =====================================================
CREATE TABLE guidance_resource (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) DEFAULT '' COMMENT '分类：政策解读/简历模板/面试技巧/其他',
    content TEXT COMMENT '内容',
    file_path VARCHAR(500) DEFAULT '' COMMENT '附件路径',
    file_name VARCHAR(200) DEFAULT '' COMMENT '附件名称',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    publisher_id BIGINT DEFAULT NULL COMMENT '发布人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '就业指导资源表';

-- =====================================================
-- 14. 校友交流话题表
-- =====================================================
CREATE TABLE forum_topic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    category VARCHAR(50) DEFAULT '' COMMENT '分类：经验分享/求助交流/职场心得/其他',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '校友交流话题表';

-- =====================================================
-- 15. 话题评论表
-- =====================================================
CREATE TABLE forum_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    topic_id BIGINT NOT NULL COMMENT '话题ID',
    user_id BIGINT NOT NULL COMMENT '评论者ID',
    content TEXT NOT NULL COMMENT '评论内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '话题评论表';

-- =====================================================
-- 16. 通知公告表
-- =====================================================
CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type VARCHAR(50) DEFAULT '' COMMENT '类型：就业通知/政策公告/系统通知/其他',
    file_path VARCHAR(500) DEFAULT '' COMMENT '附件路径',
    file_name VARCHAR(200) DEFAULT '' COMMENT '附件名称',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 1-是 0-否',
    publisher_id BIGINT DEFAULT NULL COMMENT '发布人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '通知公告表';


-- =====================================================
-- 初始数据插入
-- =====================================================

-- 密码: 123456 -> SHA-256: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92

-- 菜单数据
INSERT INTO sys_menu (id, parent_id, name, path, component, icon, sort_order, visible) VALUES
(1, 0, '首页', '/home', 'Home', 'House', 1, 1),
(2, 0, '用户管理', '/user', '', 'User', 2, 1),
(3, 2, '用户列表', '/user/list', 'user/UserList', 'List', 1, 1),
(4, 2, '用户审核', '/user/audit', 'user/UserAudit', 'Check', 2, 1),
(5, 0, '信息跟踪', '/track', '', 'DataLine', 3, 1),
(6, 5, '毕业生信息', '/track/graduate', 'track/GraduateList', 'UserFilled', 1, 1),
(7, 5, '就业信息', '/track/employment', 'track/EmploymentList', 'Briefcase', 2, 1),
(8, 5, '就业日志', '/track/log', 'track/EmploymentLog', 'Document', 3, 1),
(9, 0, '综合服务', '/service', '', 'Service', 4, 1),
(10, 9, '就业指导', '/service/guidance', 'service/GuidanceList', 'Reading', 1, 1),
(11, 9, '校友交流', '/service/forum', 'service/ForumList', 'ChatDotRound', 2, 1),
(12, 9, '招聘信息', '/service/recruitment', 'service/RecruitmentList', 'OfficeBuilding', 3, 1),
(13, 9, '通知公告', '/service/notice', 'service/NoticeList', 'Bell', 4, 1),
(14, 9, '求职意向', '/service/intention', 'service/IntentionList', 'Aim', 5, 1),
(15, 0, '数据统计', '/statistics', '', 'PieChart', 5, 1),
(16, 15, '数据报表', '/statistics/report', 'statistics/Report', 'DataAnalysis', 1, 1),
(17, 0, '院系管理', '/dept', '', 'School', 6, 1),
(18, 17, '院系列表', '/dept/list', 'dept/DeptList', 'List', 1, 1),
(19, 17, '专业列表', '/dept/major', 'dept/MajorList', 'Collection', 2, 1),
(20, 0, '企业管理', '/company', '', 'OfficeBuilding', 7, 1),
(21, 20, '企业列表', '/company/list', 'company/CompanyList', 'List', 1, 1),
(22, 0, '系统管理', '/system', '', 'Setting', 8, 1),
(23, 22, '菜单管理', '/system/menu', 'system/MenuManage', 'Menu', 1, 1),
(24, 22, '角色管理', '/system/role', 'system/RoleManage', 'Key', 2, 1);

-- 角色数据
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time) VALUES
(1, '系统管理员', 'admin', '系统最高权限管理员', 1, '2026-06-15 09:00:00'),
(2, '就业办管理员', 'employment_admin', '负责就业信息管理与通知发布', 1, '2026-06-15 09:00:00'),
(3, '教务处管理员', 'education_admin', '负责学籍核验与专业数据', 1, '2026-06-15 09:00:00'),
(4, '毕业生', 'graduate', '毕业生用户', 1, '2026-06-15 09:00:00'),
(5, '用人单位', 'company', '用人单位用户', 1, '2026-06-15 09:00:00');

-- 角色菜单关联（系统管理员拥有所有菜单）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),(1,22),(1,23),(1,24),
-- 就业办管理员
(2,1),(2,2),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,9),(2,10),(2,11),(2,12),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18),(2,19),(2,20),(2,21),
-- 教务处管理员
(3,1),(3,5),(3,6),(3,7),(3,8),(3,15),(3,16),(3,17),(3,18),(3,19),
-- 毕业生
(4,1),(4,5),(4,6),(4,7),(4,9),(4,11),(4,12),(4,13),(4,14),
-- 用人单位
(5,1),(5,9),(5,12),(5,13),(5,20),(5,21);

-- 用户数据
INSERT INTO sys_user (id, username, password, real_name, phone, email, role_id, status, create_time) VALUES
(1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', '13800000001', 'admin@nbut.edu.cn', 1, 1, '2026-06-15 09:00:00'),
(2, 'jiuyeban', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '就业办张主任', '13800000002', 'jiuyeban@nbut.edu.cn', 2, 1, '2026-06-20 10:30:00'),
(3, 'jiaowuchu', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '教务处李主任', '13800000003', 'jiaowuchu@nbut.edu.cn', 3, 1, '2026-06-22 14:00:00'),
(4, 'zhangsan', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张三', '13900000001', 'zhangsan@mail.com', 4, 1, '2026-07-10 08:30:00'),
(5, 'lisi', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李四', '13900000002', 'lisi@mail.com', 4, 1, '2026-07-12 09:15:00'),
(6, 'wangwu', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王五', '13900000003', 'wangwu@mail.com', 4, 1, '2026-07-15 10:00:00'),
(7, 'zhaoliu', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '赵六', '13900000004', 'zhaoliu@mail.com', 4, 1, '2026-07-18 11:20:00'),
(8, 'sunqi', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '孙七', '13900000005', 'sunqi@mail.com', 4, 1, '2026-07-20 14:30:00'),
(9, 'zhouba', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '周八', '13900000006', 'zhouba@mail.com', 4, 1, '2026-08-01 09:00:00'),
(10, 'wujiu', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '吴九', '13900000007', 'wujiu@mail.com', 4, 1, '2026-08-05 10:00:00'),
(11, 'zhengshi', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '郑十', '13900000008', 'zhengshi@mail.com', 4, 1, '2026-08-10 11:00:00'),
(12, 'chenyi', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈一', '13900000009', 'chenyi@mail.com', 4, 1, '2026-08-15 15:00:00'),
(13, 'liuer', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘二', '13900000010', 'liuer@mail.com', 4, 0, '2026-09-01 08:00:00'),
(14, 'alibaba', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '阿里巴巴HR', '13700000001', 'hr@alibaba.com', 5, 1, '2026-07-25 09:30:00'),
(15, 'tencent', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '腾讯HR', '13700000002', 'hr@tencent.com', 5, 1, '2026-08-02 10:00:00'),
(16, 'huawei', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '华为HR', '13700000003', 'hr@huawei.com', 5, 1, '2026-08-08 11:15:00'),
(17, 'bytedance', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '字节跳动HR', '13700000004', 'hr@bytedance.com', 5, 0, '2026-09-05 09:00:00');

-- 院系数据
INSERT INTO department (id, name, code, description, status, create_time) VALUES
(1, '信息工程学院', 'IE', '培养信息技术类专业人才', 1, '2026-06-15 09:00:00'),
(2, '经济管理学院', 'EM', '培养经济管理类专业人才', 1, '2026-06-15 09:00:00'),
(3, '人文学院', 'HA', '培养人文社科类专业人才', 1, '2026-06-16 10:00:00'),
(4, '设计学院', 'DA', '培养艺术设计类专业人才', 1, '2026-06-16 10:00:00'),
(5, '机械工程学院', 'ME', '培养机械工程类专业人才', 1, '2026-06-17 11:00:00');

-- 专业数据
INSERT INTO major (id, department_id, name, code, description, status, create_time) VALUES
(1, 1, '软件工程', 'SE', '培养软件开发与工程管理人才', 1, '2026-06-15 09:00:00'),
(2, 1, '计算机科学与技术', 'CS', '培养计算机科学与技术人才', 1, '2026-06-15 09:00:00'),
(3, 1, '电子信息工程', 'EI', '培养电子信息工程人才', 1, '2026-06-15 09:00:00'),
(4, 2, '会计学', 'AC', '培养会计专业人才', 1, '2026-06-16 10:00:00'),
(5, 2, '国际经济与贸易', 'IE', '培养国际贸易人才', 1, '2026-06-16 10:00:00'),
(6, 2, '工商管理', 'BA', '培养工商管理人才', 1, '2026-06-17 11:00:00'),
(7, 3, '汉语言文学', 'CL', '培养文学类专业人才', 1, '2026-06-17 11:00:00'),
(8, 3, '英语', 'EN', '培养英语专业人才', 1, '2026-06-18 14:00:00'),
(9, 4, '视觉传达设计', 'VD', '培养视觉设计人才', 1, '2026-06-18 14:00:00'),
(10, 5, '机械设计制造及其自动化', 'MD', '培养机械设计人才', 1, '2026-06-19 15:00:00');

-- 毕业生信息
INSERT INTO graduate (id, user_id, student_no, real_name, gender, department_id, major_id, class_name, enrollment_year, graduation_year, phone, email, hometown, create_time) VALUES
(1, 4, '202001001', '张三', 1, 1, 1, '20软件工程1班', 2020, 2024, '13900000001', 'zhangsan@mail.com', '浙江省宁波市', '2026-07-10 08:30:00'),
(2, 5, '202001002', '李四', 1, 1, 2, '20计算机1班', 2020, 2024, '13900000002', 'lisi@mail.com', '浙江省杭州市', '2026-07-12 09:15:00'),
(3, 6, '202001003', '王五', 2, 2, 4, '20会计1班', 2020, 2024, '13900000003', 'wangwu@mail.com', '浙江省温州市', '2026-07-15 10:00:00'),
(4, 7, '202101001', '赵六', 1, 1, 1, '21软件工程1班', 2021, 2026, '13900000004', 'zhaoliu@mail.com', '浙江省嘉兴市', '2026-07-18 11:20:00'),
(5, 8, '202101002', '孙七', 2, 2, 5, '21国贸1班', 2021, 2026, '13900000005', 'sunqi@mail.com', '浙江省湖州市', '2026-07-20 14:30:00'),
(6, 9, '202101003', '周八', 1, 3, 7, '21汉语言1班', 2021, 2026, '13900000006', 'zhouba@mail.com', '浙江省绍兴市', '2026-08-01 09:00:00'),
(7, 10, '202201001', '吴九', 1, 1, 3, '22电信1班', 2022, 2026, '13900000007', 'wujiu@mail.com', '浙江省金华市', '2026-08-05 10:00:00'),
(8, 11, '202201002', '郑十', 2, 4, 9, '22视传1班', 2022, 2026, '13900000008', 'zhengshi@mail.com', '浙江省台州市', '2026-08-10 11:00:00'),
(9, 12, '202201003', '陈一', 1, 5, 10, '22机械1班', 2022, 2026, '13900000009', 'chenyi@mail.com', '浙江省丽水市', '2026-08-15 15:00:00'),
(10, 13, '202301001', '刘二', 2, 2, 6, '23工商1班', 2023, 2027, '13900000010', 'liuer@mail.com', '浙江省舟山市', '2026-09-01 08:00:00');

-- 就业信息
INSERT INTO employment (id, graduate_id, company_name, job_title, salary_range, industry, city, entry_date, employment_status, is_major_related, create_time) VALUES
(1, 1, '阿里巴巴集团', 'Java开发工程师', '15000-25000', '互联网/IT', '杭州', '2024-07-01', '就业', 1, '2026-07-15 09:00:00'),
(2, 2, '腾讯科技', '前端开发工程师', '12000-20000', '互联网/IT', '深圳', '2024-07-15', '就业', 1, '2026-07-18 10:00:00'),
(3, 3, '普华永道', '审计助理', '8000-12000', '金融/会计', '上海', '2024-08-01', '就业', 1, '2026-07-20 11:00:00'),
(4, 4, '', '', '', '', '', NULL, '待业', 0, '2026-08-01 09:00:00'),
(5, 5, '宁波海关', '报关员', '6000-8000', '政府/公共服务', '宁波', '2026-06-01', '就业', 1, '2026-08-05 10:30:00'),
(6, 6, '浙江大学', '中文系研究生', '', '教育', '杭州', '2026-09-01', '升学', 1, '2026-08-10 14:00:00'),
(7, 7, '', '', '', '', '', NULL, '待业', 0, '2026-08-15 11:00:00'),
(8, 8, '', '', '', '', '', NULL, '待业', 0, '2026-08-20 09:00:00'),
(9, 9, '中国人民解放军', '义务兵', '', '军队', '', '2026-03-01', '入伍', 0, '2026-09-01 08:00:00'),
(10, 10, '', '', '', '', '', NULL, '待业', 0, '2026-09-05 10:00:00');

-- 就业信息变更日志
INSERT INTO employment_log (employment_id, graduate_id, change_field, old_value, new_value, change_time) VALUES
(1, 1, 'employment_status', '待业', '就业', '2026-07-15 09:00:00'),
(1, 1, 'company_name', '', '阿里巴巴集团', '2026-07-15 09:00:00'),
(2, 2, 'employment_status', '待业', '就业', '2026-07-18 10:00:00'),
(3, 3, 'employment_status', '待业', '就业', '2026-07-20 11:00:00'),
(5, 5, 'employment_status', '待业', '就业', '2026-08-05 10:30:00'),
(6, 6, 'employment_status', '待业', '升学', '2026-08-10 14:00:00'),
(9, 9, 'employment_status', '待业', '入伍', '2026-09-01 08:00:00');

-- 用人单位信息
INSERT INTO company (id, user_id, company_name, credit_code, contact_person, contact_phone, email, address, industry, scale, description, create_time) VALUES
(1, 14, '阿里巴巴集团控股有限公司', '91330100799655058B', '王招聘', '13700000001', 'hr@alibaba.com', '浙江省杭州市余杭区文一西路969号', '互联网/IT', '10000人以上', '全球领先的电子商务和科技公司', '2026-07-25 09:30:00'),
(2, 15, '深圳市腾讯计算机系统有限公司', '914403001922038216', '李招聘', '13700000002', 'hr@tencent.com', '广东省深圳市南山区科技中一路腾讯大厦', '互联网/IT', '10000人以上', '全球领先的互联网科技公司', '2026-08-02 10:00:00'),
(3, 16, '华为技术有限公司', '91440300279583537Y', '张招聘', '13700000003', 'hr@huawei.com', '广东省深圳市龙岗区坂田华为基地', '通信/电子', '10000人以上', '全球领先的ICT基础设施和智能终端提供商', '2026-08-08 11:15:00'),
(4, 17, '北京字节跳动科技有限公司', '91110108MA002GAR18', '赵招聘', '13700000004', 'hr@bytedance.com', '北京市海淀区北三环西路27号', '互联网/IT', '10000人以上', '全球领先的内容科技公司', '2026-09-05 09:00:00');

-- 招聘信息
INSERT INTO recruitment (id, company_id, job_title, job_description, salary_range, work_city, education_req, major_req, hire_count, deadline, status, create_time) VALUES
(1, 1, 'Java开发工程师', '负责后端系统开发，参与技术方案设计，具备良好的编码习惯和团队协作能力', '15000-25000', '杭州', '本科', '软件工程/计算机科学', 5, '2026-06-30', 1, '2026-08-01 09:00:00'),
(2, 1, '产品经理', '负责产品规划与设计，用户需求分析，产品迭代优化', '12000-20000', '杭州', '本科', '不限', 3, '2026-06-30', 1, '2026-08-05 10:00:00'),
(3, 2, '前端开发工程师', '负责Web前端开发，熟悉Vue/React框架，具备良好的用户体验意识', '12000-20000', '深圳', '本科', '计算机相关', 4, '2026-06-30', 1, '2026-08-10 11:00:00'),
(4, 2, '数据分析师', '负责业务数据分析，输出数据报告，支撑业务决策', '10000-18000', '深圳', '本科', '统计学/计算机/数学', 2, '2026-05-31', 1, '2026-08-15 14:00:00'),
(5, 3, '嵌入式软件工程师', '负责嵌入式系统开发，熟悉C/C++，有通信行业经验优先', '15000-30000', '深圳', '本科', '电子信息/计算机', 6, '2026-06-30', 1, '2026-08-20 09:00:00'),
(6, 3, '测试工程师', '负责软件测试，编写测试用例，自动化测试脚本开发', '10000-16000', '杭州', '本科', '软件工程/计算机', 3, '2026-05-31', 1, '2026-09-01 10:00:00'),
(7, 4, '算法工程师', '负责推荐算法研发，机器学习模型训练与优化', '20000-40000', '北京', '硕士', '计算机/人工智能', 2, '2026-06-30', 0, '2026-09-10 11:00:00');

-- 求职意向
INSERT INTO job_intention (id, graduate_id, expected_job, expected_city, expected_salary, expected_industry, self_introduction, create_time) VALUES
(1, 4, 'Java开发工程师', '杭州', '10000-15000', '互联网/IT', '软件工程专业毕业，熟悉Java、Spring Boot，有多个项目经验', '2026-08-05 09:00:00'),
(2, 7, '嵌入式工程师', '宁波', '8000-12000', '电子/通信', '电子信息工程专业，熟悉C语言和单片机开发', '2026-08-20 10:00:00'),
(3, 8, 'UI设计师', '杭州', '8000-15000', '互联网/IT', '视觉传达设计专业，熟练使用PS、AI、Figma等设计工具', '2026-09-01 11:00:00'),
(4, 10, '市场营销', '宁波', '6000-10000', '商业服务', '工商管理专业，有市场营销实习经验', '2026-09-10 14:00:00');

-- 就业指导资源
INSERT INTO guidance_resource (id, title, category, content, view_count, download_count, publisher_id, create_time) VALUES
(1, '2026年应届生就业政策解读', '政策解读', '详细解读2026年国家及浙江省应届毕业生就业优惠政策，包括社保补贴、创业扶持、基层就业奖励等。', 156, 42, 2, '2026-07-20 09:00:00'),
(2, '专业简历撰写指南', '简历模板', '包含简历撰写要点、排版技巧、常见错误避免、应届生简历模板等内容。', 230, 89, 2, '2026-07-25 10:30:00'),
(3, '面试技巧大全', '面试技巧', '涵盖结构化面试、无领导小组讨论、技术面试等各类面试场景的应对策略。', 198, 67, 2, '2026-08-01 14:00:00'),
(4, '公务员考试报考指南', '政策解读', '详细介绍国考、省考报考条件、流程、备考策略等信息。', 120, 35, 2, '2026-08-10 11:00:00'),
(5, '考研院校选择攻略', '其他', '分析热门院校报录比、专业选择建议、备考时间规划等。', 145, 28, 2, '2026-08-20 09:30:00');

-- 校友交流话题
INSERT INTO forum_topic (id, title, content, category, user_id, view_count, comment_count, create_time) VALUES
(1, '阿里巴巴Java岗面试经验分享', '分享一下我在阿里面试的经历。一共经历了4轮面试......技术面主要考察了JVM、并发编程、分布式系统等知识点。', '经验分享', 4, 325, 3, '2026-08-01 09:00:00'),
(2, '腾讯前端实习转正之路', '从实习到转正，分享我在腾讯的成长经历。实习期间主要负责......', '经验分享', 5, 256, 2, '2026-08-10 10:30:00'),
(3, '应届生如何选择第一份工作？', '马上毕业了，手上有几个offer不知道怎么选择。有没有学长学姐给点建议？', '求助交流', 7, 189, 4, '2026-08-20 14:00:00'),
(4, '考研还是就业？过来人的建议', '结合自己的经历，聊一聊考研和直接就业的利弊分析。', '职场心得', 6, 210, 3, '2026-09-01 11:00:00'),
(5, '宁波地区IT行业就业前景分析', '有没有在宁波做IT的校友？想了解一下宁波的IT就业情况和薪资水平。', '求助交流', 8, 167, 2, '2026-09-10 15:00:00');

-- 话题评论
INSERT INTO forum_comment (topic_id, user_id, content, create_time) VALUES
(1, 5, '感谢分享！请问一面的算法题是什么难度？', '2026-08-01 10:30:00'),
(1, 6, '收藏了，明年准备去试试', '2026-08-02 09:00:00'),
(1, 7, '大佬太强了，学习了', '2026-08-03 14:00:00'),
(2, 4, '腾讯的技术氛围怎么样？', '2026-08-11 09:30:00'),
(2, 8, '想问一下实习的时候是远程还是到岗？', '2026-08-12 11:00:00'),
(3, 4, '建议优先考虑成长空间，薪资其次', '2026-08-21 09:00:00'),
(3, 5, '选择大公司更稳，小公司更有机会', '2026-08-21 10:30:00'),
(3, 6, '行业很重要，选对行业比选对公司重要', '2026-08-22 14:00:00'),
(3, 9, '看个人情况吧，每个人追求不同', '2026-08-23 09:00:00'),
(4, 4, '如果目标是大厂研发岗，建议考研', '2026-09-02 10:00:00'),
(4, 7, '同意楼上，但也要看家庭经济情况', '2026-09-03 11:00:00'),
(4, 8, '我选择了直接就业，目前不后悔', '2026-09-04 09:30:00'),
(5, 4, '宁波IT行业发展还不错，特别是智能制造方向', '2026-09-11 09:00:00'),
(5, 10, '宁波的薪资比杭州低一些，但生活成本也低', '2026-09-12 10:30:00');

-- 通知公告
INSERT INTO notice (id, title, content, type, is_top, publisher_id, create_time) VALUES
(1, '关于开展2026届毕业生就业信息采集工作的通知', '各院系、全体2026届毕业生：为全面掌握毕业生就业状况，请于2026年8月31日前登录平台完善就业信息......', '就业通知', 1, 2, '2026-07-15 09:00:00'),
(2, '2026年浙江省高校毕业生就业补贴政策', '根据浙江省人社厅最新文件，2026年应届高校毕业生可享受以下就业补贴政策......', '政策公告', 1, 2, '2026-07-20 10:30:00'),
(3, '平台使用指南', '欢迎使用宁大科院毕业生信息跟踪与服务平台，本指南将帮助您快速了解平台各项功能......', '系统通知', 0, 1, '2026-07-25 14:00:00'),
(4, '2026秋季校园招聘会活动通知', '宁波大学科学技术学院2026秋季校园招聘会将于10月25日在体育馆举办......', '就业通知', 0, 2, '2026-09-15 09:00:00'),
(5, '关于完善毕业生档案信息的通知', '请2026届毕业生尽快核实个人档案信息，确保联系方式、就业状态等信息准确......', '系统通知', 0, 2, '2026-09-20 10:00:00'),
(6, '创业扶持政策宣讲会', '学校将邀请宁波市人社局专家举办创业扶持政策宣讲会，欢迎有创业意向的同学参加......', '政策公告', 0, 2, '2026-10-01 11:00:00');
