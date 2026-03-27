# CRM 基礎版（Spring Boot + Vue + MySQL）

前後端分離のミニ CRM です。管理者ログイン後に顧客の一覧・検索・ページング・CRUD ができます。

## 前提

- JDK 17+
- Node.js 18+（npm）
- ローカル MySQL 8 系（Docker は使用しません）

## データベース準備

1. データベースを作成します（名前は既定で `crm_websys`）。

```sql
CREATE DATABASE crm_websys CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 接続ユーザー・パスワードを [backend/src/main/resources/application.yml](backend/src/main/resources/application.yml) の `spring.datasource` に合わせます（既定: `root` / `root`）。

3. 初回起動時に Flyway が [backend/src/main/resources/db/migration/V1__init.sql](backend/src/main/resources/db/migration/V1__init.sql) を実行し、テーブルと初期ユーザーを投入します。

## 既定アカウント

| 項目       | 値         |
| ---------- | ---------- |
| ユーザー名 | `admin`    |
| パスワード | `password` |

（BCrypt は Spring Security のドキュメント例と同一です。`BcryptSeedTest` で整合性を確認しています。）

## バックエンド起動

Windows（PowerShell / CMD）の例:

```bat
cd backend
mvnw.cmd test
mvnw.cmd spring-boot:run
```

macOS / Linux の例:

```bash
cd backend
chmod +x mvnw
./mvnw test
./mvnw spring-boot:run
```

グローバルに Maven が入っている場合は `mvn` に置き換えても構いません。

API のベース URL: `http://localhost:8080/api`

## フロントエンド起動

```bash
cd frontend
npm install
npm run dev
```

開発サーバー: `http://localhost:5173`  
`/api` は Vite のプロキシで `http://localhost:8080` に転送されます（[frontend/vite.config.ts](frontend/vite.config.ts)）。

本番や別オリジンで API を直指定する場合は [frontend/.env.example](frontend/.env.example) を参考に `VITE_API_BASE` を設定してください。

## 技術スタック概要

- **Backend**: Spring Boot 3、Spring Security + JWT、MyBatis（XML Mapper）、Flyway、MySQL
- **Frontend**: Vue 3、Vite、TypeScript、Vue Router、Pinia、Element Plus、Axios

開発上の約束事はリポジトリ直下の [AGENTS.md](AGENTS.md) を参照してください。
