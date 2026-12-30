# 计算机学科在线作业系统

面向高校计算机类专业的在线作业平台，采用 **Spring Boot 4 + Vue 3** 前后端分离架构，覆盖管理员、教师、学生三类角色的完整作业业务闭环：教学组织维护 → 课程与授课班级配置 → 作业发布 → 学生在线提交 → 教师批阅评分 → 成绩与统计分析。

## 一、技术栈

| 层次 | 技术选型 |
| ---- | -------- |
| 后端 | JDK 23、Spring Boot 4.2.1、Spring Web MVC、Spring Data JPA（Hibernate 7）、Jakarta Validation、JJWT 0.12.6、BCrypt |
| 前端 | Vue 3.5（组合式 API）、Vite 6、Vue Router 4、Pinia 2、Element Plus 2.9、ECharts 5、Axios |
| 数据库 | MySQL 8.0（utf8mb4） |
| 部署 | Docker、Docker Compose、Nginx 1.27 |

## 二、目录结构

```
cs-homework/
├── backend/                 Spring Boot 后端工程
│   ├── src/main/java/com/jxust/homework/
│   │   ├── common/          统一响应、异常处理、JWT、拦截器、权限注解
│   │   ├── controller/      REST 接口（认证、用户、专业、班级、课程、作业、提交、公告、统计）
│   │   ├── dto/             请求与视图对象
│   │   ├── entity/          JPA 实体
│   │   ├── repository/      数据访问接口
│   │   └── service/         业务逻辑
│   ├── src/main/resources/application.yml
│   ├── Dockerfile
│   └── maven-settings.xml   容器内 Maven 阿里云镜像
├── frontend/                Vue 3 前端工程
│   ├── src/
│   │   ├── api/             Axios 封装与接口定义
│   │   ├── components/      统计卡片、ECharts 图表容器
│   │   ├── layouts/         主框架（侧边栏 + 顶栏，支持移动端抽屉菜单）
│   │   ├── router/          路由与角色守卫
│   │   ├── store/           Pinia 用户状态
│   │   ├── styles/          全局样式与响应式规则
│   │   ├── utils/           状态字典与时间格式化
│   │   └── views/           登录、注册、工作台及各角色业务页面
│   ├── Dockerfile
│   └── nginx.conf
├── db/
│   ├── 01_schema.sql        建表脚本
│   └── 02_data.sql          测试数据脚本
├── .idea/runConfigurations/
│   └── HomeworkApplication.xml  IDEA 一键启动配置（启动后自动打开 8081）
├── docker-compose.yml
└── README.md
```

