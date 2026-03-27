# 客户画像 — 需求设计书

> 本文档结构遵循 [requirements-design-template.md](requirements-design-template.md)。

## 文档信息

| 项目 | 内容 |
| ---- | ---- |
| 文档标题 | 客户画像 |
| 版本 | v0.1 |
| 关联模块 | 客户管理、联系人管理、客户标签 |
| 修订记录 | v0.1 初稿：结构化画像 + 聚合摘要；明确二期不含 ML 评分 |

## 背景与目标

「客户画像」在本期指：**单一客户的可编辑结构化属性** 与 **由系统内已有数据汇总的只读摘要**（如主联系人、标签列表、备注摘要），用于在销售详情页快速把握客户全貌。不替代 BI 或预测模型。

## 范围

### 本期包含（In Scope）

- 与客户 **1:1** 的画像表（或等价结构），字段：行业、规模、地区、来源渠道等可编辑项；可扩展 JSON 字段存放低频属性。
- 读取画像时聚合返回：客户基础字段、标签名列表、主联系人要点等（可由后端拼装一个 DTO，或前端多次请求——**建议后端单次聚合接口** 以降低往返）。
- 客户详情中「画像」页签 UI。

### 本期不包含（Out of Scope）

- 基于行为数据的 **评分、流失预测、推荐** 等机器学习或规则引擎（列为二期）。
- 跨客户对比报表、大屏可视化。

## 术语

| 术语 | 定义 |
| ---- | ---- |
| 客户画像 | 本期 = 结构化字段 + 只读聚合摘要；非用户画像营销意义上的 fictional persona。 |
| 聚合摘要 | 从联系人、标签、客户备注等derived的展示用文本或结构化列表，一般不在此表重复持久化（首期）。 |

## 用户与权限

已登录用户可查看；编辑权限与客户编辑权限对齐（本期不单独拆分）。

## 功能需求

### 用例 / 用户故事

1. 作为销售，我可以填写客户的行业与规模，以便团队内部对齐客户分层。
2. 作为销售，我打开画像页签时，可一眼看到主联系人与已打标签，无需切换多个子页。
3. 作为产品，我希望扩展字段时尽量少改表，可通过扩展 JSON 配置次要属性。

### 界面与交互要点

- **画像页签**：上方为可编辑表单（行业、规模、地区、来源等）；下方或侧栏为只读「摘要」（标签 chips、主联系人姓名/电话、备注截断等）。
- **扩展字段**：若使用 `extra_json`，首期 UI 可采用「键值文本」或简单 JSON 编辑器二选一（文档不强制，实现阶段选型）。

## 数据模型（概念与表草案）

**方案选择**：推荐 **1:1 宽表 + `extra_json`**（JSON 列存次要、低频字段），兼顾查询简单与扩展性。键值 EAV 表查询复杂，本期不推荐。

```mermaid
erDiagram
  customers ||--|| customer_profiles : has
  customers {
    bigint id PK
  }
  customer_profiles {
    bigint id PK
    bigint customer_id FK
    varchar industry
    varchar employee_scale
    varchar region
    varchar source
    json extra_json
    datetime created_at
    datetime updated_at
  }
```

**表 `customer_profiles`（草案）**

| 列名 | 类型 | 说明 |
| ---- | ---- | ---- |
| id | BIGINT PK AI | 主键 |
| customer_id | BIGINT FK UNIQUE NOT NULL | 一对一关联 `customers.id`；删除客户时级联删除画像。 |
| industry | VARCHAR(128) | 行业 |
| employee_scale | VARCHAR(64) | 规模（如人数区间枚举或文本） |
| region | VARCHAR(128) | 地区 |
| source | VARCHAR(128) | 获客来源 |
| extra_json | JSON NULL | 扩展属性 |
| created_at | DATETIME | |
| updated_at | DATETIME | |

**聚合数据说明**：主联系人、标签列表等 **不设冗余列**；由 Service 层查询关联表组装进 API 响应 DTO。

## API 草案

| 方法 | 路径 | 说明 |
| ---- | ---- | ---- |
| GET | `/api/customers/{id}/profile` | 返回画像 DTO：**可编辑部分**（来自 `customer_profiles`，若无记录则返回空对象或默认值）+ **summary**（如 `primaryContact`、`tagNames`、`remarkPreview`）。客户不存在 **404**。 |
| PUT | `/api/customers/{id}/profile` | 仅更新可编辑结构化字段（及 `extra_json`）；**不**通过本接口修改标签或联系人。若尚无画像行则 **insert**（upsert）。 |

DTO 字段名使用 camelCase，与后端 Java 约定一致。

**错误约定**：同 [AGENTS.md](../AGENTS.md)。

## 验收标准

- 新客户首次 `PUT profile` 后存在 `customer_profiles` 行且 `customer_id` 唯一。
- `GET profile` 中 summary 与当前主联系人、标签数据一致（在联系人/标签变更后再次 GET 应反映新状态）。
- 客户删除后画像不应残留（若为级联）。

## 非功能与约束

同 [AGENTS.md](../AGENTS.md)。若 MySQL JSON 类型与项目版本需确认，实现阶段在 Flyway 与实体映射中统一处理。

**二期预告（文档约束外）**：评分模型、行为事件埋点、画像版本历史等可在单独需求书中开题。
