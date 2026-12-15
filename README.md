# 基于SpringBoot+Vue的宁大科院毕业生信息跟踪与服务平台的设计与实现

**项目编号** `A-113`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-113，基于SpringBoot+Vue的宁大科院毕业生信息跟踪与服务平台的设计与实现」。具体材料以回复为准。

## 项目简介

基于SpringBoot的宁大科院毕业生信息跟踪与服务平台，聚焦学校、毕业生、用人单位三方核心需求，打造集信息跟踪、就业服务、校友交流、数据统计于一体的综合性服务系统。

为管理员提供就业、用户、专业、招聘、菜单、角色等后台管理能力，保证基础数据可维护、业务记录可追溯。

在部署上只依赖 JDK 运行环境与 MySQL，不引入 Redis、消息队列等中间件，保证在单机上可完整运行。

#### 适用角色

- **系统管理员**　系统最高权限，负责菜单管理、角色管理、用户管理等系统配置。
- **学校管理员（就业办）**　负责用户审核、就业信息管理、就业通知发布、数据统计分析。
- **学校管理员（教务处）**　负责核验毕业生学籍信息、同步专业分布数据、为专业建设提供就业数据支撑。
- **毕业生**　注册登录、完善个人信息、更新就业状态、浏览招聘信息、参与校友交流。
- **用人单位**　注册登录、发布招聘信息、筛选简历、管理单位信息。
- 菜单根据角色权限动态获取。

#### 核心功能

**登录注册**

- 支持多角色登录（毕业生、管理员、用人单位）。
- **毕业生注册**　填写姓名、学号、院系、专业、班级、手机号、邮箱、密码。
- **用人单位注册**　填写企业名称、统一社会信用代码、联系人、联系电话、邮箱、密码。
- 管理员由系统管理员创建，不开放注册。
- 登录使用用户名+密码，JWT token认证。

**用户管理（管理员）**

用户审核（毕业生、用人单位注册审核）。按角色、状态、院系等条件筛选。

上传头像（图片上传组件，头像同步显示在右上角）。

**毕业生信息管理**

- **毕业生基本信息录入与编辑**　姓名、性别、学号、院系、专业、班级、入学年份、毕业年份、联系电话、邮箱、籍贯。
- 支持按院系、专业、年级、姓名等条件筛选查询。

**就业信息管理**

- **就业信息录入**　就业单位、岗位名称、薪资范围、所属行业、工作城市、入职时间。
- **就业状态分类管理**　就业、待业、升学、创业、入伍、出国深造。
- 就业信息历史记录追溯（信息更新日志）。
- 管理员可查看所有毕业生就业信息，按多维度筛选。
- 毕业生可维护自己的就业信息。

**就业指导**

- **就业指导资源管理**　政策解读、简历模板、面试技巧等。
- 管理员发布/编辑/删除就业指导资源。

**招聘对接**

- **用人单位发布招聘信息**　职位名称、岗位描述、薪资范围、工作地点、学历要求、专业要求、招聘人数、截止日期。
- 招聘信息列表展示（分页、搜索）。
- **毕业生求职意向管理**　期望岗位、期望城市、期望薪资、期望行业。
- 求职意向与招聘信息匹配推荐。

- **管理员发布通知公告**　标题、内容、类型、附件。

按院系、专业、年份等维度统计。

隐藏菜单管理选项（在菜单管理和分配菜单中不显示菜单管理选项）。

- **专业信息管理**　增删改查，关联院系。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/02.jpg)

[![用户注册页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/03.jpg)
[![用户登录页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/04.jpg)

[![菜单管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/05.jpg)
[![用户审核页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/06.jpg)

[![毕业生信息管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/07.jpg)
[![就业信息管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/08.jpg)

[![毕业生首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/09.jpg)
[![数据报表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-113/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-113」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
