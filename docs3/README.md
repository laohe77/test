# 文档索引

本目录存放与 CRM Websys 相关的产品与需求设计说明（实现规范见仓库根目录 [AGENTS.md](../AGENTS.md)）。

## 章立て模板

- [统一需求设计书模板](requirements-design-template.md) — 各模块需求书的结构与必填章节。

## 模块需求设计

| 文档 | 说明 |
| ---- | ---- |
| [客户管理（变更提案）](requirements-customer-management.md) | 现有客户模块的增强需求与接口/表草案 |
| [联系人管理](requirements-contact-management.md) | 客户下的多联系人维护 |
| [客户标签](requirements-customer-tags.md) | 标签主数据与客户多对多 |
| [客户画像](requirements-customer-profile.md) | 客户结构化画像与聚合摘要（首期不含 ML 评分） |

## 现有实现参考

- 数据：`backend/src/main/resources/db/migration/`（Flyway）
- 客户 API：`backend/.../CustomerController.java`（`/api/customers`）
- 前端菜单：`frontend/src/config/appMenu.ts`