> `backend/src/main/resources/static/` 为前端构建产物输出目录（由 `npm run build:server` 生成），属于编译结果，未包含在源码压缩包中。
```

## 三、功能概览

### 管理员
- 数据看板：学生/教师/专业/班级/课程/作业/提交总量、整体提交率、专业分布、成绩分布、最近提交
- 用户管理：分页查询、按角色/班级/关键字筛选、新增、编辑、重置密码、启用停用、删除（含业务约束校验）
- 专业管理、班级管理：增删改查与关联校验
- 课程管理：维护课程代码、学分学时、任课教师、面向专业、授课班级（多班级）、查看学生名单
- 通知公告：发布全校通知、管理全部通知

### 教师
- 工作台：授课课程、作业数、提交数、待批改数、平均分、成绩分布、最近提交
- 我的课程：课程卡片与课程详情（作业管理、学生名单、课程信息）
- 作业管理：发布/编辑/发布上线/截止/删除作业，设置满分、截止时间、是否允许迟交
- 作业批阅：查看提交内容、打分（0~满分校验）、填写评语，支持重新批阅
- 待批改作业：跨课程汇总待批阅提交，直接批阅
- 通知公告：在本人课程内发布课程通知

### 学生
- 学习面板：在修课程、待完成作业、已提交、已批阅、平均分、成绩趋势、待办作业
- 我的课程：课程卡片与最近通知
- 我的作业：按状态筛选、查看作业要求、在线提交（文本 + 附件）、查看成绩与评语
- 我的成绩：成绩列表、平均分/最高分统计、评语查看
- 个人中心：维护联系方式、修改密码

## 四、数据库与测试数据

- 建表脚本：`db/01_schema.sql`（8 张表：`major`、`clazz`、`sys_user`、`course`、`course_clazz`、`assignment`、`submission`、`announcement`）
- 测试数据：`db/02_data.sql`
  - 4 个专业：计算机科学与技术、软件工程、人工智能、网络工程
  - 10 个行政班级（2023—2025 级）
  - 70 个账号：2 名管理员、8 名教师、60 名学生
  - 12 门课程，课程与班级为多对多授课关系
  - 31 个作业（已结束 / 进行中 / 草稿三种状态）
  - 328 条提交记录，其中 180 条已完成批阅并带评语

演示账号（密码均为 `123456`）：

| 角色 | 账号 | 说明 |
| ---- | ---- | ---- |
| 管理员 | `admin` | wanono，全部管理权限 |
| 管理员 | `jiaowu` | 陈立，教务处账号 |
| 教师 | `teacher01` | 张伟，Java Web应用开发、Web前端开发技术 |
| 教师 | `teacher07` | 孙倩，人工智能导论、机器学习 |
| 学生 | `student11` | 王文，计算机科学与技术231班 |
| 学生 | `student01` | 计算机科学与技术251班 |

## 五、本地运行

前端构建产物集成在 Spring Boot 的 `src/main/resources/static` 中，**只需启动后端**即可通过 <http://localhost:8081> 使用完整界面；Vite 开发服务器仅在前端调试时可选使用。

### 1. 准备数据库

```bash
mysql -u root -p -P 3307 < db/01_schema.sql
mysql -u root -p -P 3307 < db/02_data.sql
```

脚本默认创建数据库 `cs_homework`。本地应用使用账号 `cshw / cshw_2026`（已在脚本执行后手动创建），也可通过环境变量覆盖。

### 2. 构建前端到后端静态目录（源码包解压后首次运行需执行一次）

```bash
cd frontend
npm install
npm run build:server
```

该命令会把 Vue 构建产物输出到 `backend/src/main/resources/static`。构建产物属于编译结果，未包含在源码压缩包中。

### 3. 启动后端（默认端口 8081）

```bash
cd backend
mvn clean package -DskipTests
java -jar target/cs-homework-1.0.0.jar
```

浏览器访问 <http://localhost:8081>。后端已配置 SPA 路由回退，直接在地址栏访问 `/student/assignments` 等前端路由也能正常打开。

可通过环境变量覆盖数据库连接：

```
DB_HOST=127.0.0.1  DB_PORT=3307  DB_NAME=cs_homework
DB_USERNAME=cshw  DB_PASSWORD=cshw_2026  SERVER_PORT=8081
APP_OPEN_BROWSER=false
```

### 4. 可选：Vite 开发模式（5173 端口）

修改前端代码时可用热更新模式，`/api` 与 `/uploads` 已代理到 8081：

```bash
cd frontend
npm run dev
```

浏览器访问 <http://localhost:5173>。日常使用和演示建议直接访问 8081。

## 六、Docker 部署

```bash
docker compose up -d --build
```

| 服务 | 容器端口 | 宿主机端口 | 说明 |
| ---- | -------- | ---------- | ---- |
| frontend | 80 | 8082 | Nginx 托管前端静态资源，并反向代理 `/api`、`/uploads` |
| backend | 8080 | 8081 | Spring Boot 服务 |
| mysql | 3306 | 3308 | MySQL 8.0，首次启动自动执行 `db/` 下的初始化脚本 |

启动完成后访问 <http://localhost:8082>，使用上表演示账号登录。后端容器内监听 8080 并映射到宿主机 8081，也可直接访问 <http://localhost:8081> 使用后端集成的界面。数据库数据持久化在 `mysql-data` 卷，上传附件持久化在 `upload-data` 卷。

已在本机 Windows 11 + Docker Desktop（WSL2 后端，Docker Engine 29.10）实测：`docker compose up -d --build` 后 MySQL 健康检查通过，后端约 7 秒启动，三个容器均为运行状态，8081、8082 页面与接口可正常登录访问。首次构建会在容器内下载 Maven 依赖，耗时较长；如拉取基础镜像超时，可在 Docker Desktop 的 Docker Engine 配置中增加 `registry-mirrors`（例如 `https://docker.1ms.run`、`https://docker.m.daocloud.io`）后重启引擎。

数据库脚本首部已加入 `SET NAMES utf8mb4`，容器字符集与排序规则统一为 `utf8mb4` / `utf8mb4_unicode_ci`，首次初始化即可正确导入中文数据。如果之前用旧脚本生成过数据卷并出现中文乱码，执行 `docker compose down -v` 后重新 `docker compose up -d`，让 MySQL 重新执行初始化脚本即可。

