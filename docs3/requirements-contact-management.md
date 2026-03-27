# 联系人管理 — 需求设计书

> 本文档结构遵循 [requirements-design-template.md](requirements-design-template.md)。

## 文档信息

| 项目 | 内容 |
| ---- | ---- |
| 文档标题 | 联系人管理 |
| 版本 | v0.1 |
| 关联模块 | 客户管理（`customers`） |
| 修订记录 | v0.1 初稿：定义多联系人模型与 API 草案 |

## 背景与目标

当前 `customers` 表将姓名、电话、邮件等放在同一客户记录上，适用于「一单点联系人」场景。实际业务中，同一客户公司往往存在多位对接人（决策人、经办人、财务等）。本模块目标为：**在客户维度下维护多条联系人记录**，支持主联系人标识与基础联络信息，与现有客户列表/详情解耦扩展，而不强制一次性废弃客户表上的 `phone` / `email` 字段。

## 范围

### 本期包含（In Scope）

- 联系人与客户的从属关系（多对一）。
- 联系人的增删改查；同一客户下「主联系人」唯一性校验。
- 客户详情（或子页）中联系人列表与弹窗表单。
- 列表分页与按关键字（姓名、电话等）筛选（若实现列表 API）。

### 本期不包含（Out of Scope）

- 联系人与订单、拜访记录等业务单据的关联。
- 重复联系人合并、从外部通讯录同步。
- 客户表字段迁移策略的强制上线脚本（仅在本文档给出推荐策略文字说明）。

## 术语

| 术语 | 定义 |
| ---- | ---- |
| 客户 | 对应 `customers` 表一条记录，通常为公司或组织主体。 |
| 联系人 | 隶属于某一客户的人员记录，具有职务、部门、电话等。 |
| 主联系人 | 同一客户下标记为 `is_primary = true` 的一条联系人，业务上优先展示。 |

## 用户与权限

与现有系统一致：已登录用户（JWT）可访问接口；**细粒度角色（如仅看自己负责客户）暂不定义**，后续可与客户负责人字段等一并扩展。

## 功能需求

### 用例 / 用户故事

1. 作为销售，我可以在某客户下新增多名联系人并编辑其职务与电话，以便区分对接窗口。
2. 作为销售，我可以指定一名主联系人，以便在列表或卡片上默认展示。
3. 作为运营，我可以删除已离职联系人，以便保持数据准确。

### 界面与交互要点

- **列表**：位于客户详情内嵌表格或「联系人」子标签；列建议：姓名、职务、部门、电话、邮箱、是否主联系人、操作（编辑/删除）。
- **表单**：新建/编辑抽屉或对话框；字段见数据模型；校验证件格式可为弱校验（非阻塞国际格式）。
- **主联系人**：勾选「设为主联系人」时，后端将同客户其他联系人的 `is_primary` 自动置为 false（事务内完成）。

## 数据模型（概念与表草案）

```mermaid
erDiagram
  customers ||--o{ customer_contacts : has
  customers {
    bigint id PK
  }
  customer_contacts {
    bigint id PK
    bigint customer_id FK
    varchar name
    varchar title
    varchar department
    varchar phone
    varchar email
    boolean is_primary
    varchar remark
    datetime created_at
    datetime updated_at
  }
```

**表 `customer_contacts`（草案）**

| 列名 | 类型 | 说明 |
| ---- | ---- | ---- |
| id | BIGINT PK AI | 主键 |
| customer_id | BIGINT FK，NOT NULL | 关联 `customers.id`，删除客户时级联删除或阻止（实现时二选一，建议 **阻止删除有联系人的客户** 或 **级联删除**，文档层面需与产品确认；默认建议级联删除联系人）。 |
| name | VARCHAR(128) NOT NULL | 姓名 |
| title | VARCHAR(64) | 职务 |
| department | VARCHAR(128) | 部门 |
| phone | VARCHAR(32) | 电话 |
| email | VARCHAR(128) | 邮箱 |
| is_primary | TINYINT(1) NOT NULL DEFAULT 0 | 是否主联系人 |
| remark | VARCHAR(512) | 备注 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

**与现有 `customers.phone` / `email` 的推荐策略**

- **推荐**：联系人表为人员联络的权威来源；`customers` 上字段保留为「客户层级摘要/主档电话」（可与主联系人同步，首期可不同步，仅文档说明不一致可能性）。
- **迁移**：不要求首期自动迁移历史数据；可在后续提供一次性脚本或运营手工补录。

## API 草案

资源名为复数；路径前缀 `/api`。

| 方法 | 路径 | 说明 |
| ---- | ---- | ---- |
| GET | `/api/customers/{customerId}/contacts` | 该客户下联系人列表；支持查询参数 `page`、`size`；响应含 `items`、`total`。可选 `keyword` 过滤姓名/电话。客户不存在 → **404**。 |
| POST | `/api/customers/{customerId}/contacts` | 新建联系人；Body 为 DTO（与表字段对应，不含 id）。若 `is_primary=true`，同客户其他记录取消主标记。 |
| GET | `/api/contacts/{id}` | 单条联系人；不存在 → **404**。 |
| PUT | `/api/contacts/{id}` | 更新；若 `is_primary=true`，同上处理唯一主联系人。 |
| DELETE | `/api/contacts/{id}` | 删除；成功返回 **204** 或无 body **200**（与项目现有风格一致）。 |

**错误约定**：参数校验失败 **400** + `fieldErrors`；未认证 **401**；与 [AGENTS.md](../AGENTS.md) 一致。

## 验收标准

- 某客户下可创建多条联系人，`GET` 列表总条数与数据库一致。
- 同一客户仅允许一条 `is_primary=true`；多次设主后查询结果满足唯一性。
- `customerId` 无效时列表/创建接口返回 **404**。
- 非法邮箱/超长字段返回 **400**（若 DTO 已加校验）。

## 非功能与约束

遵循 [AGENTS.md](../AGENTS.md)：Controller → Service → Mapper；分页采用 `LIMIT`/`OFFSET` + `COUNT(*)`；表结构变更仅通过 Flyway；MyBatis 动态 SQL 使用 XML `<where>` / `<if>`。
