# CRM Websys 開発規約（AGENTS）

人間・エージェント共通で、このリポジトリで守ること。

## リポジトリ構成

- `backend/` — Spring Boot REST API（`/api` プレフィックス）、MySQL + MyBatis + Flyway。
- `frontend/` — Vue 3 SPA。開発時は Vite が `/api` をバックエンドへプロキシする。

Docker は使わない。DB は各自のローカル MySQL を用意する。

## バックエンド（Spring Boot）

### レイヤー

- **Controller** — HTTP の入出力のみ。ビジネスロジックを持たない。バリデーションは DTO に `@Valid`。
- **Service** — ユースケースとトランザクション境界（`@Transactional` が必要ならここ）。
- **Mapper（MyBatis）** — SQL。インターフェースは `mapper` パッケージ、XML は `src/main/resources/mapper/`。

参照の向き: `Controller` → `Service` → `Mapper`。Mapper を Controller から直接呼ばない。

### REST とステータス

- リソース URL は複数形（例: `/api/customers`）。一覧は `GET`、作成 `POST`、更新 `PUT`、削除 `DELETE`。
- 見つからない: `404`（`ResponseStatusException` 等）。パラメータ不正: `400` と `ApiError` の `fieldErrors`。ログイン失敗: `401`。

### MyBatis

- 動的 SQL は XML の `<where>` / `<if>` を使う。ユーザー入力を文字列結合で SQL に埋め込まない。
- パラメータは原則 `#{name}`。`ORDER BY` の列名など **ホワイトリストで固定した識別子** 以外に `${}` を使わない。
- カラムはスネークケース、Java はキャメルケース。`map-underscore-to-camel-case: true` を利用する。

### ページング（本プロジェクトの統一）

- **PageHelper は使わない。** `LIMIT` / `OFFSET` と別クエリの `COUNT(*)` で総件数を取得する（`CustomerMapper` / XML を参照）。

### スキーマ変更

- テーブル・初期データは **Flyway** のみ（`backend/src/main/resources/db/migration/`）。本番で手作業の ALTER を前提にしない。

### シークレット

- JWT 秘密鍵は `CRM_JWT_SECRET` 環境変数または `application.yml` の上書きで与える。実値を Git にコミットしない。

## フロントエンド（Vue 3）

### ディレクトリ

- `src/views/` — 画面単位。
- `src/components/` — 再利用 UI（必要になったら配置）。
- `src/api/` — Axios ラッパとエンドポイント別モジュール（`http.ts` は共通設定のみ）。
- `src/stores/` — Pinia。

### API 呼び出し

- ベース URL は `src/api/http.ts` の `VITE_API_BASE`（未設定時は `/api`）。パスは先頭スラッシュなしの相対（例: `customers`）で `baseURL` と連結させる。
- 401 時はトークンを破棄しログインへ誘導（`http.ts`）。画面側では `ElMessage` などでユーザーに伝える。

### ルート

- 要認証ページはルーターでガード。`meta.public` のみ未ログインで閲覧可。

## Git・ブランチ

- コミットメッセージは簡潔に、何をしたか分かる英語または日本語でよい。
- 機能単位で小さめのコミットを推奨。

## 変更時の心構え

- 依頼範囲外のリファクタやファイル追加を広げない。
- 既存の命名・構成に合わせる。迷ったら本ファイルと既存モジュールに揃える。