## 七、接口约定

- 统一响应：`{ "code": 0, "message": "ok", "data": ... }`，`code` 非 0 表示业务失败
- 认证方式：登录后返回 JWT，后续请求携带 `Authorization: Bearer <token>`
- 主要接口分组：`/api/auth`、`/api/users`、`/api/majors`、`/api/classes`、`/api/courses`、`/api/assignments`、`/api/submissions`、`/api/announcements`、`/api/stats`、`/api/files`

## 八、界面截图

运行截图、系统结构图与课程设计报告随课程作业单独提交，未包含在本源码仓库中；仓库仅保留可运行的前后端源码、数据库脚本与部署配置。登录注册、管理员看板与管理页、教师工作台与批阅页、学生作业与成绩页及移动端效果均可在本地运行后直接查看。

## 九、在 IDEA 中运行

### 1. 打开项目

用 IDEA 选择 **File → Open**，打开项目根目录 `d:\JavaWeb\cs-homework`。根目录本身不是 Maven 工程，需要再右键 `backend/pom.xml`，选择 **Add as Maven Project**（或在右侧 Maven 面板点击 `+` 添加该 pom），等待依赖下载完成。

### 2. 配置 JDK 与 Maven

- **File → Project Structure → Project**：SDK 选择 **JDK 23**，Language level 选择 23。
- **File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors**：勾选 **Enable annotation processing**（实体类使用 Lombok，未开启会提示找不到 getter/setter）。
- **File → Settings → Build Tools → Maven**：Maven home 使用 IDEA 自带版本即可；User settings file 建议指向 `C:\Users\<用户名>\.m2\settings.xml`（已配置阿里云镜像）；**Runner → JRE** 选择 JDK 23。

### 3. 一键启动（推荐）

项目已在 `.idea/runConfigurations/HomeworkApplication.xml` 中预置运行配置 **“HomeworkApplication（启动并打开界面）”**。用 IDEA 打开项目并导入 Maven 后，在右上角运行配置下拉框选择该配置并点击运行即可：

- 主启动类：`com.jxust.homework.HomeworkApplication`
- 文件路径：`backend/src/main/java/com/jxust/homework/HomeworkApplication.java`
- 该配置设置了环境变量 `APP_OPEN_BROWSER=true`，启动完成后自动用默认浏览器打开 <http://127.0.0.1:8081>，前端界面由 Spring Boot 直接托管，无需再启动 Vite。

若运行配置提示模块不匹配，编辑该配置把 Module 选择为 `backend`（或 `cs-homework`）即可；也可以直接右键 `HomeworkApplication` → **Run**，然后手动访问上述地址。

默认配置已内置，无需额外设置即可连接本机数据库（`127.0.0.1:3307/cs_homework`，账号 `cshw / cshw_2026`），服务端口为 **8081**。若需覆盖，可在运行配置的 **Environment variables** 中填写：

```
DB_HOST=127.0.0.1;DB_PORT=3307;DB_NAME=cs_homework;DB_USERNAME=cshw;DB_PASSWORD=cshw_2026;SERVER_PORT=8081;APP_OPEN_BROWSER=true
```

启动成功控制台会输出 `系统访问地址：http://127.0.0.1:8081` 与 `Started HomeworkApplication`，也可访问 <http://127.0.0.1:8081/api/health> 验证，返回 `{"code":0,"message":"ok","data":"ok"}`。

> 数据库需先执行 `db/01_schema.sql` 与 `db/02_data.sql`，并确保存在可访问 `cs_homework` 库的账号 `cshw / cshw_2026`（本机已创建）。
> 若 `backend/src/main/resources/static` 不存在（如刚解压源码包），先在 `frontend` 目录执行 `npm install && npm run build:server`，把前端构建产物放入后端静态目录。

### 4. 可选：前端开发模式

仅在需要修改前端代码时使用。IDEA 底部 **Terminal** 执行：

```bash
cd frontend
npm run dev
```

访问 <http://localhost:5173>，Vite 会把 `/api` 与 `/uploads` 代理到 `http://127.0.0.1:8081`。日常演示直接用 8081 即可。

### 5. 登录体验

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |
| 教师 | `teacher01` | `123456` |
| 学生 | `student11` | `123456` |

常见问题：8081 被占用时修改环境变量 `SERVER_PORT`；提示 Lombok 方法不存在时检查注解处理是否开启；数据库连接失败时确认 MySQL 监听 3307 且 `cshw` 账号已授权。
