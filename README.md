# api-backend

タスク管理 API のバックエンド (Spring Boot 4 / Java 25 / Gradle Kotlin DSL / PostgreSQL)。
API の定義は `api-spec` で管理し、同期された `openapi/openapi.yaml` からコードを生成する。

## 必要なもの

- Git
- Docker Desktop (または Docker Engine + Compose)
- JDK 17 以上 (Gradle の起動用。ビルドと実行に使う Java 25 は、なければ Gradle が自動でダウンロードする)

## セットアップ

Windows の PowerShell / コマンドプロンプトでは `./gradlew` を `.\gradlew` と読み替える。

```bash
docker compose up -d --wait   # PostgreSQL の起動と、DB・ユーザーの作成 (初回のみ)
./gradlew bootRun             # テーブルの作成 (Flyway) と API の起動
```

http://localhost:8080 で起動する。ユーザーはまだ登録されていないので、`GET /users/1` は 404 の `USER_NOT_FOUND` を返す。

## よく使うコマンド

| コマンド | 内容 |
| --- | --- |
| `./gradlew bootRun` | 起動 |
| `./gradlew bootRun --debug-jvm` | デバッガーの接続を待って起動 (ポート 5005) |
| `./gradlew test` | テスト (DB は不要) |
| `./gradlew build` | コード生成・コンパイル・テスト・jar 作成 |
| `./gradlew openApiGenerate` | API のコード生成のみ |
| `docker compose down` | DB の停止 (データは残る) |
| `docker compose down -v` | DB の停止と**全データの削除** |

## デバッグ起動

- **VS Code**: 推奨拡張 (Extension Pack for Java) を入れ、「実行とデバッグ」から `API をデバッグ起動` を選ぶ。
  `gradlew bootRun --debug-jvm` で起動した場合は `起動中の API に接続` を選ぶ。
- **IntelliJ IDEA**: `TaskManagementApplication` をデバッグ実行する。

## データベース

| 項目 | 環境変数 | 既定値 |
| --- | --- | --- |
| ホスト (アプリのみ) | `DB_HOST` | `localhost` |
| ポート | `DB_PORT` | `5432` |
| DB 名 | `DB_NAME` | `task_management` |
| アプリ用ユーザー | `DB_USER` | `task_app` |
| アプリ用パスワード | `DB_PASSWORD` | `task_app` |
| 管理者 (`postgres`) のパスワード | `POSTGRES_PASSWORD` | `postgres` |

既定値はローカル開発専用。変更するときは、リポジトリ直下に `.env` を作る (Git 管理外。Docker Compose とアプリの両方が読む)。
たとえば 5432 番ポートが使用中なら、次のように書く。

```properties
DB_PORT=5433
```

- DB とユーザーは `docker/postgres/init/` のスクリプトが作る。**ボリュームが空の初回起動時しか実行されない**ため、
  DB 名・ユーザー・パスワードを後から変える場合は `docker compose down -v` で作り直す。
- テーブルは `src/main/resources/db/migration/` の SQL を Flyway がアプリ起動時に適用する。
  変更するときは `V2__add_xxx.sql` のように新しいファイルを追加し、適用済みのファイルは編集しない。

## 構成

モジュール (`users` / `tasks`) ごとに 4 層に分ける。

```
com.example.taskmanagement
├── api/                  # openapi.yaml からの生成コード (build/ に出力。編集・コミットしない)
├── common/               # モジュール共通 (エラー処理など)
├── users/
│   ├── presentation/     # Controller。生成された UsersApi を実装し、DTO と domain を変換する
│   ├── application/      # ユースケース、トランザクション境界
│   ├── domain/           # 業務モデル、リポジトリのインターフェース
│   └── infrastructure/   # リポジトリの実装 (JdbcClient)
└── tasks/                # 同じ構成
```

依存の向きは `presentation → application → domain ← infrastructure`。
presentation は DTO への変換のために domain も参照できる。他のモジュールは application 層を通して使う。

これらのルールは `ArchitectureTest` (ArchUnit) が検査し、違反があると `./gradlew test` と `./gradlew build` が失敗する。

## API の追加・変更

1. `api-spec` を変更すると、`openapi/openapi.yaml` を更新する PR がこのリポジトリに自動で作られる。
2. マージ後にビルドすると、`UsersApi` / `TasksApi` と DTO が再生成される。
3. Controller で対応するメソッドをオーバーライドする。オーバーライドするまでは 501 を返す。

現在の実装は、4 層の見本としての `GET /users/{userId}` のみ。
