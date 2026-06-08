# 宿舍管理系统 - 项目设计文档

## 系统架构

```mermaid
flowchart TD
    A[用户界面 User Interface\nJava Swing] --> B[服务层 Service Layer]
    B --> C[数据访问层 DAO Layer]
    C --> D[(MySQL Database)]

    A --> A1[登录模块]
    A --> A2[管理员面板]
    A --> A3[学生面板]
    A --> A4[维修人员面板]

    B --> B1[UserService]
    B --> B2[StudentService]
    B --> B3[RoomService]
    B --> B4[FeeService]
    B --> B5[RepairService]
    B --> B6[NightCheckService]
    B --> B7[HygieneService]
    B --> B8[LogService]

    C --> C1[UserDao]
    C --> C2[StudentDao]
    C --> C3[RoomDao]
    C --> C4[FeeDao]
    C --> C5[RepairRequestDao]
    C --> C6[NightCheckDao]
    C --> C7[HygieneInspectionDao]
    C --> C8[OperationLogDao]
```

## ER图

```mermaid
erDiagram
    sys_user {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password
        VARCHAR real_name
        VARCHAR role
        VARCHAR phone
        INT status
        DATETIME created_at
        DATETIME updated_at
    }

    building {
        BIGINT id PK
        VARCHAR name
        INT floors
        VARCHAR description
        DATETIME created_at
    }

    room {
        BIGINT id PK
        BIGINT building_id FK
        INT floor
        VARCHAR room_number
        INT capacity
        INT current_count
        VARCHAR status
        DATETIME created_at
    }

    student {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR student_no UK
        VARCHAR name
        VARCHAR gender
        VARCHAR grade
        VARCHAR major
        VARCHAR class_name
        VARCHAR phone
        BIGINT room_id FK
        DATE check_in_date
        DATETIME created_at
        DATETIME updated_at
    }

    fee {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT room_id FK
        DECIMAL amount
        VARCHAR fee_type
        VARCHAR status
        VARCHAR semester
        VARCHAR description
        DATETIME created_at
        DATETIME paid_at
    }

    repair_request {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT room_id FK
        VARCHAR title
        TEXT description
        VARCHAR status
        BIGINT maintenance_user_id FK
        VARCHAR priority
        DATETIME created_at
        DATETIME assigned_at
        DATETIME completed_at
        TEXT feedback
        INT rating
    }

    night_check {
        BIGINT id PK
        BIGINT building_id FK
        BIGINT checker_id FK
        DATE check_date
        VARCHAR remark
        DATETIME created_at
    }

    night_check_detail {
        BIGINT id PK
        BIGINT night_check_id FK
        BIGINT student_id FK
        BIGINT room_id FK
        VARCHAR status
        VARCHAR remark
    }

    hygiene_inspection {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT inspector_id FK
        INT score
        VARCHAR description
        DATE inspection_date
        DATETIME created_at
    }

    operation_log {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR username
        VARCHAR operation
        VARCHAR module
        TEXT detail
        DATETIME created_at
    }

    sys_user ||--o{ student : "one user has one student"
    building ||--o{ room : "contains"
    room ||--o{ student : "accommodates"
    student ||--o{ fee : "has fees"
    room ||--o{ fee : "associated"
    student ||--o{ repair_request : "submits"
    room ||--o{ repair_request : "located in"
    sys_user ||--o{ repair_request : "assigned to (maintenance)"
    building ||--o{ night_check : "checked in"
    sys_user ||--o{ night_check : "checked by"
    night_check ||--o{ night_check_detail : "contains"
    student ||--o{ night_check_detail : "checked student"
    room ||--o{ night_check_detail : "checked room"
    room ||--o{ hygiene_inspection : "inspected"
    sys_user ||--o{ hygiene_inspection : "inspected by"
    sys_user ||--o{ operation_log : "operated by"
```

## 接口清单

### UserService 用户服务

| 方法 | 说明 |
|------|------|
| `login(username, password)` | 用户登录验证 |
| `findAll()` | 查询所有用户 |
| `findById(id)` | 根据ID查询用户 |
| `save(user)` | 新增用户 |
| `update(user)` | 修改用户信息 |
| `delete(id)` | 删除用户 |
| `resetPassword(id)` | 重置密码 |

