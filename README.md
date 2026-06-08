## How to Run

### 环境要求

- **Java 17+**（必须，低于 17 会编译报错 `无效的目标版本: 17`）
- Maven 3.8+
- Docker & Docker Compose

### 环境安装

#### macOS

```bash
# 安装 Java 17
brew install openjdk@17

# 配置环境变量（写入 ~/.zshrc 永久生效）
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# 安装 Maven（如未安装）
brew install maven

# 验证版本
java -version   # 应显示 openjdk version "17.x.x"
mvn --version   # 应显示 Java version: 17.x.x
```

#### Windows

1. 下载并安装 [Eclipse Temurin JDK 17](https://adoptium.net/temurin/releases/?version=17)，安装时勾选"设置 JAVA_HOME 环境变量"
2. 下载并解压 [Apache Maven](https://maven.apache.org/download.cgi)，将 `bin` 目录添加到系统 `PATH`
3. 打开新终端验证：

```bash
java -version   # 应显示 openjdk version "17.x.x"
mvn --version   # 应显示 Java version: 17.x.x
```

### 启动步骤

1. 启动 MySQL 数据库：

```bash
docker-compose up -d
```

2. 等待数据库初始化完成（约15秒），然后进入项目目录构建并运行：

```bash
cd frontend-admin
mvn clean package -DskipTests
java -jar target/dormitory-admin-1.0.0.jar
```

3. 本地调试（可选）：

```bash
cd frontend-admin
mvn compile exec:java
```

### 常见问题

| 问题 | 原因 | 解决方法 |
|------|------|----------|
| `Fatal error compiling: 无效的目标版本: 17` | Java 版本低于 17 | 安装 Java 17+，参考上方「环境安装」 |
| `mvn: command not found` | 未安装 Maven | macOS: `brew install maven`；Windows: 下载解压并配置 PATH |
| 数据库连接失败 | MySQL 未启动或端口冲突 | 确认 `docker-compose up -d` 已执行且 3307 端口未被占用 |
| `The goal you specified requires a project to execute` | 在错误目录下执行 mvn | 确保先 `cd frontend-admin` 再执行 mvn 命令 |

### 注意事项

- 本项目为 Java Swing 桌面应用，需要图形界面环境运行，**不能在 Docker 容器内运行**
- `docker-compose up -d` 仅启动 MySQL 数据库，应用本身需要在本机构建运行
- 首次启动时 Docker 会自动执行数据库初始化脚本
- 数据库使用宿主机端口 **3307**（避免 3306 被占用），确保 3307 未被占用
- **在不修改核心代码的前提下**，按上述步骤即可完成启动与功能验证；若数据库地址/账号与默认不一致，仅需修改 `frontend-admin/src/main/resources/application.properties` 中的 `db.url`、`db.username`、`db.password`

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL 数据库 | **3307**（映射容器内 3306） | 数据存储服务，utf8mb4 编码 |
| 宿舍管理系统 | 桌面应用（无端口） | Java Swing 图形界面，本地运行 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 学生 | student1 | 123456 |
| 学生 | student2 | 123456 |
| 维修人员 | maintenance1 | 123456 |

## 题目内容

帮我用Java语言编写一个宿舍管理系统，要求使用外接数据库，使用图形界面，宿舍管理系统包括1.用户角色：管理员、学生、维修人员 
2.核心功能： 
学生信息管理 
宿舍分配与调整 
住宿费用管理 
维修报修系统 
夜不归宿查寝 
宿舍卫生检查

---

## 项目简介

宿舍管理系统是一个基于 Java Swing 的桌面应用程序，使用 MySQL 作为外接数据库，采用 FlatLaf 现代化扁平风格主题，提供完整的宿舍管理功能。

### 题目核心需求与实现对照

| 题目要求 | 实现位置与说明 |
|----------|----------------|
| 用户角色：管理员、学生、维修人员 | 登录后按角色展示不同菜单；管理员 9 项、学生 3 项、维修人员 1 项，权限与菜单一致 |
| 学生信息管理 | 管理员端「学生管理」：增删改查、搜索、学号/姓名/手机号校验；学生端「个人信息」只读展示 |
| 宿舍分配与调整 | 「学生管理」中新增/编辑学生时可选择宿舍房间；支持按楼栋筛选房间、显示剩余床位 |
| 住宿费用管理 | 管理员端「费用管理」：费用录入、按状态筛选、标记已缴；学生端「费用查询」：查看本人费用与待缴总额 |
| 维修报修系统 | 学生端「在线报修」提交报修；管理员端「报修管理」分配维修人员、完成维修；维修人员端「维修任务」处理与完成 |
| 夜不归宿查寝 | 管理员端「查寝管理」：按楼栋与日期新增查寝，记录每名学生状态（在寝/缺寝/晚归/请假），可查缺寝人数与明细 |
| 宿舍卫生检查 | 管理员端「卫生检查」：按房间与日期录入检查，总分与分项（整洁度、物品摆放、通风、安全）可编辑，支持按房间查询历史 |

### 项目结构（与当前仓库一致）

```
label-02486/
├── README.md
├── docker-compose.yml
├── .gitignore
├── docs/
│   └── project_design.md                  # 项目设计文档
└── frontend-admin/
    ├── pom.xml                            # Maven 构建配置
    ├── Dockerfile
    └── src/main/
        ├── java/com/dormitory/
        │   ├── DormitoryApp.java          # 应用入口
        │   ├── config/
        │   │   ├── AppConstants.java      # 应用常量
        │   │   └── DatabaseConfig.java    # 数据库连接配置（HikariCP）
        │   ├── entity/                    # 数据实体类
        │   │   ├── Building.java
        │   │   ├── Fee.java
        │   │   ├── HygieneInspection.java
        │   │   ├── NightCheck.java
        │   │   ├── NightCheckDetail.java
        │   │   ├── OperationLog.java
        │   │   ├── RepairRequest.java
        │   │   ├── Room.java
        │   │   ├── Student.java
        │   │   └── User.java
        │   ├── dao/                       # 数据访问层（JDBC）
        │   │   ├── BuildingDao.java
        │   │   ├── FeeDao.java
        │   │   ├── HygieneInspectionDao.java
        │   │   ├── NightCheckDao.java
        │   │   ├── OperationLogDao.java
        │   │   ├── RepairRequestDao.java
        │   │   ├── RoomDao.java
        │   │   ├── StudentDao.java
        │   │   └── UserDao.java
        │   ├── service/                   # 业务逻辑层
        │   │   ├── BuildingService.java
        │   │   ├── FeeService.java
        │   │   ├── HygieneService.java
        │   │   ├── LogService.java
        │   │   ├── NightCheckService.java
        │   │   ├── RepairService.java
        │   │   ├── RoomService.java
        │   │   ├── StudentService.java
        │   │   └── UserService.java
        │   ├── ui/                        # 界面层（Swing）
        │   │   ├── LoginFrame.java        # 登录窗口
        │   │   ├── MainFrame.java         # 主窗口框架
        │   │   ├── component/             # 通用 UI 组件
        │   │   │   ├── HeaderPanel.java
        │   │   │   ├── RoundedPanel.java
        │   │   │   ├── SidebarPanel.java
        │   │   │   ├── StatsCard.java
        │   │   │   └── Toast.java
        │   │   └── panel/                 # 功能面板
        │   │       ├── DashboardPanel.java        # 仪表盘
        │   │       ├── StudentManagePanel.java    # 学生管理
        │   │       ├── BuildingManagePanel.java   # 楼栋管理
        │   │       ├── RoomManagePanel.java       # 宿舍管理
        │   │       ├── FeeManagePanel.java        # 费用管理（管理员）
        │   │       ├── RepairManagePanel.java     # 报修管理（管理员）
        │   │       ├── NightCheckPanel.java       # 查寝管理
        │   │       ├── HygienePanel.java          # 卫生检查
        │   │       ├── OperationLogPanel.java     # 操作日志
        │   │       ├── MyInfoPanel.java           # 个人信息（学生）
        │   │       ├── MyFeePanel.java            # 费用查询（学生）
        │   │       ├── MyRepairPanel.java         # 在线报修（学生）
        │   │       └── MaintenanceTaskPanel.java  # 维修任务（维修人员）
        │   └── util/                      # 工具类
        │       ├── DateUtil.java          # 日期处理
        │       ├── PasswordUtil.java      # 密码加密
        │       ├── SessionManager.java    # 会话管理
        │       ├── TableLoadingUtil.java  # 表格加载动画
        │       ├── TableTooltipUtil.java  # 表格提示工具
        │       └── ValidationUtil.java    # 输入校验
        └── resources/
            ├── application.properties     # 数据库等配置
            ├── logback.xml                # 日志配置
            └── sql/
                └── schema.sql             # 数据库初始化脚本
```

说明：本系统为 **桌面应用**，无前端 8081/后端 8080 端口；仅 MySQL 使用宿主机端口 3307。

### 技术栈

- **语言**: Java 17
- **GUI框架**: Java Swing + FlatLaf (现代扁平化UI)
- **数据库**: MySQL 8.0
- **连接池**: HikariCP
- **构建工具**: Maven
- **日志**: SLF4J + Logback
- **容器化**: Docker + Docker Compose

### 系统角色

| 角色 | 功能模块 |
|------|----------|
| 管理员 | 仪表盘、学生管理、楼栋管理、宿舍管理、费用管理、报修管理、查寝管理、卫生检查、操作日志 |
| 学生 | 个人信息、费用查询、在线报修 |
| 维修人员 | 维修任务管理 |
