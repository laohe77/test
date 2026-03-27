# 客户标签 — 需求设计书

> 本文档结构遵循 [requirements-design-template.md](requirements-design-template.md)。

## 文档信息

| 项目 | 内容 |
| ---- | ---- |
| 文档标题 | 客户标签 |
| 版本 | v0.1 |
| 关联模块 | 客户管理、（展示层可与客户画像联动） |
| 修订记录 | v0.1 初稿：标签主数据 + 客户多对多，API 采用客户维度全量替换 |

## 背景与目标

为实现客户分类、筛选与运营圈选，需要 **标签主数据** 与 **客户—标签多对多** 关系。标签应可集中维护（增删改、展示顺序），并在客户表单或详情中快速勾选/搜索赋值。

## 范围

### 本期包含（In Scope）

- 标签 CRUD（名称、可选颜色、排序）。
- 客户与标签的绑定；支持按标签筛选客户列表（若客户列表 API 扩展查询参数）。
- 删除标签时与中端客户关联的清理策略（见下文）。

### 本期不包含（Out of Scope）

- 标签分级（树形）、标签权限按部门隔离。
- 自动化打标规则（行为触发）。

## 术语

| 术语 | 定义 |
| ---- | ---- |
| 标签 | `tags` 表一条记录，用于描述客户某一维度属性（如「重点客户」「跨境电商」）。 |
| 客户标签关系 | `customer_tags` 表，客户与标签的多对多中间表。 |

## 用户与权限

已登录用户可维护标签及为客户打标；RBAC 细节同现有系统，本期不扩展。

## 功能需求

### 用例 / 用户故事

1. 作为运营，我可以维护标签库名称与颜色，以便团队用语统一。
2. 作为销售，我可以在客户详情为客户打上多个标签，以便筛选与识别。
3. 作为管理员，我可以删除无用标签，系统应同时解除与客户的关联。

### 界面与交互要点

- **标签管理页**：表格展示标签列表；支持新建/编辑/删除；可拖拽排序（可选，首期可用数字 `sort_order` 编辑）。
- **客户侧**：详情或表单内多选标签（Tag 选择器）；保存时提交当前选中标签集合。

## 数据模型（概念与表草案）

```mermaid
erDiagram
  customers ||--o{ customer_tags : has
  tags ||--o{ customer_tags : has
  customers {
    bigint id PK
  }
  tags {
    bigint id PK
    varchar name UK
    varchar color
    int sort_order
  }
  customer_tags {
    bigint customer_id FK
    bigint tag_id FK
    datetime created_at
  }
```

**表 `tags`（草案）**

| 列名 | 类型 | 说明 |
| ---- | ---- | ---- |
| id | BIGINT PK AI | 主键 |
| name | VARCHAR(64) NOT NULL UNIQUE | 标签名称 |
| color | VARCHAR(16) NULL | 可选，如 `#RRGGBB` |
| sort_order | INT NOT NULL DEFAULT 0 | 展示排序，升序 |
| created_at | DATETIME | |
| updated_at | DATETIME | |

**表 `customer_tags`（草案）**

| 列名 | 类型 | 说明 |
| ---- | ---- | ---- |
| customer_id | BIGINT FK | `customers.id` |
| tag_id | BIGINT FK | `tags.id` |
| created_at | DATETIME | 打标时间（可选） |

主键：`(customer_id, tag_id)` 联合主键。

**删除标签策略（本期约定）**

- 删除 `tags` 某行时，**级联删除** `customer_tags` 中对应行（或先删中间表再删标签，事务内完成）。

## API 草案

### 标签主数据

| 方法 | 路径 | 说明 |
| ---- | ---- | ---- |
| GET | `/api/tags` | 标签列表；支持 `page`、`size`；可按 `keyword` 过滤名称；响应 `items`、`total`。 |
| POST | `/api/tags` | 创建；name 重复 → **400**。 |
| GET | `/api/tags/{id}` | 单条；不存在 **404**。 |
| PUT | `/api/tags/{id}` | 更新名称/颜色/排序。 |
| DELETE | `/api/tags/{id}` | 删除标签并清理 `customer_tags`。 |

### 客户与标签（选定方案：**全量替换**）

| 方法 | 路径 | 说明 |
| ---- | ---- | ---- |
| GET | `/api/customers/{id}/tags` | 返回该客户当前标签列表（对象数组或 id 数组）。客户不存在 **404**。 |
| PUT | `/api/customers/{id}/tags` | Body：`{ "tagIds": [1, 2, 3] }`。先删除该客户所有 `customer_tags`，再插入给定 id 集合（忽略不存在的 tagId 或返回 **400**，建议 **400** + 明确错误信息）。同一请求内幂等。 |

**说明**：不推荐在未约定下混用「单个追加/删除」与「全量替换」；本期以 `PUT .../tags` 为唯一写入口，降低并发与状态不一致风险。

**错误约定**：同 [AGENTS.md](../AGENTS.md)。

## 验收标准

- 创建重复名称标签返回 **400**。
- `PUT /api/customers/{id}/tags` 后，数据库中该客户的标签集合与请求体一致。
- 删除标签后，任意客户不再与该标签关联。
- 标签列表分页 `total` 与 `COUNT(*)` 一致。

## 非功能与约束

同 [AGENTS.md](../AGENTS.md)：分层、分页、Flyway、MyBatis 安全用法。