### StudentService 学生服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有学生 |
| `search(keyword)` | 关键字搜索学生 |
| `findById(id)` | 根据ID查询学生 |
| `findByUserId(userId)` | 根据用户ID查询学生 |
| `save(student)` | 新增学生 |
| `update(student)` | 修改学生信息 |
| `delete(id)` | 删除学生 |
| `assignRoom(studentId, roomId)` | 分配宿舍 |
| `removeFromRoom(studentId)` | 退出宿舍 |
| `count()` | 统计学生总数 |

### BuildingService 楼栋服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有楼栋 |
| `findById(id)` | 根据ID查询楼栋 |
| `save(building)` | 新增楼栋 |
| `update(building)` | 修改楼栋信息 |
| `delete(id)` | 删除楼栋 |

### RoomService 房间服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有房间 |
| `findByBuildingId(buildingId)` | 根据楼栋ID查询房间 |
| `findById(id)` | 根据ID查询房间 |
| `findAvailable()` | 查询可用房间 |
| `save(room)` | 新增房间 |
| `update(room)` | 修改房间信息 |
| `delete(id)` | 删除房间 |

### FeeService 费用服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有费用记录 |
| `findByStudentId(studentId)` | 根据学生ID查询费用 |
| `findByStatus(status)` | 根据状态查询费用 |
| `findById(id)` | 根据ID查询费用 |
| `save(fee)` | 新增费用记录 |
| `update(fee)` | 修改费用记录 |
| `delete(id)` | 删除费用记录 |
| `markAsPaid(id)` | 标记为已缴费 |

### RepairService 报修服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有报修记录 |
| `findByStudentId(studentId)` | 根据学生ID查询报修 |
| `findByMaintenanceUserId(userId)` | 根据维修人员ID查询任务 |
| `findByStatus(status)` | 根据状态查询报修 |
| `findById(id)` | 根据ID查询报修 |
| `save(repairRequest)` | 提交报修请求 |
| `update(repairRequest)` | 修改报修请求 |
| `assign(id, maintenanceUserId)` | 分配维修人员 |
| `complete(id)` | 完成维修 |
| `countByStatus(status)` | 按状态统计数量 |

### NightCheckService 查寝服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有查寝记录 |
| `findById(id)` | 根据ID查询查寝 |
| `save(nightCheck, details)` | 新增查寝记录及明细 |
| `findDetailsByCheckId(checkId)` | 查询查寝明细 |

### HygieneService 卫生检查服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有卫生检查记录 |
| `findById(id)` | 根据ID查询检查记录 |
| `save(inspection)` | 新增卫生检查 |
| `update(inspection)` | 修改卫生检查 |
| `delete(id)` | 删除卫生检查 |

### LogService 操作日志服务

| 方法 | 说明 |
|------|------|
| `findAll()` | 查询所有操作日志 |
| `search(keyword)` | 关键字搜索日志 |
| `findByUserId(userId)` | 根据用户ID查询日志 |

## UI/UX规范

| 规范项 | 值 | 说明 |
|--------|-----|------|
| 主色调 | `#4A90D9` | 品牌蓝色，用于主要按钮、链接、选中态 |
| 成功色 | `#00B894` | 用于成功状态、完成标识 |
| 警告色 | `#FDCB6E` | 用于警告提示、待处理状态 |
| 危险色 | `#E17055` | 用于错误提示、删除操作、未缴费状态 |
| 辅助色 | `#6C5CE7` | 紫色，用于进行中状态 |
| 主背景 | `#F0F2F5` | 页面主背景色 |
| 卡片背景 | `#FFFFFF` | 卡片与表格背景 |
| 主文字色 | `#2D3436` | 标题与正文文字颜色 |
| 次文字色 | `#636E72` | 辅助说明文字、标签文字 |
| 边框色 | `#DFE6E9` | 分割线、表格边框 |
| 侧边栏背景 | `#2C3E50` | 深色侧边导航栏 |
| 字体 | Microsoft YaHei | 全局中文字体 |
| 标题字号 | 20px | 页面主标题 |
| 副标题字号 | 16px | 卡片标题、区域标题 |
| 正文字号 | 14px | 表格内容、表单标签 |
| 小字字号 | 12px | 辅助信息、标签文字 |
| 卡片圆角 | 10px | 所有圆角卡片统一圆角 |
| 内间距 | 16px | 统一内边距 |
| 侧边栏宽度 | 220px | 左侧导航栏固定宽度 |
| 头部高度 | 55px | 顶部导航栏高度 |
